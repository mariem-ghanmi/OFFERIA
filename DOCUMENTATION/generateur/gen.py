#!/usr/bin/env python3
"""Générateur OFFERIA : SQL Flyway, entités JPA, repositories, DTO, mappers, services, contrôleurs, config Angular."""
import json, os, re, sys
sys.path.insert(0, os.path.dirname(__file__))
from spec import ENUMS, ENTITIES
from hooks import HOOKS, REPO

ROOT = '/home/claude/OFFERIA'
JAVA = f'{ROOT}/BACKEND/src/main/java/com/offeria'
RES = f'{ROOT}/BACKEND/src/main/resources'
PKG = 'com.offeria'

def snake(s):
    return re.sub(r'([A-Z])', lambda m: '_' + m.group(1).lower(), s).lstrip('_')

def cap(s):
    return s[0].upper() + s[1:]

def parse_type(t):
    """retourne (kind, arg) ; kind in str,text,int,long,bool,dec,date,dt,time,enum"""
    if t.startswith('enum:'):
        return 'enum', t[5:]
    m = re.match(r'str(\d+)$', t)
    if m:
        return 'str', int(m.group(1))
    return t, None

def jtype(f):
    k, a = parse_type(f['type'])
    return {'str': 'String', 'text': 'String', 'int': 'Integer', 'long': 'Long', 'bool': 'Boolean',
            'dec': 'BigDecimal', 'date': 'LocalDate', 'dt': 'LocalDateTime', 'time': 'LocalTime'}.get(k) or a

def sqltype(f):
    k, a = parse_type(f['type'])
    return {'str': f'VARCHAR({a})', 'text': 'TEXT', 'int': 'INT', 'long': 'BIGINT', 'bool': 'TINYINT(1)',
            'dec': 'DECIMAL(12,2)', 'date': 'DATE', 'dt': 'DATETIME', 'time': 'TIME',
            'enum': 'VARCHAR(40)'}[k]

def sql_default(f):
    if 'def_' not in f:
        return ''
    d = f['def_']
    k, _ = parse_type(f['type'])
    if k == 'bool':
        return f" DEFAULT {1 if d else 0}"
    if k in ('int', 'dec', 'long'):
        return f" DEFAULT {d}"
    return f" DEFAULT '{d}'"

def java_default(f):
    if 'def_' not in f:
        return ''
    d = f['def_']
    k, a = parse_type(f['type'])
    if k == 'bool':
        return ' = ' + ('true' if d else 'false')
    if k == 'int':
        return f' = {d}'
    if k == 'long':
        return f' = {d}L'
    if k == 'dec':
        return f' = new BigDecimal("{d}")' if d else ' = BigDecimal.ZERO'
    if k == 'enum':
        return f' = {a}.{d}'
    if k == 'str':
        return f' = "{d}"'
    return ''

def w(path, content):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w', encoding='utf-8', newline='\n') as fh:
        fh.write(content)

def used_enums(fields):
    return sorted({parse_type(f['type'])[1] for f in fields if parse_type(f['type'])[0] == 'enum'})

# ------------------------------------------------------------------ enums
def gen_enums():
    for name, vals in ENUMS.items():
        w(f'{JAVA}/enums/{name}.java',
          f'package {PKG}.enums;\n\npublic enum {name} {{\n    ' + ',\n    '.join(vals) + '\n}\n')

# ------------------------------------------------------------------ SQL
def gen_sql():
    out = ['-- OFFERIA : schéma généré (Flyway V1). Compatible MySQL 8 / MariaDB 10.4+.',
           '-- Ne pas modifier à la main : régénérer via gen/gen.py ou ajouter une migration V3+.', '']
    fks = []
    for e in ENTITIES:
        cols = ['  id BIGINT NOT NULL AUTO_INCREMENT', '  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP',
                '  updated_at DATETIME NULL']
        for f in e['fields']:
            c = snake(f['name'])
            nn = ' NOT NULL' if f.get('req') else ' NULL'
            cols.append(f"  {c} {sqltype(f)}{nn}{sql_default(f)}")
        cols.append('  PRIMARY KEY (id)')
        for f in e['fields']:
            if f.get('uniq'):
                cols.append(f"  UNIQUE KEY uk_{e['table']}_{snake(f['name'])} ({snake(f['name'])})")
        for i, u in enumerate(e.get('uniques', [])):
            cols.append(f"  UNIQUE KEY uk_{e['table']}_c{i} ({', '.join(snake(x) for x in u)})")
        for f in e['fields']:
            if f.get('fk'):
                c = snake(f['name'])
                fks.append(f"ALTER TABLE {e['table']} ADD CONSTRAINT fk_{e['table']}_{c} FOREIGN KEY ({c}) "
                           f"REFERENCES {f['fk']}(id){' ON DELETE CASCADE' if f.get('cascade') else ''};")
        for ix in e.get('idx', []):
            cols.append(f"  KEY ix_{e['table']}_{ix} ({ix})")
        out.append(f"CREATE TABLE {e['table']} (\n" + ',\n'.join(cols) +
                   '\n) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;\n')
    out.append('-- Clés étrangères')
    out.extend(fks)
    w(f'{RES}/db/migration/V1__schema.sql', '\n'.join(out) + '\n')

