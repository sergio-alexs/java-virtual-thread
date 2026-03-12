package com.vinsguru.sec07;

import com.vinsguru.util.CommonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Demuestra que {@link ExecutorService} ahora extiende {@link AutoCloseable},
 * permitiendo su uso en un bloque try-with-resources.
 * <p>
 * Este es un cambio importante en Java moderno, ya que simplifica la gestión
 * del ciclo de vida de un ExecutorService. Al usar try-with-resources, se garantiza
 * que el método `shutdown()` del ExecutorService se llame automáticamente al salir
 * del bloque, previniendo fugas de hilos en aplicaciones de corta duración.
 * </p>
 */
public class Lec01AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(Lec01AutoCloseable.class);

    public static void main(String[] args) {
        // withAutoCloseable();
        withoutAutoCloseable();
    }

    /**
     * Muestra la forma tradicional de manejar un ExecutorService antes de que fuera AutoCloseable.
     * Es necesario llamar explícitamente a `shutdown()` para terminar el hilo del executor.
     * Si se olvida, la JVM podría no terminar.
     */
    private static void withoutAutoCloseable(){
        ExecutorService executorService = Executors.newSingleThreadExecutor();
        try {
            executorService.submit(Lec01AutoCloseable::task);
            log.info("Tarea enviada (sin AutoCloseable)");
        } finally {
            // Es crucial llamar a shutdown() para permitir que la aplicación termine correctamente.
            executorService.shutdown();
        }
    }

    /**
     * Muestra la forma moderna y recomendada de usar un ExecutorService.
     * Al declararlo en el bloque try-with-resources, el compilador inserta
     * automáticamente la llamada a `close()` (que en ExecutorService invoca a `shutdown()`)
     * al final del bloque.
     */
    private static void withAutoCloseable(){
        try(var executorService = Executors.newSingleThreadExecutor()){
            executorService.submit(Lec01AutoCloseable::task);
            executorService.submit(Lec01AutoCloseable::task);
            executorService.submit(Lec01AutoCloseable::task);
            executorService.submit(Lec01AutoCloseable::task);
            log.info("Tareas enviadas (con AutoCloseable)");
        }
    }

    private static void task(){
        CommonUtils.sleep(Duration.ofSeconds(1));
        log.info("task executed");
    }

}
