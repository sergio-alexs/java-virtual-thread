package com.vinsguru.sec08;

import com.vinsguru.sec08.aggregator.AggregatorService;
import com.vinsguru.sec08.aggregator.ProductDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

/**
 * Demuestra el uso de {@link CompletableFuture#allOf(CompletableFuture[])} para
 * esperar a que un grupo de tareas asíncronas se complete.
 */
public class Lec06AllOf {

    private static final Logger log = LoggerFactory.getLogger(Lec06AllOf.class);

    public static void main(String[] args) {
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var aggregator = new AggregatorService(executor);

            // 1. Fan-out: Se crea una lista de CompletableFutures, uno para cada producto.
            // Cada Future representa una futura obtención de un ProductDto.
            List<CompletableFuture<ProductDto>> futures = IntStream.rangeClosed(1, 10)
                                                                    .mapToObj(id -> CompletableFuture.supplyAsync(() -> aggregator.getProductDto(id), executor))
                                                                    .toList();

            // 2. Sincronización: Se espera a que TODAS las tareas finalicen.
            // CompletableFuture.allOf() crea un nuevo Future que se completa solo cuando todos
            // los futures proporcionados se han completado.
            // La llamada a .join() en este Future agregado bloquea el hilo `main` hasta
            // que ese punto de sincronización se alcanza.
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

            log.info("Todas las tareas han completado. Recolectando resultados...");

            // 3. Recolección: Se extraen los resultados de los Futures individuales.
            // Como hemos esperado a `allOf`, ahora sabemos que todos los futures están completos.
            // Las llamadas a .join() aquí no se bloquearán, ya que simplemente extraen
            // el resultado ya disponible.
            var list = futures.stream()
                              .map(CompletableFuture::join)
                              .toList();

            log.info("list: {}", list);
            log.info("list size: {}", list.size());
        }
    }


}
