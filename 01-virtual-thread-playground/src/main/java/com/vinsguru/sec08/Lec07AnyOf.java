package com.vinsguru.sec08;

import com.vinsguru.util.CommonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Demuestra el uso de {@link CompletableFuture#anyOf(CompletableFuture[])} para
 * obtener el resultado de la primera de varias tareas asíncronas en completarse.
 */
public class Lec07AnyOf {

    private static final Logger log = LoggerFactory.getLogger(Lec07AnyOf.class);

    public static void main(String[] args) {

            try(var executor = Executors.newVirtualThreadPerTaskExecutor()){
                // Se inician dos tareas en paralelo para obtener tarifas de dos aerolíneas.
                // Ambas tienen un retardo aleatorio para simular una carrera.
                var cf1 = getDeltaAirfare(executor);
                var cf2 = getFrontierAirfare(executor);
                // CompletableFuture.anyOf() crea un nuevo Future que se completa tan pronto como
                // CUALQUIERA de los futures proporcionados se complete. El resultado será el del
                // Future que terminó primero.
                // La llamada a .join() bloquea hasta que ese primer resultado esté disponible.
                log.info("airfare={}", CompletableFuture.anyOf(cf1, cf2).join());
            }

    }

    /**
     * Simula la obtención de una tarifa aérea de Delta con un retardo aleatorio.
     * @param executor el executor para correr la tarea.
     * @return un CompletableFuture que se completará con la tarifa de Delta.
     */
    private static CompletableFuture<String> getDeltaAirfare(ExecutorService executor){
        return CompletableFuture.supplyAsync(() -> {
            var random = ThreadLocalRandom.current().nextInt(100, 1000);
            CommonUtils.sleep(Duration.ofMillis(random));
            return "Delta-$" + random;
        }, executor);
    }

    /**
     * Simula la obtención de una tarifa aérea de Frontier con un retardo aleatorio.
     * @param executor el executor para correr la tarea.
     * @return un CompletableFuture que se completará con la tarifa de Frontier.
     */
    private static CompletableFuture<String> getFrontierAirfare(ExecutorService executor){
        return CompletableFuture.supplyAsync(() -> {
            var random = ThreadLocalRandom.current().nextInt(100, 1000);
            CommonUtils.sleep(Duration.ofMillis(random));
            return "Frontier-$" + random;
        }, executor);
    }

}
