package com.vinsguru.sec05;

import com.vinsguru.util.CommonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Demuestra cómo usar {@link ReentrantLock} para evitar condiciones de carrera y "thread pinning".
 * <p>
 * A diferencia del bloque `synchronized`, {@link ReentrantLock} es un mecanismo de bloqueo explícito.
 * Ofrece más flexibilidad y, lo que es más importante en el contexto de Project Loom, es
 * "consciente" de los hilos virtuales.
 * </p>
 * <p>
 * Cuando un hilo virtual intenta adquirir un `ReentrantLock` y este está ocupado, el hilo virtual
 * puede ser "desmontado" de su hilo portador. El hilo portador queda libre para ejecutar otras
 * tareas, evitando así el "pinning". Por esta razón, {@link ReentrantLock} es la opción preferida
 * sobre `synchronized` cuando se trabaja con hilos virtuales.
 * </p>
 */
public class Lec04ReentrantLock {

    private static final Logger log = LoggerFactory.getLogger(Lec04ReentrantLock.class);
    // Se crea una instancia de ReentrantLock para proteger la sección crítica.
    private static final Lock lock = new ReentrantLock();
    private static final List<Integer> list = new ArrayList<>();

    public static void main(String[] args) {

        // Se usa el mismo patrón que en los ejemplos de condición de carrera.
        demo(Thread.ofVirtual());

        CommonUtils.sleep(Duration.ofSeconds(2));

        // Gracias al uso de ReentrantLock, el resultado será el correcto: 10000.
        log.info("list size: {}", list.size());
    }

    /**
     * Inicia 50 hilos que ejecutarán una tarea que modifica una lista compartida.
     * @param builder El constructor de hilos a utilizar.
     */
    private static void demo(Thread.Builder builder){
        for (int i = 0; i < 50; i++) {
            builder.start(() -> {
                log.info("Task started. {}", Thread.currentThread());
                for (int j = 0; j < 200; j++) {
                    inMemoryTask();
                }
                log.info("Task ended. {}", Thread.currentThread());
            });
        }
    }

    /**
     * Tarea que modifica la lista compartida de forma segura usando un {@link ReentrantLock}.
     */
    private static void inMemoryTask(){
        try{
            // 1. Adquirir el cerrojo.
            // Si otro hilo ya lo tiene, este hilo se bloqueará (y será desmontado si es virtual)
            // hasta que el cerrojo sea liberado.
            lock.lock();
            // --- INICIO DE LA SECCIÓN CRÍTICA ---
            // Solo un hilo puede ejecutar este código a la vez.
            list.add(1);
            // --- FIN DE LA SECCIÓN CRÍTICA ---
        }finally {
            // 2. Liberar el cerrojo.
            // Es CRUCIAL hacerlo en un bloque `finally` para garantizar que el cerrojo se libere
            // siempre, incluso si ocurre una excepción dentro del bloque `try`. Si no se hiciera así,
            // el cerrojo podría quedar bloqueado permanentemente, causando un "deadlock".
            lock.unlock();
        }
    }

}
