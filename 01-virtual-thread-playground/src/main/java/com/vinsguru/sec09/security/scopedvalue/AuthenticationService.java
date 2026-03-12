package com.vinsguru.sec09.security.scopedvalue;

import com.vinsguru.sec09.security.SecurityContext;
import com.vinsguru.sec09.security.UserRole;

import java.util.Map;

/**
 * Servicio de autenticación que utiliza {@link ScopedValue} para gestionar el contexto.
 * Esta es la implementación moderna y recomendada.
 */
public class AuthenticationService {

    private static final String VALID_PASSWORD = "password";
    private static final Map<Integer, UserRole> USER_ROLES = Map.of(
            1, UserRole.ADMIN,
            2, UserRole.EDITOR,
            3, UserRole.VIEWER
    );

    /**
     * Valida al usuario y ejecuta una acción dentro de un ámbito (scope) autenticado.
     * @param userId el ID del usuario.
     * @param password la contraseña del usuario.
     * @param runnable la acción a ejecutar.
     */
    public static void loginAndExecute(Integer userId, String password, Runnable runnable) {
        if (!VALID_PASSWORD.equals(password)) {
            throw new SecurityException("Invalid password for user id:" + userId);
        }
        var securityContext = new SecurityContext(userId, USER_ROLES.getOrDefault(userId, UserRole.ANONYMOUS));
        // Se liga el contexto de seguridad a la "llave" del ScopedValue.
        // El runnable se ejecuta dentro de este ámbito. No se necesita limpieza manual.
        ScopedValue.where(SecurityContextHolder.getScopedValue(), securityContext)
                   .run(runnable);
    }

    /**
     * Ejecuta una acción temporalmente con privilegios de administrador.
     * Esto demuestra la capacidad de "rebinding" (re-ligadura) de ScopedValue.
     * @param runnable la acción a ejecutar con privilegios elevados.
     */
    public static void runAsAdmin(Runnable runnable) {
        // Se obtiene el contexto actual para preservar el ID de usuario.
        var securityContext = SecurityContextHolder.getScopedValue()
                                                   .orElseThrow(() -> new SecurityException("User must login"));
        // Se crea un nuevo contexto "elevado" con el rol de ADMIN.
        var elevatedContext = new SecurityContext(securityContext.userId(), UserRole.ADMIN);
        // Se ejecuta la acción en un nuevo ámbito anidado donde el usuario es temporalmente administrador.
        // Al salir de este bloque `run`, el contexto volverá a ser el que era antes.
        ScopedValue.where(SecurityContextHolder.getScopedValue(), elevatedContext)
                   .run(runnable);
    }

}
