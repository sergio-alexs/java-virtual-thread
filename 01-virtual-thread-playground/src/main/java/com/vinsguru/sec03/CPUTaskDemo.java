package com.vinsguru.sec03;

import com.vinsguru.util.CommonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.CountDownLatch;

/**
 * Demuestra que los hilos virtuales NO son más rápidos que los hilos de plataforma
 * para tareas intensivas en CPU (CPU-bound).
 * <p>
 * La ventaja de los hilos virtuales radica en su capacidad para ser "desmontados" de su hilo portador
 * durante operaciones de bloqueo (como E/S). Sin embargo, para tareas que usan la CPU de forma
 * continua (cálculos, etc.), el hilo virtual no se puede desmontar y monopoliza su hilo portador.
 * </p><p>
 * En este escenario, el rendimiento está limitado por el número de núcleos de CPU, no por el tipo de hilo.
 * el número de núcleos de CPU.
 * </p>
 */
public class CPUTaskDemo {

    private static final Logger log = LoggerFactory.getLogger(CPUTaskDemo.class);
    // El número de tareas se establece en 3 veces el número de procesadores disponibles
    // para asegurar que haya más tareas que núcleos de CPU y así poder observar el comportamiento.
    private static final int TASKS_COUNT = 3 * Runtime.getRuntime().availableProcessors();

    /**
     * Método principal que ejecuta la comparativa de rendimiento.
     */
    public static void main(String[] args) {
        log.info("Número de tareas: {}", TASKS_COUNT);
        // Se ejecuta la comparativa 3 veces para obtener un resultado más estable.
        for (int i = 0; i < 3; i++) {
            // Mide el tiempo de ejecución con hilos virtuales.
            var totalTimeTaken = CommonUtils.timer(() -> demo(Thread.ofVirtual()));
            log.info("Tiempo total con hilos virtuales: {} ms", totalTimeTaken);
            // Mide el tiempo de ejecución con hilos de plataforma.
            totalTimeTaken = CommonUtils.timer(() -> demo(Thread.ofPlatform()));
            log.info("Tiempo total con hilos de plataforma: {} ms", totalTimeTaken);
        }

    }

    /**
     * Ejecuta un conjunto de tareas intensivas en CPU usando un tipo de hilo específico y mide el tiempo.
     * @param builder Un constructor de hilos (virtual o de plataforma).
     */
    private static void demo(Thread.Builder builder){
        // Se usa un CountDownLatch para esperar a que todas las tareas terminen antes de continuar.
        // Se inicializa con el número total de tareas.
        var latch = new CountDownLatch(TASKS_COUNT);
        for (int i = 1; i <= TASKS_COUNT; i++) {
            // Inicia un hilo para cada tarea.
            builder.start(() ->{
                Task.cpuIntensive(45); // Ejecuta la tarea intensiva en CPU.
                latch.countDown(); // Cada vez que una tarea termina, decrementa el contador del latch.
            });
        }
        try {
            // El método await() bloquea la ejecución del hilo principal hasta que el contador del latch llegue a cero.
            latch.await();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

}
