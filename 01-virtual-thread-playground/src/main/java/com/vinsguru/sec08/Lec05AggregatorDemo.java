package com.vinsguru.sec08;

import com.vinsguru.sec08.aggregator.AggregatorService;
import com.vinsguru.sec08.aggregator.ProductDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Punto de entrada para demostrar el funcionamiento del {@link AggregatorService}
 * que utiliza `CompletableFuture` con manejo de errores y timeouts.
 */
public class Lec05AggregatorDemo {

    private static final Logger log = LoggerFactory.getLogger(Lec05AggregatorDemo.class);

    public static void main(String[] args) {
        // Se crea un ExecutorService que usará hilos virtuales.
        var executor = Executors.newVirtualThreadPerTaskExecutor();
        // Se instancia el servicio agregador, inyectándole el executor.
        var aggregator = new AggregatorService(executor);

        // Se llama al método para obtener el DTO del producto.
        // El hilo `main` se bloqueará en esta llamada hasta que `getProductDto` retorne,
        // ya que el método `getProductDto` internamente usa `join()`.
        ProductDto dto = aggregator.getProductDto(1);

        log.info("product={}", dto);

        // Es importante cerrar el executor cuando ya no se necesita,
        // especialmente si no se usa un bloque try-with-resources.
        executor.shutdown();
    }

}
