package com.vinsguru.tripadvisor.dto;

/**
 * Representa una oferta de alquiler de coche.
 * <p>
 * Este Record proporciona información sobre un servicio de alquiler de vehículos
 * disponible en un destino, permitiendo a los viajeros comparar precios y elegir
 * la mejor opción para sus necesidades de transporte.
 * </p>
 *
 * @param agency El nombre de la agencia de alquiler de coches (ej. "Hertz", "Avis", "Europcar").
 * @param price El precio diario (o precio total del alquiler) en la moneda de la aplicación.
 */
public record CarRental(String agency,
                        int price) {
}
