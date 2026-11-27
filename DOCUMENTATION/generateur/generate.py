# -*- coding: utf-8 -*-
"""Générateur OFFERIA. Usage : python3 generate.py <racine OFFERIA>
Écrit uniquement dans des fichiers « générés » (entités, repositories, enums, DTO, services CRUD,
contrôleurs CRUD, migration V1, meta.ts, DATA_MODEL.md). La logique métier manuelle vit à côté."""
import os, re, sys
from spec import ENTITIES, BY_NAME

from spec import R as _R
for _e in ENTITIES:
    _o = _e.get('owner')
    if _o and not any(f['name'] == _o for f in _e['fields']):
        _e['fields'].insert(0, _R(_o, 'User', req=True, ro=True, f=True, label='Propriétaire', unique=(_e['name'] == 'ProfessionalProfile')))

ROOT = sys.argv[1] if len(sys.argv) > 1 else '/home/claude/work/OFFERIA'
JAVA = os.path.join(ROOT, 'BACKEND/src/main/java/com/offeria')
PKG = 'com.offeria'
HEADER = '// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.\n'

EXTRA_UNIQUE = {
    'Review': [['reviewerId', 'operationType', 'operationId']],
    'Favorite': [['userId', 'targetType', 'targetId']],
    'LoyaltyTransaction': [['sourceType', 'sourceId', 'type']],
    'BlockedUser': [['userId', 'blockedUserId']],
    'NotificationPreference': [['userId', 'type']],
    'Conversation': [['participantA', 'participantB']],
    'ProfessionalProfile': [],
}

# Méthodes de repository supplémentaires utilisées par la logique manuelle (Spring Data dérivées / JPQL).
REPO_EXTRAS = {}
try:
    from repo_extras import REPO_EXTRAS  # noqa
except ImportError:
    pass


def snake(s): return re.sub(r'(?<!^)(?=[A-Z])', '_', s).lower()
def cap(s): return s[0].upper() + s[1:]
def words(s): return re.sub(r'(?<!^)(?=[A-Z])', ' ', s).lower().capitalize()


JT = {'S': 'String', 'T': 'String', 'I': 'Integer', 'L': 'Long', 'D': 'BigDecimal', 'B': 'Boolean',
      'DATE': 'LocalDate', 'DT': 'LocalDateTime', 'R': 'Long'}


def enum_name(ent, f): return ent['name'] + cap(f['name'])


def jtype(ent, f):
    return enum_name(ent, f) if f['kind'] == 'E' else JT[f['kind']]


def table_of(name): return 'users' if name == 'User' else BY_NAME[name]['table']


def write(path, content):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w', encoding='utf-8', newline='\n') as fh:
        fh.write(content)


def has_default(f): return 'default' in f


def not_null(f): return f.get('req') or has_default(f)


def default_java(ent, f):
    d = f['default']; k = f['kind']
    if k == 'B': return 'Boolean.TRUE' if d else 'Boolean.FALSE'
    if k == 'I': return str(d)
    if k == 'L': return f'{d}L'
    if k == 'D': return 'BigDecimal.ZERO' if d == 0 else f'new BigDecimal("{d}")'
    if k == 'E': return f'{enum_name(ent, f)}.{d}'
    if k == 'S': return f'"{d}"'
    raise ValueError(k)


# ----------------------------------------------------------------------------------- enums
def gen_enums():
    for ent in ENTITIES:
        for f in ent['fields']:
            if f['kind'] == 'E':
                n = enum_name(ent, f)
                vals = ',\n    '.join(f['values'])
                write(f'{JAVA}/enums/{n}.java',
                      f'{HEADER}package {PKG}.enums;\n\npublic enum {n} {{\n    {vals}\n}}\n')


