package com.offeria.service;

import com.offeria.security.AuthUser;

/** Points d'extension métier (règles spécifiques) branchés sur le CRUD générique. */
public interface CrudHook<E> {
    default void beforeCreate(E entity, AuthUser user) {}
    default void afterCreate(E entity, AuthUser user) {}
    default void beforeUpdate(E entity, AuthUser user) {}
    default void beforeDelete(E entity, AuthUser user) {}
    default void onStatusChange(E entity, String oldStatus, String newStatus, AuthUser user) {}
}
