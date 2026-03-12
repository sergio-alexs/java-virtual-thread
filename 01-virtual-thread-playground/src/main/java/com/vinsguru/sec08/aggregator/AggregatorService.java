package com.vinsguru.sec08.aggregator;

import com.vinsguru.sec08.externalservice.Client;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Un servicio que agrega datos de múltiples fuentes usando CompletableFuture
 * y demuestra un manejo de errores y timeouts más avanzado.
 */
public class AggregatorService {

    private final ExecutorService executorService;

    public AggregatorService(ExecutorService executorService) {
        this.executorService = executorService;
    }

    /**
     * Obtiene la información de un producto y su calificación de forma concurrente,
     * con manejo de timeouts y valores por defecto en caso de error.
     * @param id el ID del producto.
     * @return un {@link ProductDto} con la información agregada.
     */
    public ProductDto getProductDto(int id) {
        // --- Pipeline para obtener el producto ---
        var product = CompletableFuture.supplyAsync(() -> Client.getProduct(id), executorService)
                                       // orTimeout() establece un tiempo máximo de espera. Si la tarea no se completa
                                       // en este tiempo, el Future se completa excepcionalmente con un TimeoutException.
                                       .orTimeout(1250, TimeUnit.MILLISECONDS)
                                       // exceptionally() maneja CUALQUIER excepción en las etapas anteriores (incluido el timeout).
                                       // Si ocurre un error, se devuelve un valor por defecto (null).
                                       .exceptionally(ex -> null);
        // --- Pipeline para obtener la calificación ---
        var rating = CompletableFuture.supplyAsync(() -> Client.getRating(id), executorService)
                                      // Primer exceptionally: maneja errores que ocurran DENTRO de la tarea getRating.
                                      .exceptionally(ex -> -1)
                                      // orTimeout() se aplica al resultado de la etapa anterior (el valor o -1).
                                      .orTimeout(1250, TimeUnit.MILLISECONDS)
                                      // Segundo exceptionally: maneja el TimeoutException del orTimeout.
                                      .exceptionally(ex -> -2);
        // El método join() es bloqueante. Espera a que ambos Futures se completen y devuelve sus resultados.
        // El hilo que llamó a getProductDto se bloqueará aquí.
        return new ProductDto(id, product.join(), rating.join());
    }

}
