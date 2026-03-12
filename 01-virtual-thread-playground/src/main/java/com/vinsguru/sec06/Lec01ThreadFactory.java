package com.vinsguru.sec06;

import com.vinsguru.util.CommonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.concurrent.ThreadFactory;

/**
 * Demuestra el uso de un {@link ThreadFactory} para crear hilos.
 * <p>
 * Un {@link ThreadFactory} es un objeto que encapsula la lógica de creación de nuevos hilos.
 * Permite centralizar y estandarizar la configuración de los hilos (si son virtuales o de plataforma,
 * sus nombres, si son daemon, su prioridad, etc.) en un solo lugar.
 * </p>
 * <p>
 * El patrón de factoría desacopla el código que necesita ejecutar tareas del código que
 * crea los hilos. En aplicaciones reales, las factorías de hilos se suelen pasar a los
 * {@link java.util.concurrent.ExecutorService}.
 * </p>
 */
public class Lec01ThreadFactory {

    private static final Logger log = LoggerFactory.getLogger(Lec01ThreadFactory.class);

    public static void main(String[] args) {

        // Se obtiene una factoría a partir de un Thread.Builder.
        // Esta factoría en particular creará hilos virtuales con el prefijo "vins" y un número secuencial.
        demo(Thread.ofVirtual().name("vins", 1).factory());

        CommonUtils.sleep(Duration.ofSeconds(3));

    }

    /**
     * Demuestra el uso de la factoría para crear múltiples hilos.
     * <p>
     * Cada hilo "padre" creado por la factoría, a su vez, crea un hilo "hijo" usando la misma factoría,
     * ilustrando cómo se puede pasar y reutilizar. Dado que los hilos virtuales son muy ligeros,
     * este patrón de crear hilos dentro de otros hilos es viable y eficiente.
     * </p>
     * @param factory La factoría de hilos a utilizar.
     */
    private static void demo(ThreadFactory factory){
        for (int i = 0; i < 30; i++) {
            // Se usa la factoría para crear un nuevo hilo "padre".
            var t = factory.newThread(() -> {
                log.info("Task started. {}", Thread.currentThread());
                // El hilo padre crea un hilo hijo usando la misma factoría.
                var ct = factory.newThread(() -> {
                    log.info("Child task started. {}", Thread.currentThread());
                    CommonUtils.sleep(Duration.ofSeconds(2));
                    log.info("Child task ended. {}", Thread.currentThread());
                });
                ct.start();
                log.info("Task ended. {}", Thread.currentThread());
            });
            t.start();
        }
    }

}
