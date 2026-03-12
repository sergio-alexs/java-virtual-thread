package com.vinsguru.sec05;

import com.vinsguru.util.CommonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

/**
 * Demuestra el fenómeno de "Thread Pinning" (fijación de hilos) en hilos virtuales.
 * <p>
 * El "pinning" ocurre cuando un hilo virtual ejecuta una operación de bloqueo (como esperar por E/S)
 * dentro de un bloque `synchronized`. En esta situación, el hilo virtual **no puede ser desmontado**
 * de su hilo portador (el hilo real del sistema operativo que lo está ejecutando).
 * </p><p>
 * Como resultado, el hilo portador también se bloquea, impidiendo que pueda ser utilizado por otros
 * hilos virtuales. Esto anula la principal ventaja de los hilos virtuales para tareas de E/S y
 * puede degradar severamente el rendimiento de la aplicación.
 * </p>
 */
public class Lec03ThreadPinning {

    private static final Logger log = LoggerFactory.getLogger(Lec03ThreadPinning.class);
    private static final int TASKS = 50;

    /*
     * Para detectar si los hilos virtuales están siendo fijados en tu aplicación,
     * puedes usar el siguiente argumento en la JVM:
     *   -Djdk.tracePinnedThreads=full  (proporciona una traza de pila completa)
     *   -Djdk.tracePinnedThreads=short (proporciona un resumen)
     * Al ejecutar con esta propiedad, la JVM advertirá sobre los hilos fijados.
     */
    static {
        System.setProperty("jdk.tracePinnedThreads", "short");
    }

    public static void main(String[] args) {

        // Se ejecuta la demostración usando hilos virtuales.
        demo(Thread.ofVirtual());

        // Se espera un tiempo para que las tareas se completen.
        CommonUtils.sleep(Duration.ofSeconds(12));

    }

    /**
     * Inicia un conjunto de tareas que compiten por un recurso sincronizado y otras que no.
     * @param builder El constructor de hilos a utilizar.
     */
    private static void demo(Thread.Builder builder){

        // Se inician 50 tareas que intentan actualizar un documento compartido.
        // Como el método updateSharedDocument() está sincronizado, se ejecutarán secuencialmente.
        for (int i = 0; i < TASKS; i++) {
            builder.start(() -> {
                log.info("Update started. {}", Thread.currentThread());
                updateSharedDocument();
                log.info("Update ended. {}", Thread.currentThread());
            });
        }
    }

    /**
     * Simula una tarea de E/S (p. ej., actualizar un documento) que requiere sincronización.
     * <p>
     * Cuando un hilo virtual entra en este método `synchronized` y luego se encuentra con una
     * operación de bloqueo (simulada aquí con `sleep`), el hilo virtual queda "fijado"
     * a su hilo portador. El hilo portador no puede ser liberado para ejecutar otras tareas
     * y queda bloqueado junto con el hilo virtual.
     * </p><p>
     * Al ejecutar con la propiedad `-Djdk.tracePinnedThreads`, la JVM advertirá sobre este problema.
     * Verás que las tareas `updateSharedDocument` se ejecutan una tras otra, bloqueando a todo el sistema
     * si el pool de hilos portadores es pequeño.
     * </p>
     */
    private static synchronized void updateSharedDocument(){
        CommonUtils.sleep(Duration.ofSeconds(10));
    }
}