# ----------------------------------------------------------------------------------- entities
def gen_entities():
    for ent in ENTITIES:
        n = ent['name']; imports = set(); body = []; acc = []
        for f in ent['fields']:
            jt = jtype(ent, f); nm = f['name']; col = snake(nm)
            if f['kind'] in ('DATE',): imports.add('java.time.LocalDate')
            if f['kind'] == 'DT': imports.add('java.time.LocalDateTime')
            if f['kind'] == 'D': imports.add('java.math.BigDecimal')
            ann = []
            if f['kind'] == 'E':
                ann.append('@Enumerated(EnumType.STRING)')
                imports.add(f'{PKG}.enums.{jt}')
            opts = [f'name = "{col}"']
            if not_null(f): opts.append('nullable = false')
            if f['kind'] == 'S': opts.append(f'length = {f["n"]}')
            if f['kind'] == 'E': opts.append('length = 30')
            if f['kind'] == 'D': opts.append('precision = 12, scale = 2')
            if f['kind'] == 'T':
                ann.append('@JdbcTypeCode(SqlTypes.LONGVARCHAR)')
                imports.add('org.hibernate.annotations.JdbcTypeCode'); imports.add('org.hibernate.type.SqlTypes')
            if f['kind'] == 'B' and nm == 'version':
                pass
            if n in ('Inventory', 'LoyaltyAccount') and nm == 'version':
                ann = ['@Version']
                opts = ['name = "version"', 'nullable = false']
                imports.add('jakarta.persistence.Version')
                body.append(f'    @Version\n    @Column({", ".join(opts)})\n    private Long version = 0L;\n')
                acc.append('    public Long getVersion() { return version; }\n    public void setVersion(Long version) { this.version = version; }\n')
                continue
            init = f' = {default_java(ent, f)}' if has_default(f) else ''
            body.append('    ' + '\n    '.join(ann + [f'@Column({", ".join(opts)})']) + f'\n    private {jt} {nm}{init};\n')
            acc.append(f'    public {jt} get{cap(nm)}() {{ return {nm}; }}\n'
                       f'    public void set{cap(nm)}({jt} {nm}) {{ this.{nm} = {nm}; }}\n')
        imp = ''.join(f'import {i};\n' for i in sorted(imports))
        write(f'{JAVA}/entity/{n}.java',
              f'{HEADER}package {PKG}.entity;\n\nimport jakarta.persistence.*;\n{imp}\n'
              f'@Entity\n@Table(name = "{ent["table"]}")\npublic class {n} extends BaseEntity {{\n\n'
              + '\n'.join(body) + '\n' + ''.join(acc) + '}\n')


# ----------------------------------------------------------------------------------- repositories
def gen_repos():
    for ent in ENTITIES:
        n = ent['name']; extra = []
        if ent.get('views'):
            extra.append(f'    @Modifying\n    @Query("update {n} x set x.viewCount = x.viewCount + 1 where x.id = :id")\n'
                         f'    int incrementViews(@Param("id") Long id);\n')
        for line in REPO_EXTRAS.get(n, []):
            extra.append(f'    {line}\n')
        imp = ''
        if extra:
            imp = ('import org.springframework.data.jpa.repository.Modifying;\nimport org.springframework.data.jpa.repository.Query;\n'
                   'import org.springframework.data.repository.query.Param;\nimport org.springframework.data.domain.*;\nimport org.springframework.data.jpa.repository.Lock;\nimport jakarta.persistence.LockModeType;\nimport java.util.*;\nimport java.time.*;\nimport java.math.BigDecimal;\n'
                   f'import {PKG}.enums.*;\n')
        write(f'{JAVA}/repository/{n}Repository.java',
              f'{HEADER}package {PKG}.repository;\n\nimport {PKG}.entity.*;\n'
              f'import org.springframework.data.jpa.repository.JpaRepository;\n'
              f'import org.springframework.data.jpa.repository.JpaSpecificationExecutor;\n{imp}\n'
              f'public interface {n}Repository extends JpaRepository<{n}, Long>, JpaSpecificationExecutor<{n}> {{\n'
              + '\n'.join(extra) + '}\n')


# ----------------------------------------------------------------------------------- DTO + service + controller
def request_fields(ent):
    return [f for f in ent['fields'] if not f.get('ro')]


