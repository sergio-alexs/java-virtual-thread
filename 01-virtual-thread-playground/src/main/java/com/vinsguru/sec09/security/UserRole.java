package com.vinsguru.sec09.security;

/**
 * Define los roles de usuario en el sistema.
 * La jerarquía de permisos se basa en el orden de declaración (usando el método `ordinal()`),
 * donde ADMIN (0) es el más alto y ANONYMOUS (3) el más bajo.
 */
public enum UserRole {

    /**
     * Rol de Administrador, con todos los permisos.
     */
    ADMIN,
    /**
     * Rol de Editor, con permisos de edición y visualización.
     */
    EDITOR,
    /**
     * Rol de Visualizador, solo con permisos de lectura.
     */
    VIEWER,
    /**
     * Rol para usuarios no autenticados, sin permisos.
     */
    ANONYMOUS;

}
