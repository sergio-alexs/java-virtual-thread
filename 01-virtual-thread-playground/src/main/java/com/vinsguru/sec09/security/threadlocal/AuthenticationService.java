package com.vinsguru.sec09.security.threadlocal;

import com.vinsguru.sec09.security.SecurityContext;
import com.vinsguru.sec09.security.UserRole;

import java.util.Map;

/**
 * Un servicio que simula la autenticación de usuarios y gestiona el ciclo de vida
 * del contexto de seguridad en el hilo actual.
 */
public class AuthenticationService {

    // Simula una base de datos de contraseñas y roles.
    private static final String VALID_PASSWORD = "password";
    private static final Map<Integer, UserRole> USER_ROLES = Map.of(
            1, UserRole.ADMIN,
            2, UserRole.EDITOR,
            3, UserRole.VIEWER
    );

    /**
     * Simula un proceso de login, establece el contexto de seguridad, ejecuta una acción
     * y luego limpia el contexto. Este es un patrón "around" típico de los filtros web.
     *
     * @param userId el ID del usuario que intenta iniciar sesión.
     * @param password la contraseña del usuario.
     * @param runnable la acción (lógica de negocio) a ejecutar mientras el usuario está autenticado.
     */
    public static void loginAndExecute(Integer userId, String password, Runnable runnable){
        // 1. Autenticación
        if(!VALID_PASSWORD.equals(password)){
            throw new SecurityException("Invalid password for user id:" + userId);
        }
        // 2. Patrón `try-finally` para garantizar la limpieza
        try{
            // Se crea el contexto de seguridad para el usuario.
            var securityContext = new SecurityContext(userId, USER_ROLES.getOrDefault(userId, UserRole.ANONYMOUS));
            // Se establece el contexto en el ThreadLocal para el hilo actual.
            SecurityContextHolder.setContext(securityContext);
            // Se ejecuta la lógica de negocio.
            runnable.run();
        }finally {
            // Se limpia el contexto del ThreadLocal. Esto es absolutamente esencial
            // para prevenir fugas de datos entre hilos en un entorno de servidor.
            SecurityContextHolder.clear();
        }
    }

}
