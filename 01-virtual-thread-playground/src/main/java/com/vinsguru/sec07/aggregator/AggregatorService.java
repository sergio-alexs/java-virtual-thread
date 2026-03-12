package com.vinsguru.sec07.aggregator;

import com.vinsguru.sec07.externalservice.Client;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

/**
 * Un servicio que agrega datos de múltiples fuentes para construir un objeto de transferencia de datos (DTO).
 * En este caso, obtiene la información de un producto y su calificación de servicios externos.
 */
public class AggregatorService {

    private final ExecutorService executorService;

    /**
     * Construye el servicio agregador con un ExecutorService.
     * @param executorService el executor que se usará para realizar las llamadas paralelas.
     */
    public AggregatorService(ExecutorService executorService) {
        this.executorService = executorService;
    }

    /**
     * Obtiene la información completa de un producto (datos y calificación) de forma concurrente.
     * @param id el ID del producto.
     * @return un {@link ProductDto} con la información agregada.
     * @throws ExecutionException si una de las tareas asíncronas falla.
     * @throws InterruptedException si el hilo es interrumpido mientras espera los resultados.
     */
    public ProductDto getProductDto(int id) throws ExecutionException, InterruptedException {
        // Envía las dos tareas (obtener producto y obtener calificación) para que se ejecuten en paralelo.
        var product = executorService.submit(() -> Client.getProduct(id));
        var rating = executorService.submit(() -> Client.getRating(id));
        // Espera a que ambas tareas terminen (usando get() que es bloqueante) y construye el DTO.
        return new ProductDto(id, product.get(), rating.get());
    }

}
