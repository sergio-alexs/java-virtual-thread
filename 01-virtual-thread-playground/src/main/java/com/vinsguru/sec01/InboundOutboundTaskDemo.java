package com.vinsguru.sec01;

import java.util.concurrent.CountDownLatch;

/**
 * Demuestra operaciones de bloqueo (blocking) usando hilos de plataforma y virtuales.
 * <p>
 * Esta clase explora cómo se comportan diferentes tipos de hilos al ejecutar tareas
 * que son intensivas en E/S (Entrada/Salida), es decir, que pasan la mayor parte del
 * tiempo esperando una respuesta (ej. de una red, base de datos o disco).
 * </p>
 */
public class InboundOutboundTaskDemo {

    // Un número alto de hilos de plataforma. Cada uno de estos hilos se mapea a un hilo del
    // sistema operativo, lo que consume una cantidad significativa de memoria y recursos.
    // Crear 10,000 puede llevar a un error `OutOfMemoryError` en muchas máquinas.
    private static final int MAX_PLATFORM = 10_000;

    // Un número más bajo de hilos virtuales para que la salida de la demo sea legible.
    // Podríamos crear millones de hilos virtuales sin problemas.
    private static final int MAX_VIRTUAL = 20;

    /**
     * Método principal que ejecuta las demostraciones de hilos.
     * @param args Argumentos de la línea de comandos (no utilizados).
     * @throws InterruptedException si el hilo es interrumpido mientras espera.
     */
    public static void main(String[] args) throws InterruptedException {
        // Descomenta los métodos para probar cada demostración.
        platformThreadDemo1();
        // virtualThreadDemo();
    }

    /**
     * Demostración 1: Crea un gran número de hilos de plataforma usando el constructor básico.
     * Cada hilo ejecuta una tarea de E/S. Observar el consumo de recursos del sistema
     * al ejecutar esto es un buen ejercicio para ver el coste de los hilos de plataforma.
     */
    private static void platformThreadDemo1(){
        for (int i = 0; i < MAX_PLATFORM; i++) {
            final int j = i; // La variable debe ser final o efectivamente final para ser usada en la lambda.
            Thread thread = new Thread(() -> Task.ioIntensive(j));
            thread.start();
        }
    }

    /**
     * Demostración 2: Crea hilos de plataforma usando un {@link Thread.Builder}.
     * El builder permite configurar propiedades de los hilos, como el nombre, de forma fluida.
     */
    private static void platformThreadDemo2(){
        // Crea un builder para hilos de plataforma, nombrando los hilos secuencialmente (ej: vins-1, vins-2...).
        var builder = Thread.ofPlatform().name("vins", 1);
        for (int i = 0; i < MAX_PLATFORM; i++) {
            final int j = i;
            // Crea un hilo no iniciado (unstarted) y luego lo arranca.
            Thread thread = builder.unstarted(() -> Task.ioIntensive(j));
            thread.start();
        }
    }

    /**
     * Demostración 3: Crea hilos de plataforma "daemon" y espera a que terminen.
     * <p>Los hilos daemon no impiden que la JVM se cierre. Se usa un {@link CountDownLatch}
     * para asegurar que el método `main` espere a que todos los hilos terminen su tarea.
     * </p>
     * @throws InterruptedException si el hilo principal es interrumpido mientras espera en el `await()`.
     */
    private static void platformThreadDemo3() throws InterruptedException {
        // Un latch (cerrojo) para esperar a que los MAX_PLATFORM hilos completen su ejecución.
        var latch = new CountDownLatch(MAX_PLATFORM);
        var builder = Thread.ofPlatform().daemon().name("daemon", 1);
        for (int i = 0; i < MAX_PLATFORM; i++) {
            final int j = i;
            Thread thread = builder.unstarted(() -> {
                Task.ioIntensive(j);
                // Cada hilo, al terminar, decrementa el contador del latch.
                latch.countDown();
            });
            thread.start();
        }
        // El hilo principal se bloquea aquí hasta que el contador del latch llegue a cero.
        latch.await();
    }

    /**
     * Demostración con hilos virtuales.
     * <p>Los hilos virtuales son gestionados por la JVM y no se mapean 1:1 con los hilos del SO,
     * lo que los hace extremadamente ligeros y perfectos para tareas con bloqueo de E/S.
     * </p>
     * <ul>
     *     <li>Por defecto, los hilos virtuales son hilos daemon.</li>
     *     <li>No tienen un nombre por defecto a menos que se asigne uno explícitamente.</li>
     * </ul>
     * @throws InterruptedException si el hilo principal es interrumpido mientras espera en el `await()`.
     */
    private static void virtualThreadDemo() throws InterruptedException {
        var latch = new CountDownLatch(MAX_VIRTUAL);
        var builder = Thread.ofVirtual().name("virtual-", 1);
        for (int i = 0; i < MAX_VIRTUAL; i++) {
            final int j = i;
            Thread thread = builder.unstarted(() -> {
                Task.ioIntensive(j);
                latch.countDown();
            });
            thread.start();
        }
        latch.await();
    }

}