# ------------------------------------------------------------------ Entités
def gen_entity(e):
    n = e['name']
    fields = e['fields']
    imports = ['jakarta.persistence.*']
    types = {jtype(f) for f in fields}
    if 'BigDecimal' in types: imports.append('java.math.BigDecimal')
    if 'LocalDate' in types: imports.append('java.time.LocalDate')
    if 'LocalDateTime' in types: imports.append('java.time.LocalDateTime')
    if 'LocalTime' in types: imports.append('java.time.LocalTime')
    if used_enums(fields): imports.append(f'{PKG}.enums.*')
    imports.append(f'{PKG}.entity.support.*')
    ifaces = []
    names = {f['name'] for f in fields}
    if 'ownerId' in names: ifaces.append('OwnedEntity')
    if e.get('views'): ifaces.append('Viewable')
    unique = ''
    if e.get('uniques'):
        unique = ', uniqueConstraints = {' + ', '.join(
            'jakarta.persistence.UniqueConstraint.class.cast(null)' for _ in [])  # placeholder (non utilisé)
        unique = ''
    body = []
    acc = []
    for f in fields:
        k, a = parse_type(f['type'])
        col = snake(f['name'])
        ann = []
        if k == 'enum':
            ann.append('@Enumerated(EnumType.STRING)')
        col_args = f'name = "{col}"'
        if f.get('req'): col_args += ', nullable = false'
        if k == 'str': col_args += f', length = {a}'
        if k == 'text': col_args += ', columnDefinition = "TEXT"'
        if k == 'dec': col_args += ', precision = 12, scale = 2'
        if k == 'enum': col_args += ', length = 40'
        ann.append(f'@Column({col_args})')
        t = jtype(f)
        body.append('    ' + ' '.join(ann) + f'\n    private {t} {f["name"]}{java_default(f)};\n')
        acc.append(f'    public {t} get{cap(f["name"])}() {{ return {f["name"]}; }}\n'
                   f'    public void set{cap(f["name"])}({t} v) {{ this.{f["name"]} = v; }}\n')
    owner_impl = ''
    out = [f'package {PKG}.entity;\n', *[f'import {i};' for i in imports], '',
           f'@Entity\n@Table(name = "{e["table"]}")',
           f'public class {n} extends BaseEntity' + (f' implements {", ".join(ifaces)}' if ifaces else '') + ' {\n',
           '\n'.join(body), '\n'.join(acc), '}\n']
    w(f'{JAVA}/entity/{n}.java', '\n'.join(out))
    extra = REPO.get(n, '')
    w(f'{JAVA}/repository/{n}Repository.java',
      f'package {PKG}.repository;\n\nimport {PKG}.entity.*;\nimport {PKG}.enums.*;\n'
      'import jakarta.persistence.LockModeType;\nimport org.springframework.data.domain.*;\n'
      'import org.springframework.data.jpa.repository.*;\nimport org.springframework.data.repository.query.Param;\n'
      'import java.math.BigDecimal;\nimport java.time.*;\nimport java.util.*;\n\n'
      f'public interface {n}Repository extends BaseRepository<{n}> {{\n{extra}\n}}\n')

# ------------------------------------------------------------------ DTO + mapper + service + controller
def writable(e):
    return [f for f in e['fields'] if not f.get('ro')]

