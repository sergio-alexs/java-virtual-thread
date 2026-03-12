package com.vinsguru.sec07.aggregator;

/**
 * Un Objeto de Transferencia de Datos (DTO) inmutable para representar la información agregada de un producto.
 * <p>
 * Un {@code record} de Java es una clase concisa para contener datos. Automáticamente
 * provee constructores, `getters`, `equals()`, `hashCode()` y `toString()`.
 * </p>
 *
 * @param id el identificador único del producto.
 * @param description la descripción del producto obtenida del servicio de productos.
 * @param rating la calificación del producto obtenida del servicio de calificaciones.
 */
public record ProductDto(int id,
                         String description,
                         int rating) {
}