def gen_dto(ent):
    n = ent['name']; imports = {f'{PKG}.enums.*', 'jakarta.validation.constraints.*', 'java.math.BigDecimal', 'java.time.*'}
    comps = []
    for f in request_fields(ent):
        jt = jtype(ent, f); anns = []
        k = f['kind']
        if f.get('req') and (k in ('S', 'T') or not has_default(f)):
            anns.append('@NotBlank' if k in ('S', 'T') else '@NotNull')
        if k == 'S': anns.append(f'@Size(max = {f["n"]})')
        if k == 'T': anns.append('@Size(max = 20000)')
        if k == 'I':
            if 'min' in f: anns.append(f'@Min({f["min"]})')
            if 'max' in f: anns.append(f'@Max({f["max"]})')
        if k == 'D' and 'min' in f: anns.append(f'@DecimalMin("{f["min"]}")')
        a = ' '.join(anns)
        comps.append('        ' + (a + ' ' if a else '') + f'{jt} {f["name"]}')
    write(f'{JAVA}/dto/gen/{n}Input.java',
          f'{HEADER}package {PKG}.dto.gen;\n\n' + ''.join(f'import {i};\n' for i in sorted(imports)) +
          f'\npublic record {n}Input(\n' + ',\n'.join(comps) + '\n) {}\n')
    rc = ['        Long id', '        LocalDateTime createdAt', '        LocalDateTime updatedAt']
    for f in ent['fields']:
        rc.append(f'        {jtype(ent, f)} {f["name"]}')
    write(f'{JAVA}/dto/gen/{n}Response.java',
          f'{HEADER}package {PKG}.dto.gen;\n\nimport {PKG}.enums.*;\nimport java.math.BigDecimal;\nimport java.time.*;\n\n'
          f'public record {n}Response(\n' + ',\n'.join(rc) + '\n) {}\n')


def owner_mode(ent):
    if ent.get('owner'): return 'DIRECT'
    if ent.get('profileOwned'): return 'PROFILE'
    if ent.get('parent'): return 'PARENT'
    return 'NONE'


def jset(vals):
    if not vals: return 'Set.of()'
    return 'Set.of(' + ', '.join(f'"{v}"' for v in vals) + ')'


