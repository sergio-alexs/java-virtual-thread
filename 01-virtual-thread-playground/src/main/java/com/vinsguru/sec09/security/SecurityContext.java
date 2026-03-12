package com.vinsguru.sec09.security;

/**
 * Un objeto inmutable (record) que contiene la información de seguridad del usuario actual.
 *
 * @param userId el ID del usuario.
 * @param role el rol del usuario (ej. ADMIN, EDITOR).
 */
public record SecurityContext(Integer userId,
                              UserRole role) {

    /**
     * Comprueba si el rol actual del usuario tiene los permisos requeridos.
     * <p>
     * La lógica se basa en la jerarquía implícita del enum {@link UserRole}, donde un
     * ordinal más bajo significa más privilegios (ADMIN=0, EDITOR=1, VIEWER=2, etc.).
     * Un usuario tiene permiso si su nivel de rol es igual o superior (es decir, su
     * número ordinal es menor o igual) al rol requerido.
     * </p>
     * @param requiredRole el rol mínimo requerido para la operación.
     * @return {@code true} si el usuario tiene permiso, {@code false} en caso contrario.
     */
    public boolean hasPermission(UserRole requiredRole){
        // Ejemplo: Si el rol actual es ADMIN (ordinal 0) y el requerido es EDITOR (ordinal 1), 0 <= 1 es true.
        // Si el rol actual es VIEWER (2) y el requerido es EDITOR (1), 2 <= 1 es false.
        return this.role.ordinal() <= requiredRole.ordinal();
    }

}
