package com.offeria.service;

import java.util.Set;

/** Description d'une entité pour le CRUD générique (générée depuis spec.py). */
public record EntityMeta(String name, String path, boolean publicRead, boolean adminWrite, Owner ownerMode,
                         boolean hasStatus, Set<String> publicStatuses, Set<String> ownerStatuses,
                         String publicActiveField, Set<String> eq, Set<String> range, Set<String> like,
                         Set<String> sortable, int maxPage) {
    public enum Owner { NONE, DIRECT, PROFILE, PARENT }
}