def gen_service(ent):
    n = ent['name']; fields = ent['fields']
    mode = owner_mode(ent)
    status_f = next((f for f in fields if f['name'] == 'status'), None)
    eq = [f['name'] for f in fields if f.get('f')]
    rng = [f['name'] for f in fields if f.get('rng')]
    like = [f['name'] for f in fields if f.get('q')]
    sortable = ['id', 'createdAt', 'updatedAt'] + [f['name'] for f in fields]
    # apply
    ap = []
    for f in request_fields(ent):
        nm = f['name']; line = f'e.set{cap(nm)}(r.{nm}());'
        if has_default(f): line = f'if (r.{nm}() != null) {line}'
        if f.get('createOnly'): line = f'if (creating) {{ {line} }}'
        ap.append('        ' + line)
    # response
    args = ['e.getId()', 'e.getCreatedAt()', 'e.getUpdatedAt()']
    show_cond = 'full || Boolean.TRUE.equals(e.getShowContact())' if any(f['name'] == 'showContact' for f in fields) else 'full'
    for f in fields:
        g = f'e.get{cap(f["name"])}()'
        if f.get('private'): g = f'({show_cond}) ? {g} : null'
        args.append(g)
    owner_expr = {
        'DIRECT': f'return e.get{cap(ent["owner"])}();' if ent.get('owner') else '',
        'PROFILE': 'return ownership.ownerOfProfile(e.getProfileId());',
        'PARENT': (f'return ownership.ownerOf("{ent["parent"][1]}", e.get{cap(ent["parent"][0])}());' if ent.get('parent') else ''),
        'NONE': 'return null;',
    }[mode]
    set_owner = {
        'DIRECT': f'e.set{cap(ent["owner"])}(userId);' if ent.get('owner') else '',
        'PROFILE': 'e.setProfileId(ownership.requireProfileId(userId));',
        'PARENT': '', 'NONE': '',
    }[mode]
    owner_field = {'DIRECT': json_str(ent.get('owner')), 'PROFILE': '"profileId"'}.get(mode, 'null')
    owned_value = {'DIRECT': 'userId', 'PROFILE': 'ownership.profileIdOfUser(userId)'}.get(mode, 'null')
    status_get = 'return e.getStatus() == null ? null : e.getStatus().name();' if status_f else 'return null;'
    status_set = (f'e.setStatus({enum_name(ent, status_f)}.valueOf(value));' if status_f else '')
    views = 'repo.incrementViews(id);' if ent.get('views') else ''
    meta = (f'new EntityMeta("{n}", "{ent["path"]}", {str(bool(ent.get("publicRead"))).lower()}, '
            f'{str(bool(ent.get("adminWrite"))).lower()}, EntityMeta.Owner.{mode}, '
            f'{"true" if status_f else "false"}, {jset(ent.get("publicStatuses"))}, {jset(ent.get("ownerStatuses"))}, '
            f'{json_str(ent.get("publicActiveField"))}, {jset(eq)}, {jset(rng)}, {jset(like)}, {jset(sortable)}, '
            f'{500 if ent.get("adminWrite") else 100})')
    code = f'''{HEADER}package {PKG}.service.gen;

import {PKG}.dto.gen.*;
import {PKG}.entity.*;
import {PKG}.enums.*;
import {PKG}.repository.{n}Repository;
import {PKG}.service.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.*;
import java.util.Set;

@Service
public class {n}CrudService extends CrudSupport<{n}, {n}Input, {n}Response> {{

    private static final EntityMeta META = {meta};

    private final {n}Repository repo;
    private final Ownership ownership;

    public {n}CrudService({n}Repository repo, Ownership ownership, AdminAudit audit,
                          ObjectProvider<CrudHook<{n}>> hooks) {{
        super(META, audit, hooks.orderedStream().toList());
        this.repo = repo;
        this.ownership = ownership;
    }}

    @Override protected JpaRepository<{n}, Long> repo() {{ return repo; }}
    @Override protected JpaSpecificationExecutor<{n}> specRepo() {{ return repo; }}
    @Override protected {n} newEntity() {{ return new {n}(); }}

    @Override
    protected void apply({n} e, {n}Input r, boolean creating) {{
{chr(10).join(ap)}
    }}

    @Override
    protected {n}Response toResponse({n} e, boolean full) {{
        return new {n}Response({', '.join(args)});
    }}

    @Override protected String ownerField() {{ return {owner_field}; }}
    @Override protected Long ownedValue(Long userId) {{ return {owned_value}; }}
    @Override protected Long ownerUserId({n} e) {{ {owner_expr} }}
    @Override protected void assignOwner({n} e, Long userId) {{ {set_owner} }}
    @Override protected String statusOf({n} e) {{ {status_get} }}
    @Override protected void applyStatus({n} e, String value) {{ {status_set} }}
    @Override protected void countView(Long id) {{ {views} }}
}}
'''
    write(f'{JAVA}/service/gen/{n}CrudService.java', code)


def json_str(v): return 'null' if v is None else f'"{v}"'


def gen_controller(ent):
    n = ent['name']; full = ent['crud'] == 'full'
    has_status = any(f['name'] == 'status' for f in ent['fields'])
    adm = ent.get('adminWrite')
    pre = '    @PreAuthorize("hasRole(\'ADMIN\')")\n' if adm else ''
    out = f'''{HEADER}package {PKG}.controller.gen;

import {PKG}.dto.PageResponse;
import {PKG}.dto.StatusChange;
import {PKG}.dto.gen.*;
import {PKG}.security.AuthUser;
import {PKG}.service.gen.{n}CrudService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/{ent['path']}")
@Tag(name = "{ent['label']}")
public class {n}Controller {{

    private final {n}CrudService service;

    public {n}Controller({n}CrudService service) {{ this.service = service; }}

    @GetMapping
    public PageResponse<{n}Response> list(@RequestParam Map<String, String> params, @AuthenticationPrincipal AuthUser user) {{
        return service.list(params, user);
    }}

    @GetMapping("/mine")
    public PageResponse<{n}Response> mine(@RequestParam Map<String, String> params, @AuthenticationPrincipal AuthUser user) {{
        return service.mine(params, user);
    }}

    @GetMapping("/{{id}}")
    public {n}Response get(@PathVariable Long id, @AuthenticationPrincipal AuthUser user) {{
        return service.get(id, user);
    }}
'''
    if full:
        out += f'''
{pre}    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public {n}Response create(@Valid @RequestBody {n}Input req, @AuthenticationPrincipal AuthUser user) {{
        return service.create(req, user);
    }}

{pre}    @PutMapping("/{{id}}")
    public {n}Response update(@PathVariable Long id, @Valid @RequestBody {n}Input req, @AuthenticationPrincipal AuthUser user) {{
        return service.update(id, req, user);
    }}

{pre}    @DeleteMapping("/{{id}}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, @AuthenticationPrincipal AuthUser user) {{
        service.delete(id, user);
    }}
'''
        if has_status:
            out += f'''
    @PatchMapping("/{{id}}/status")
    public {n}Response status(@PathVariable Long id, @Valid @RequestBody StatusChange body, @AuthenticationPrincipal AuthUser user) {{
        return service.changeStatus(id, body.status(), user);
    }}
'''
    out += '}\n'
    write(f'{JAVA}/controller/gen/{n}Controller.java', out)


