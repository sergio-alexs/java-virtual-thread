package com.vinsguru.sec09;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Una introducción básica a {@link ScopedValue}, el reemplazo moderno y seguro de {@link ThreadLocal}.
 * <p>
 * {@link ScopedValue} (Valor con Ámbito) permite compartir datos de forma segura dentro
 * de un bloque de código y a través de una cadena de llamadas, sin los peligros de
 * {@link ThreadLocal}.
 * </p>
 * <p>
 * Características clave:
 * <ul>
 *     <li><b>Inmutabilidad:</b> Una vez que un valor se establece para un ámbito, no se puede cambiar dentro de ese ámbito.</li>
 *     <li><b>Gestión automática del ciclo de vida:</b> El valor solo existe dentro del ámbito definido por el método `where(...).run(...)`. No hay necesidad de limpieza manual con `remove()`, eliminando el riesgo de fugas de datos.</li>
 * </ul>
 * Nota: Esta es una característica en vista previa (preview) en JDK 21.
 */
public class Lec04ScopedValue {

    private static final Logger log = LoggerFactory.getLogger(Lec04ScopedValue.class);
    // Se crea una instancia de ScopedValue. Es inmutable y no contiene ningún valor por sí misma.
    private static final ScopedValue<String> SESSION_TOKEN = ScopedValue.newInstance();

    public static void main(String[] args) {
        log.info("Iniciando la demostración...");

        // El método `where` crea un "ámbito" donde SESSION_TOKEN está ligado al valor "session-1".
        // El método `run` ejecuta el código (en este caso, la lambda que llama a checkBinding) dentro de ese ámbito.
        ScopedValue.where(SESSION_TOKEN, "session-1")
                   .run(() -> {
                       log.info("--- Dentro del ámbito de ScopedValue ---");
                       checkBinding();
                   });

        log.info("--- Fuera del ámbito de ScopedValue ---");
        // Fuera del bloque .run(), el valor ya no está ligado.
        checkBinding();
    }

    /**
     * Comprueba si el ScopedValue está ligado y muestra su valor.
     */
    private static void checkBinding() {
        log.info("is bound? : {}", SESSION_TOKEN.isBound());
        // orElse() devuelve el valor si está ligado, o el valor por defecto si no lo está.
        log.info("value     : {}", SESSION_TOKEN.orElse("dummy token"));
    }

}
