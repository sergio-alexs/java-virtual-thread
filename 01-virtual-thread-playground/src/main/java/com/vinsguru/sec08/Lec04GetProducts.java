package com.vinsguru.sec08;

import com.vinsguru.sec08.externalservice.Client;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;

/**
 * Demuestra cómo obtener múltiples productos en paralelo usando CompletableFuture.
 * <p>
 * Este ejemplo es similar a uno visto con `ExecutorService.submit`, pero ahora
 * utiliza el método de factoría `CompletableFuture.supplyAsync`.
 * </p>
 */
public class Lec04GetProducts {

    private static final Logger log = LoggerFactory.getLogger(Lec04GetProducts.class);

    public static void main(String[] args) {

        // Se utiliza un executor de hilos virtuales para las tareas de E/S.
        try(var executor = Executors.newVirtualThreadPerTaskExecutor()){

            // 1. Fan-out: Se inician las 3 tareas en paralelo.
            // Las llamadas a supplyAsync no son bloqueantes y retornan inmediatamente un CompletableFuture.
            var product1 = CompletableFuture.supplyAsync(() -> Client.getProduct(1), executor);
            var product2 = CompletableFuture.supplyAsync(() -> Client.getProduct(2), executor);
            var product3 = CompletableFuture.supplyAsync(() -> Client.getProduct(3), executor);

            // 2. Recolección: Se obtienen los resultados.
            // Aunque las tareas se ejecutan en paralelo, la obtención de los resultados aquí es
            // secuencial y bloqueante. El hilo `main` se bloquea en cada llamada a `get()`.
            log.info("product-1: {}", product1.get());
            log.info("product-2: {}", product2.get());
            log.info("product-3: {}", product3.get());

        } catch (ExecutionException | InterruptedException e) {
            throw new RuntimeException(e);
        }

    }

}