def gen_public_paths():
    pats = []
    for e in ENTITIES:
        if e.get('crud') and e.get('publicRead'):
            pats.append(f'/api/{e["path"]}')
            pats.append(f'/api/{e["path"]}/*')
    items = ',\n        '.join(f'"{p}"' for p in pats)
    write(f'{JAVA}/security/PublicPaths.java',
          f'{HEADER}package {PKG}.security;\n\n/** Chemins GET publics générés (lecture seule). Les méthodes d\'écriture restent protégées. */\n'
          f'public final class PublicPaths {{\n    private PublicPaths() {{}}\n\n    public static final String[] GET = {{\n        {items}\n    }};\n}}\n')


# ----------------------------------------------------------------------------------- SQL
def sql_type(f):
    k = f['kind']
    return {'S': f'VARCHAR({f.get("n", 255)})', 'T': 'TEXT', 'I': 'INT', 'L': 'BIGINT', 'D': 'NUMERIC(12,2)',
            'B': 'BOOLEAN', 'DATE': 'DATE', 'DT': 'TIMESTAMP', 'E': 'VARCHAR(30)', 'R': 'BIGINT'}[k]


def sql_default(f):
    d = f['default']; k = f['kind']
    if k == 'B': return ' DEFAULT TRUE' if d else ' DEFAULT FALSE'
    if k in ('I', 'L', 'D'): return f' DEFAULT {d}'
    if k in ('E', 'S'): return f" DEFAULT '{d}'"
    return ''


