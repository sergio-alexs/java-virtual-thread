package com.vinsguru.sec05;

import com.vinsguru.util.CommonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Demuestra cómo evitar el "thread pinning" utilizando {@link ReentrantLock}
 * en secciones críticas que contienen operaciones de E/S (Entrada/Salida).
 * <p>
 * Esta clase es la solución al problema presentado en {@link Lec03ThreadPinning}.
 * Al reemplazar el bloque `synchronized` por un {@link ReentrantLock}, se evita
 * la fijación del hilo portador.
 * </p>
 * <p>
 * Cuando un hilo virtual realiza una operación de bloqueo (simulada aquí con `sleep`) dentro de una
 * sección protegida por un `ReentrantLock`, el hilo virtual es "desmontado" de su
 * hilo portador, liberándolo para que ejecute otras tareas. Así, el planificador (scheduler)
 * puede seguir funcionando eficientemente. Si se ejecuta este código con la propiedad
 * `-Djdk.tracePinnedThreads`, no se mostrarán advertencias de "pinning".
 * </p>
 */
public class Lec05ReentrantLockWithIO {

    private static final Logger log = LoggerFactory.getLogger(Lec05ReentrantLockWithIO.class);
    private static final Lock lock = new ReentrantLock();

    // Habilita el rastreo de hilos fijados para demostrar que ReentrantLock no causa este problema.
    static {
        System.setProperty("jdk.tracePinnedThreads", "short");
    }

    public static void main(String[] args) {

        demo(Thread.ofVirtual());

        CommonUtils.sleep(Duration.ofSeconds(15));

    }

    /**
     * Inicia un conjunto de tareas para demostrar que no hay "pinning".
     * @param builder El constructor de hilos a utilizar.
     */
    private static void demo(Thread.Builder builder){

        // 50 hilos intentan actualizar el documento. Se ejecutarán uno tras otro
        // debido al 'lock', pero NO fijarán el hilo portador durante la espera de E/S.
        for (int i = 0; i < 50; i++) {
            builder.start(() -> {
                log.info("Update started. {}", Thread.currentThread());
                updateSharedDocument();
                log.info("Update ended. {}", Thread.currentThread());
            });
        }

        // 3 hilos obtienen perfiles. Estas tareas pueden ejecutarse concurrentemente
        // mientras los otros hilos están bloqueados en el 'sleep' dentro del 'lock',
        // porque los hilos portadores están libres para ser usados.
        for (int i = 0; i < 3; i++) {
            builder.start(() -> {
                log.info("Fetch started. {}", Thread.currentThread());
                fetchUserProfile();
                log.info("Fetch ended. {}", Thread.currentThread());
            });
        }

    }

    /**
     * Tarea de E/S que ahora usa {@link ReentrantLock} para la sincronización.
     * Esto evita el "thread pinning".
     */
    private static void updateSharedDocument(){
        try{
            // Se adquiere el cerrojo.
            lock.lock();
            // Se simula una operación de E/S que toma tiempo. Durante este 'sleep',
            // el hilo virtual es desmontado, liberando al hilo portador.
            CommonUtils.sleep(Duration.ofSeconds(10));
        }finally {
            // Se libera el cerrojo en un bloque 'finally' para garantizar que siempre se libere.
            lock.unlock();
        }
    }

    /**
     * Simula otra tarea de E/S no sincronizada.
     */
    private static void fetchUserProfile(){
        CommonUtils.sleep(Duration.ofSeconds(1));
    }

}