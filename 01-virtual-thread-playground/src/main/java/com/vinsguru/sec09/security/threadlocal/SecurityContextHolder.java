package com.vinsguru.sec09.security.threadlocal;

import com.vinsguru.sec09.security.SecurityContext;
import com.vinsguru.sec09.security.UserRole;

/**
 * Un contenedor para el {@link SecurityContext} asociado al hilo actual.
 * <p>
 * Esta clase utiliza un {@link ThreadLocal} para almacenar el contexto de seguridad,
 * asegurando que cada hilo tenga su propio contexto aislado.
 * Proporciona una API estática para acceder y gestionar dicho contexto.
 * </p>
 */
public class SecurityContextHolder {

    private static final SecurityContext ANONYMOUS_CONTEXT = new SecurityContext(0, UserRole.ANONYMOUS);
    // Se inicializa el ThreadLocal con un valor por defecto usando withInitial().
    // Esto es una buena práctica porque asegura que get() nunca devolverá null,
    // evitando la necesidad de comprobaciones de nulidad en el código cliente.
    private static final ThreadLocal<SecurityContext> contextHolder = ThreadLocal.withInitial(() -> ANONYMOUS_CONTEXT);

    /**
     * Asocia un SecurityContext al hilo actual.
     * Este método es 'package-private' para restringir su uso. Solo el servicio
     * de autenticación debería poder establecer el contexto.
     *
     * @param securityContext el contexto a establecer.
     */
    // package private
    static void setContext(SecurityContext securityContext){
        contextHolder.set(securityContext);
    }

    /**
     * Limpia el SecurityContext del hilo actual, volviendo al valor inicial (ANONYMOUS_CONTEXT).
     * Es crucial llamar a este método para evitar fugas de datos entre peticiones
     * que puedan reutilizar el mismo hilo.
     * Este método también es 'package-private'.
     */
    static void clear(){
        contextHolder.remove();
    }

    /**
     * Obtiene el SecurityContext asociado al hilo actual.
     * Este método es público para que cualquier parte de la aplicación pueda
     * acceder al contexto del usuario actual.
     *
     * @return el SecurityContext del hilo actual, nunca es {@code null}.
     */
    // public
    public static SecurityContext getContext(){
        return contextHolder.get();
    }

}