def gen_sql():
    order = []; seen = set()
    by = {e['name']: e for e in ENTITIES}

    def visit(n, stack=()):
        if n in seen or n == 'User': return
        if n in stack: raise SystemExit('cycle ' + n)
        for f in by[n]['fields']:
            if f['kind'] == 'R': visit(f['target'], stack + (n,))
        seen.add(n); order.append(n)
    for e in ENTITIES: visit(e['name'])
    ID = 'id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY'
    TS = 'TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP'
    out = ['-- V1 : schéma complet OFFERIA (généré). Moteur : PostgreSQL 14+ (colonnes IDENTITY, BOOLEAN, TIMESTAMP, NUMERIC).\n',
           f'CREATE TABLE roles (\n  {ID},\n  name VARCHAR(30) NOT NULL,\n'
           f'  created_at {TS},\n  updated_at {TS},\n'
           '  CONSTRAINT uk_roles_name UNIQUE (name)\n);\n',
           f'CREATE TABLE users (\n  {ID},\n  email VARCHAR(190) NOT NULL,\n'
           '  password_hash VARCHAR(100) NOT NULL,\n  first_name VARCHAR(80) NOT NULL,\n  last_name VARCHAR(80) NOT NULL,\n'
           '  phone VARCHAR(30) NULL,\n  status VARCHAR(30) NOT NULL DEFAULT \'PENDING\',\n  email_verified BOOLEAN NOT NULL DEFAULT FALSE,\n'
           '  phone_verified BOOLEAN NOT NULL DEFAULT FALSE,\n  professional_verified BOOLEAN NOT NULL DEFAULT FALSE,\n'
           '  failed_login_count INT NOT NULL DEFAULT 0,\n  locked_until TIMESTAMP NULL,\n  last_login_at TIMESTAMP NULL,\n'
           '  deletion_requested_at TIMESTAMP NULL,\n'
           f'  created_at {TS},\n  updated_at {TS},\n'
           '  CONSTRAINT uk_users_email UNIQUE (email)\n);\n',
           'CREATE TABLE user_roles (\n  user_id BIGINT NOT NULL,\n  role_id BIGINT NOT NULL,\n  PRIMARY KEY (user_id, role_id),\n'
           '  CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,\n'
           '  CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES roles(id)\n);\n']
    for n in order:
        e = by[n]; t = e['table']; cols = [f'  {ID}']; cons = []; idx = []
        for f in e['fields']:
            c = snake(f['name']); nn = ' NOT NULL' if not_null(f) else ' NULL'
            cols.append(f'  {c} {sql_type(f)}{nn}{sql_default(f) if has_default(f) else ""}')
            if f.get('unique'): cons.append(f'  CONSTRAINT uk_{t}_{c} UNIQUE ({c})')
            if f['kind'] == 'R':
                if f.get('cascade'): od = 'ON DELETE CASCADE'
                elif not not_null(f): od = 'ON DELETE SET NULL'
                else: od = 'ON DELETE RESTRICT'
                cons.append(f'  CONSTRAINT fk_{t}_{c} FOREIGN KEY ({c}) REFERENCES {table_of(f["target"])}(id) {od}')
            elif f.get('f') or f['name'] in ('status', 'userId', 'ownerId', 'profileId', 'targetId'):
                idx.append(f'CREATE INDEX idx_{t}_{c} ON {t} ({c});')
        for i, grp in enumerate(EXTRA_UNIQUE.get(n, [])):
            cons.append(f'  CONSTRAINT uk_{t}_grp{i} UNIQUE ({", ".join(snake(g) for g in grp)})')
        cols += [f'  created_at {TS}', f'  updated_at {TS}']
        out.append(f'CREATE TABLE {t} (\n' + ',\n'.join(cols + cons) + '\n);\n' + ('\n'.join(idx) + '\n' if idx else ''))
    write(os.path.join(ROOT, 'BACKEND/src/main/resources/db/migration/V1__schema.sql'), '\n'.join(out))
    write(os.path.join(ROOT, 'DATABASE/V1__schema.sql'), '\n'.join(out))


# ----------------------------------------------------------------------------------- meta.ts
def ts_kind(f):
    k = f['kind']
    if k == 'L' and f['name'].endswith('FileId'): return 'file'
    return {'S': 'text', 'T': 'textarea', 'I': 'int', 'L': 'long', 'D': 'decimal', 'B': 'bool',
            'DATE': 'date', 'DT': 'datetime', 'E': 'enum', 'R': 'ref'}[k]


def q(s): return "'" + s.replace("\\", "\\\\").replace("'", "\\'") + "'"