def gen_crud(e):
    n = e['name']
    fields = e['fields']
    wf = writable(e)
    enums = used_enums(fields)
    imp_types = {jtype(f) for f in fields}
    dto_imports = ['jakarta.validation.constraints.*']
    if 'BigDecimal' in imp_types: dto_imports.append('java.math.BigDecimal')
    if 'LocalDate' in imp_types: dto_imports.append('java.time.LocalDate')
    if 'LocalDateTime' in imp_types: dto_imports.append('java.time.LocalDateTime')
    if 'LocalTime' in imp_types: dto_imports.append('java.time.LocalTime')
    if enums: dto_imports.append(f'{PKG}.enums.*')
    # Request
    comps = []
    for f in wf:
        k, a = parse_type(f['type'])
        ann = []
        needs = f.get('req') and 'def_' not in f
        if needs:
            ann.append('@NotBlank' if k in ('str', 'text') else '@NotNull')
        if k == 'str': ann.append(f'@Size(max = {a})')
        if k in ('int', 'long') and 'min' in f: ann.append(f'@Min({f["min"]})')
        if k in ('int', 'long') and 'max' in f: ann.append(f'@Max({f["max"]})')
        if k == 'dec' and 'min' in f: ann.append(f'@DecimalMin("{f["min"]}")')
        if k == 'dec': ann.append('@Digits(integer = 10, fraction = 2)')
        comps.append('        ' + ' '.join(ann) + f' {jtype(f)} {f["name"]}')
    w(f'{JAVA}/dto/{n}Request.java',
      f'package {PKG}.dto;\n\n' + '\n'.join(f'import {i};' for i in dto_imports) + '\n\n' +
      f'public record {n}Request(\n' + ',\n'.join(c.replace('  ', ' ', 0) for c in comps) + '\n) {}\n')
    rc = ['        Long id', '        LocalDateTime createdAt', '        LocalDateTime updatedAt'] + \
         [f'        {jtype(f)} {f["name"]}' for f in fields]
    imps = set(dto_imports) - {'jakarta.validation.constraints.*'}
    imps.add('java.time.LocalDateTime')
    w(f'{JAVA}/dto/{n}Response.java',
      f'package {PKG}.dto;\n\n' + '\n'.join(f'import {i};' for i in sorted(imps)) + '\n\n' +
      f'public record {n}Response(\n' + ',\n'.join(rc) + '\n) {}\n')
    # Mapper
    mp = []
    for f in wf:
        k, _ = parse_type(f['type'])
        setter = f'e.set{cap(f["name"])}(r.{f["name"]}());'
        if f.get('createOnly'):
            mp.append(f'        if (e.getId() == null) {setter}')
        elif f.get('req') or 'def_' in f:
            mp.append(f'        if (r.{f["name"]}() != null) {setter}')
        else:
            mp.append(f'        {setter}')
    resp_args = ['e.getId()', 'e.getCreatedAt()', 'e.getUpdatedAt()'] + [f'e.get{cap(f["name"])}()' for f in fields]
    w(f'{JAVA}/mapper/{n}Mapper.java',
      f'package {PKG}.mapper;\n\nimport {PKG}.dto.*;\nimport {PKG}.entity.{n};\n\n'
      f'public final class {n}Mapper {{\n    private {n}Mapper() {{}}\n\n'
      f'    public static void apply({n}Request r, {n} e) {{\n' + '\n'.join(mp) + '\n    }\n\n'
      f'    public static {n}Response toResponse({n} e) {{\n        return new {n}Response(\n            ' +
      ',\n            '.join(resp_args) + ');\n    }\n}\n')
    # Service
    names = {f['name'] for f in fields}
    filterable = ['id', 'createdAt'] + [f['name'] for f in fields if parse_type(f['type'])[0] != 'text']
    search = e.get('search', [])
    vis = e.get('visible')
    vis_f = f'"{vis[0]}"' if vis else 'null'
    vis_v = f'"{vis[1]}"' if vis else 'null'
    parent = e.get('parent')
    hk = HOOKS.get(n, {})
    hooks_code = (e.get('hooks', '') + '\n' + hk.get('code', '')) if (e.get('hooks') or hk) else ''
    inject = hk.get('inject', [])
    imports_extra = hk.get('imports', [])
    ctor_params = [f'{n}Repository repo'] + [f'{t} {v}' for t, v in inject]
    ctor_assign = ''.join(f'        this.{v} = {v};\n' for t, v in inject)
    fields_decl = ''.join(f'    private final {t} {v};\n' for t, v in inject)
    parent_line = ''
    parent_meta = 'null, null'
    if parent:
        parent_meta = f'"{parent[0]}", {parent[1]}.class'
        parent_line = (f'    @Override protected Long parentId({n}Request r) {{ return r.{parent[0]}(); }}\n')
    svc = f'''package {PKG}.service;

import {PKG}.dto.*;
import {PKG}.entity.*;
import {PKG}.enums.*;
import {PKG}.exception.ApiException;
import {PKG}.mapper.{n}Mapper;
import {PKG}.repository.*;
import {PKG}.security.CurrentUser;
import {PKG}.service.support.*;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
{''.join(f"import {i};{chr(10)}" for i in imports_extra)}
@Service
public class {n}Service extends AbstractCrudService<{n}, {n}Request, {n}Response> {{
{fields_decl}
    public {n}Service({', '.join(ctor_params)}) {{
        super(repo, new CrudMeta("{n}", Policy.{e['read']}, Policy.{e['write']}, {'"ownerId"' if 'ownerId' in names else 'null'},
            {vis_f}, {vis_v}, {parent_meta},
            Set.of({', '.join(f'"{x}"' for x in filterable)}),
            List.of({', '.join(f'"{x}"' for x in search)})), {n}::new);
{ctor_assign}    }}

    @Override protected void apply({n}Request r, {n} e) {{ {n}Mapper.apply(r, e); }}
    @Override protected {n}Response toResponse({n} e) {{ return {n}Mapper.toResponse(e); }}
{parent_line}{hooks_code}
}}
'''
    w(f'{JAVA}/service/{n}Service.java', svc)
    path = e['path']
    ctl = f'''package {PKG}.controller;

import {PKG}.dto.*;
import {PKG}.service.{n}Service;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/{path}")
@Tag(name = "{e.get('label', n)}")
public class {n}Controller {{
    private final {n}Service service;

    public {n}Controller({n}Service service) {{ this.service = service; }}

    @GetMapping
    public Page<{n}Response> list(@RequestParam Map<String, String> params, Pageable pageable) {{
        return service.list(params, pageable);
    }}

    @GetMapping("/mine")
    public Page<{n}Response> mine(@RequestParam Map<String, String> params, Pageable pageable) {{
        return service.mine(params, pageable);
    }}

    @GetMapping("/{{id}}")
    public {n}Response get(@PathVariable Long id) {{ return service.get(id); }}

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public {n}Response create(@Valid @RequestBody {n}Request request) {{ return service.create(request); }}

    @PutMapping("/{{id}}")
    public {n}Response update(@PathVariable Long id, @Valid @RequestBody {n}Request request) {{
        return service.update(id, request);
    }}

    @DeleteMapping("/{{id}}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {{ service.delete(id); }}
}}
'''
    w(f'{JAVA}/controller/{n}Controller.java', ctl)

