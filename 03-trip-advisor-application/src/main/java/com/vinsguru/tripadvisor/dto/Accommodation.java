package com.vinsguru.tripadvisor.dto;

/**
 * Representa una opción de alojamiento disponible.
 * <p>
 * Este Record encapsula la información esencial de un lugar de hospedaje (hotel, apartamento, etc.)
 * que el viajero puede considerar. Los datos se obtienen del microservicio de alojamientos.
 * </p>
 *
 * @param name El nombre del establecimiento (ej. "Hotel Hilton Madrid", "Apartamento Centro").
 * @param type El tipo de alojamiento como categoría (ej. "Hotel", "Apartamento", "Hostal", "Resort").
 * @param price El precio por noche en la moneda de la aplicación.
 * @param rating La calificación del alojamiento en una escala (generalmente 0.0 a 5.0).
 *               Basada en opiniones de huéspedes previos.
 */
public record Accommodation(String name,
                            String type,
                            int price,
                            double rating) {
}
