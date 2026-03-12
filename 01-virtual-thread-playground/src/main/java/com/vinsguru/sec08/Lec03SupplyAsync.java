package com.vinsguru.sec08;

import com.vinsguru.util.CommonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.function.Supplier;

/**
 * Demuestra el uso del método de factoría {@link CompletableFuture#supplyAsync(Supplier, java.util.concurrent.Executor)}.
 * Este método es para ejecutar tareas asíncronas que SÍ devuelven un resultado (representadas por un {@link Supplier}).
 */
public class Lec03SupplyAsync {

    private static final Logger log = LoggerFactory.getLogger(Lec03SupplyAsync.class);

    public static void main(String[] args) {
        log.info("main starts");
        // Obtenemos el CompletableFuture de la tarea asíncrona.
        var cf = slowTask();
        // thenAccept() recibe el resultado de la tarea (un String) y lo consume.
        // Es un callback no bloqueante.
        cf.thenAccept(v -> log.info("value={}", v));

        // log.info("value={}", cf.join());
        log.info("main ends");

        CommonUtils.sleep(Duration.ofSeconds(2));
    }

    /**
     * Crea un CompletableFuture que obtiene un valor de forma asíncrona.
     * @return un CompletableFuture<String> que se completará con el valor "hi".
     */
    private static CompletableFuture<String> slowTask(){
        log.info("method starts");
        // supplyAsync ejecuta la tarea de tipo Supplier. A diferencia de un Runnable,
        // un Supplier devuelve un valor.
        var cf = CompletableFuture.supplyAsync(() -> {
            CommonUtils.sleep(Duration.ofSeconds(1));
            return "hi";
        }, Executors.newVirtualThreadPerTaskExecutor());
        log.info("method ends");
        return cf;
    }

}