def gen_meta_ts():
    parts = []
    for e in ENTITIES:
        if not e.get('crud'): continue
        fl = []
        for f in e['fields']:
            d = [f'name: {q(f["name"])}', f'label: {q(f.get("label") or words(f["name"]))}', f'kind: {q(ts_kind(f))}',
                 f'required: {str(bool(f.get("req") and not f.get("ro"))).lower()}',
                 f'readOnly: {str(bool(f.get("ro"))).lower()}', f'list: {str(bool(f.get("list"))).lower()}']
            if f['kind'] == 'E': d.append('values: [' + ', '.join(q(v) for v in f['values']) + ']')
            if f['kind'] == 'R' and f.get('refPath'): d.append(f'refPath: {q(f["refPath"])}')
            if f.get('dependsOn'): d.append(f'dependsOn: {q(f["dependsOn"])}')
            if f.get('createOnly'): d.append('createOnly: true')
            if f.get('f'): d.append('filter: true')
            if f.get('rng'): d.append('range: true')
            if f.get('q'): d.append('search: true')
            if 'min' in f: d.append(f'min: {f["min"]}')
            if 'max' in f: d.append(f'max: {f["max"]}')
            if f['kind'] == 'S': d.append(f'maxLength: {f["n"]}')
            if f.get('auto'): d.append('auto: true')
            fl.append('      { ' + ', '.join(d) + ' }')
        st = next((f for f in e['fields'] if f['name'] == 'status'), None)
        parts.append(f"  {q(e['name'])}: {{\n    key: {q(e['name'])}, path: {q(e['path'])}, label: {q(e['label'])}, plural: {q(e['plural'])},\n"
                     f"    mode: {q(e['crud'])}, adminWrite: {str(bool(e.get('adminWrite'))).lower()}, publicRead: {str(bool(e.get('publicRead'))).lower()},\n"
                     f"    ownerScoped: {str(owner_mode(e) != 'NONE').lower()},\n"
                     f"    statuses: [{', '.join(q(v) for v in st['values']) if st else ''}], ownerStatuses: [{', '.join(q(v) for v in e.get('ownerStatuses', []))}],\n"
                     f"    fields: [\n" + ',\n'.join(fl) + '\n    ]\n  }')
    ts = ('// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py — ne pas modifier à la main.\n'
          "export type FieldKind = 'text' | 'textarea' | 'int' | 'long' | 'decimal' | 'bool' | 'date' | 'datetime' | 'enum' | 'ref' | 'file';\n\n"
          'export interface FieldMeta {\n  name: string; label: string; kind: FieldKind; required: boolean; readOnly: boolean; list: boolean;\n'
          '  values?: string[]; refPath?: string; dependsOn?: string; createOnly?: boolean; filter?: boolean; range?: boolean;\n'
          '  search?: boolean; min?: number; max?: number; maxLength?: number; auto?: boolean;\n}\n\n'
          'export interface EntityMeta {\n  key: string; path: string; label: string; plural: string; mode: "full" | "read";\n'
          '  adminWrite: boolean; publicRead: boolean; ownerScoped: boolean; statuses: string[]; ownerStatuses: string[]; fields: FieldMeta[];\n}\n\n'
          'export const ENTITY_META: Record<string, EntityMeta> = {\n' + ',\n'.join(parts) + '\n};\n\n'
          'export const META_BY_PATH: Record<string, EntityMeta> = Object.values(ENTITY_META)\n'
          '  .reduce((acc, m) => { acc[m.path] = m; return acc; }, {} as Record<string, EntityMeta>);\n')
    write(os.path.join(ROOT, 'FRONTEND/src/app/core/models/entity-meta.ts'), ts)


def gen_data_model_md():
    rows = ['# Modèle de données OFFERIA (généré)\n',
            'Toutes les tables possèdent `id`, `created_at`, `updated_at`. Les clés étrangères sont déclarées en base (Flyway V1).\n',
            'Tables manuelles : `roles`, `users`, `user_roles` (voir V1__schema.sql).\n']
    for e in ENTITIES:
        rows.append(f'\n## {e["name"]} — table `{e["table"]}`\n')
        rows.append('| Colonne | Type | Contraintes |\n|---|---|---|')
        for f in e['fields']:
            c = []
            if f.get('req'): c.append('obligatoire')
            if f.get('unique'): c.append('unique')
            if f['kind'] == 'R': c.append(f'FK → {table_of(f["target"])}' + (' (cascade)' if f.get('cascade') else ''))
            if f['kind'] == 'E': c.append('valeurs : ' + ', '.join(f['values']))
            rows.append(f'| {snake(f["name"])} | {sql_type(f)} | {"; ".join(c)} |')
        for grp in EXTRA_UNIQUE.get(e['name'], []):
            rows.append(f'\nUnicité composite : ({", ".join(snake(g) for g in grp)})')
    write(os.path.join(ROOT, 'DOCUMENTATION/MODELE_DE_DONNEES.md'), '\n'.join(rows) + '\n')


def main():
    gen_enums(); gen_entities(); gen_repos()
    for e in ENTITIES:
        if e.get('crud'):
            gen_dto(e); gen_service(e); gen_controller(e)
    gen_public_paths(); gen_sql(); gen_meta_ts(); gen_data_model_md()
    print('OK', len(ENTITIES), 'entités')


main()
