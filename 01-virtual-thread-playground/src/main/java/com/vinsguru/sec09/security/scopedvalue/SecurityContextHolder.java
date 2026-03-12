package com.vinsguru.sec09.security.scopedvalue;

import com.vinsguru.sec09.security.SecurityContext;
import com.vinsguru.sec09.security.UserRole;

/**
 * Un contenedor para el {@link SecurityContext} del hilo actual, implementado con {@link ScopedValue}.
 * <p>
 * Esta es la versión moderna y segura del SecurityContextHolder basado en ThreadLocal.
 * </p>
 */
public class SecurityContextHolder {

    private static final SecurityContext ANONYMOUS_CONTEXT = new SecurityContext(0, UserRole.ANONYMOUS);
    // Se crea la instancia de ScopedValue, que actúa como una "llave" inmutable para el valor.
    private static final ScopedValue<SecurityContext> CONTEXT = ScopedValue.newInstance();

    /**
     * Expone la instancia de ScopedValue para ser usada por servicios de confianza dentro del mismo paquete.
     * Es 'package-private' para que solo el AuthenticationService pueda ligar valores a esta llave.
     * @return la instancia de ScopedValue que actúa como llave.
     */
    // package private
    static ScopedValue<SecurityContext> getScopedValue(){
        return CONTEXT;
    }

    /**
     * Obtiene el SecurityContext asociado al ámbito actual.
     * @return el SecurityContext ligado actualmente, o un contexto ANONYMOUS si no hay ninguno.
     */
    // public
    public static SecurityContext getContext(){
        // orElse() es la forma segura de obtener un valor, proveyendo un default si no está ligado.
        return CONTEXT.orElse(ANONYMOUS_CONTEXT);
    }

}
