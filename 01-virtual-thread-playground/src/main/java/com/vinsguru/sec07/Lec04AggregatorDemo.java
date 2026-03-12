package com.vinsguru.sec07;

import com.vinsguru.sec07.aggregator.AggregatorService;
import com.vinsguru.sec07.aggregator.ProductDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;

/**
 * Demuestra el patrón de "agregador de servicios".
 * <p>
 * Este patrón consiste en consultar múltiples servicios (o realizar múltiples tareas)
 * en paralelo y luego agregar sus resultados. Aquí, se solicita la información
 * de 50 productos. Para cada producto, se obtiene su información y su calificación
 * de servicios simulados.
 * </p>
 */
public class Lec04AggregatorDemo {

    private static final Logger log = LoggerFactory.getLogger(Lec04AggregatorDemo.class);

    public static void main(String[] args) {

        // Se crea un ExecutorService que usará hilos virtuales, ideal para las llamadas de E/S.
        // También se instancia el servicio agregador, inyectándole el executor.
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var aggregator = new AggregatorService(executor);

            // 1. Fan-out: Se envían todas las tareas en paralelo.
            // Para cada ID de producto del 1 al 50, se envía una tarea para obtener el ProductDto.
            // El resultado es una lista de Futures, donde cada Future representa un ProductDto futuro.
            var futures = IntStream.rangeClosed(1, 50)
                                   .mapToObj(id -> executor.submit(() -> aggregator.getProductDto(id)))
                                   .toList();
            // 2. Agregación: Se esperan los resultados y se recolectan.
            // Se convierte la lista de Futures en una lista de ProductDtos.
            // El método `toProductDto` llamará a future.get(), bloqueando hasta que el resultado esté listo.
            var list = futures.stream()
                              .map(Lec04AggregatorDemo::toProductDto)
                              .toList();

            log.info("list: {}", list);
        }

    }

    /**
     * Método de ayuda para extraer el resultado de un Future, manejando las excepciones.
     * @param future El Future que contiene el ProductDto.
     * @return El ProductDto obtenido.
     * @throws RuntimeException si la obtención del resultado falla.
     */
    private static ProductDto toProductDto(Future<ProductDto> future){
        try {
            // get() es una operación bloqueante.
            return future.get();
        }catch (Exception e){
            // Se envuelve la excepción comprobada en una excepción de tiempo de ejecución.
            throw new RuntimeException(e);
        }
    }

}