# ------------------------------------------------------------------ Angular resource config
def gen_ts():
    res = {}
    for e in ENTITIES:
        if not e['crud']:
            continue
        fl = []
        for f in writable(e):
            k, a = parse_type(f['type'])
            d = {'name': f['name'], 'label': f.get('l') or f['name'],
                 'kind': {'str': 'text', 'text': 'textarea', 'int': 'number', 'long': 'number', 'bool': 'checkbox',
                          'dec': 'decimal', 'date': 'date', 'dt': 'datetime', 'time': 'time', 'enum': 'select'}[k],
                 'required': bool(f.get('req') and 'def_' not in f)}
            if k == 'enum': d['enum'] = a
            if f.get('rel'): d['kind'] = 'relation'; d['rel'] = f['rel']
            if f.get('filefield'): d['kind'] = 'file'
            if 'def_' in f and not isinstance(f['def_'], str) or ('def_' in f and k == 'enum'):
                d['default'] = f['def_']
            if 'min' in f: d['min'] = f['min']
            if 'max' in f: d['max'] = f['max']
            fl.append(d)
        res[e['path']] = {'path': e['path'], 'label': e.get('label', e['name']), 'fields': fl,
                          'searchable': bool(e.get('search')), 'write': e['write'], 'read': e['read']}
    txt = ('// Fichier généré par gen/gen.py : ne pas modifier à la main.\n'
           "import { ResourceDef } from './resource.model';\n\n"
           'export const ENUMS: Record<string, string[]> = ' + json.dumps(ENUMS, ensure_ascii=False, indent=1) + ';\n\n'
           'export const RESOURCES: Record<string, ResourceDef> = ' + json.dumps(res, ensure_ascii=False, indent=1) + ' as any;\n')
    w(f'{ROOT}/FRONTEND/src/app/core/resources.generated.ts', txt)

# ------------------------------------------------------------------ Documentation du schéma
def gen_doc():
    lines = ['# Modèle de données OFFERIA (généré)\n']
    for e in ENTITIES:
        lines.append(f"## {e['table']}  (entité `{e['name']}`)\n")
        lines.append('| Colonne | Type | Contraintes |\n|---|---|---|')
        lines.append('| id | BIGINT | PK auto-incrément |')
        for f in e['fields']:
            c = []
            if f.get('req'): c.append('NOT NULL')
            if f.get('uniq'): c.append('UNIQUE')
            if f.get('fk'): c.append(f"FK → {f['fk']}")
            lines.append(f"| {snake(f['name'])} | {sqltype(f)} | {', '.join(c)} |")
        lines.append('')
    w(f'{ROOT}/DOCUMENTATION/MODELE_DE_DONNEES.md', '\n'.join(lines))

if __name__ == '__main__':
    gen_enums(); gen_sql(); gen_ts(); gen_doc()
    for e in ENTITIES:
        gen_entity(e)
        if e['crud']:
            gen_crud(e)
    print('entités:', len(ENTITIES), 'crud:', sum(1 for e in ENTITIES if e['crud']))
