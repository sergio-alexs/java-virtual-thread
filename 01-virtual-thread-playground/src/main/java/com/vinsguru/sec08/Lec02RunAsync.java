package com.vinsguru.sec08;

import com.vinsguru.util.CommonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;

/**
 * Demuestra el uso del método de factoría {@link CompletableFuture#runAsync(java.lang.Runnable, java.util.concurrent.Executor)}.
 * Este método es para ejecutar tareas asíncronas que no devuelven un resultado (representadas por un {@link Runnable}).
 */
public class Lec02RunAsync {

    private static final Logger log = LoggerFactory.getLogger(Lec02RunAsync.class);

    public static void main(String[] args) {
        log.info("main starts");

        // Se llama al método que crea y ejecuta la tarea asíncrona.
        runAsync()
                // thenRun() registra una acción que se ejecutará cuando el CompletableFuture
                // se complete con éxito. No recibe ningún valor, ya que el Future es de tipo Void.
                .thenRun(() -> log.info("it is done"))
                // exceptionally() es el mecanismo para manejar errores en la cadena de callbacks.
                // Si la tarea asíncrona lanza una excepción, se ejecuta el código dentro de exceptionally().
                 .exceptionally(ex -> {
                     log.info("error - {}", ex.getMessage());
                     // Debe devolver un valor del mismo tipo que el Future (en este caso, Void, por lo que se devuelve null).
                     return null;
                 });

        log.info("main ends");
        CommonUtils.sleep(Duration.ofSeconds(2));
    }

    /**
     * Crea un CompletableFuture que ejecuta una tarea Runnable en un hilo virtual.
     * @return un CompletableFuture<Void> que representa la finalización de la tarea.
     */
    private static CompletableFuture<Void> runAsync(){
        log.info("method starts");

        // runAsync ejecuta la tarea Runnable en un hilo del Executor proporcionado.
        // Aquí usamos un executor de hilos virtuales, por lo que la tarea se ejecutará en un hilo virtual.
        var cf = CompletableFuture.runAsync(() -> {
            CommonUtils.sleep(Duration.ofSeconds(1));
           // log.info("task completed");
            // Se simula un error para demostrar el funcionamiento de exceptionally().
            throw new RuntimeException("oops");
        }, Executors.newVirtualThreadPerTaskExecutor());

        log.info("method ends");
        return cf;
    }

}
