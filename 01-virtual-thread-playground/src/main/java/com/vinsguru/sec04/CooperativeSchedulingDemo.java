package com.vinsguru.sec04;

import com.vinsguru.util.CommonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

/**
 * Demuestra la planificación (scheduling) cooperativa de los hilos virtuales.
 * <p>
 * A diferencia de los hilos de plataforma, que son gestionados preferentemente (preemptive) por el
 * sistema operativo, los hilos virtuales son gestionados cooperativamente por el planificador de la JVM.
 * Esto significa que un hilo virtual que realiza una tarea larga e intensiva en CPU puede monopolizar
 * su hilo portador, impidiendo que otros hilos virtuales se ejecuten.
 * </p>
 * <p>
 * Para evitar esto, las tareas deben ser "cooperativas", es decir, deben ceder el control periódicamente.
 * Esto ocurre automáticamente en operaciones de bloqueo (E/S), pero para tareas de CPU, se puede
 * forzar con {@link Thread#yield()}. **Nota:** En una aplicación real, no deberíamos usar `yield()`
 * de esta manera. Esto es solo para fines de demostración.
 * </p>
 */
public class CooperativeSchedulingDemo {

    private static final Logger log = LoggerFactory.getLogger(CooperativeSchedulingDemo.class);

    // Bloque estático para configurar las propiedades del scheduler de hilos virtuales.
    static {
        // Forzamos al planificador a usar un único hilo de plataforma (carrier thread).
        // Esto hace que el efecto del scheduling cooperativo sea muy evidente.
        System.setProperty("jdk.virtualThreadScheduler.parallelism", "1");
        System.setProperty("jdk.virtualThreadScheduler.maxPoolSize", "1");
    }

    /**
     * Inicia tres hilos virtuales que se ejecutarán sobre un único hilo portador.
     */
    public static void main(String[] args) {

        var builder = Thread.ofVirtual();
        // Se crean tres hilos virtuales, pero no se inician todavía.
        var t1 = builder.unstarted(() -> demo(1));
        var t2 = builder.unstarted(() -> demo(2));
        var t3 = builder.unstarted(() -> demo(3));

        // Se inician los tres hilos.
        t1.start();
        t2.start();
        t3.start();

        // Se espera un tiempo para permitir que los hilos se ejecuten.
        CommonUtils.sleep(Duration.ofSeconds(2));

    }

    /**
     * Tarea que simula un trabajo e imprime su progreso.
     * @param threadNumber un número para identificar al hilo en los logs.
     */
    private static void demo(int threadNumber){
        log.info("hilo-{} iniciado", threadNumber);
        for (int i = 0; i < 10; i++) {
            log.info("hilo-{} está imprimiendo {}. Hilo: {}", threadNumber, i, Thread.currentThread());

            // Thread.yield() es una indicación explícita al planificador de que el hilo actual
            // está dispuesto a ceder su turno. En este caso, permite que el hilo virtual actual
            // sea "desmontado" del hilo portador, dando la oportunidad a otro hilo virtual de ejecutarse.
            //
            // PRUEBA: Si comentas la siguiente línea, verás que un solo hilo virtual (probablemente el hilo-1)
            // se ejecuta de principio a fin, monopolizando el único hilo portador, y los otros hilos no avanzan.
            Thread.yield(); // ¡Solo para fines de demostración!
        }
        log.info("hilo-{} finalizado", threadNumber);
    }


}
