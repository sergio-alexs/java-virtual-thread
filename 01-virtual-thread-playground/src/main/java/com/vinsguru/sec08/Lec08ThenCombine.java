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
 * Demuestra el uso de {@link CompletableFuture#thenCombine(CompletableFuture, java.util.function.BiFunction)}
 * para componer el resultado de dos tareas asíncronas de forma no bloqueante.
 */
public class Lec08ThenCombine {

    private static final Logger log = LoggerFactory.getLogger(Lec08ThenCombine.class);
    // Un record para encapsular la información de la tarifa aérea.
    record Airfare(String airline, int amount) {}

    public static void main(String[] args) {
        try(var executor = Executors.newVirtualThreadPerTaskExecutor()){
            // Se inician dos tareas asíncronas para obtener tarifas de dos aerolíneas.
            var cf1 = getDeltaAirfare(executor);
            var cf2 = getFrontierAirfare(executor);

            // Se construye un pipeline declarativo y no bloqueante:
            var bestDeal = cf1
                    // 1. thenCombine: Espera a que cf1 y cf2 se completen. Luego, toma sus dos resultados
                    // (a y b) y aplica la función para encontrar la tarifa más barata.
                    // Retorna un NUEVO CompletableFuture con el resultado de esta comparación.
                    .thenCombine(cf2, (a, b) -> a.amount() <= b.amount() ? a : b)
                    // 2. thenApply: Se encadena a la etapa anterior. Toma el resultado de thenCombine
                    // (la mejor tarifa) y aplica una transformación: un descuento del 10%.
                    // Retorna OTRO NUEVO CompletableFuture con el resultado final.
                    .thenApply(af -> new Airfare(af.airline(), (int) (af.amount() * 0.9)))
                    // 3. join: Se llama al final de toda la cadena. Bloquea el hilo `main`
                    // y espera a que todo el pipeline se complete para obtener el resultado final.
                    .join();

            log.info("best deal={}", bestDeal);
        }
    }

    /**
     * Simula la obtención de una tarifa aérea de Delta.
     */
    private static CompletableFuture<Airfare> getDeltaAirfare(ExecutorService executor){
        return CompletableFuture.supplyAsync(() -> {
            var random = ThreadLocalRandom.current().nextInt(100, 1000);
            CommonUtils.sleep(Duration.ofMillis(random));
            log.info("Delta-{}", random);
            return new Airfare("Delta", random);
        }, executor);
    }

    /**
     * Simula la obtención de una tarifa aérea de Frontier.
     */
    private static CompletableFuture<Airfare> getFrontierAirfare(ExecutorService executor){
        return CompletableFuture.supplyAsync(() -> {
            var random = ThreadLocalRandom.current().nextInt(100, 1000);
            CommonUtils.sleep(Duration.ofMillis(random));
            log.info("Frontier-{}", random);
            return new Airfare("Frontier", random);
        }, executor);
    }

}
