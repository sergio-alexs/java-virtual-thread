package com.vinsguru.tripadvisor.dto;

import java.util.List;

/**
 * Representa un conjunto de opciones de transporte disponibles en un destino.
 * <p>
 * Este Record agrega dos tipos de transporte que los viajeros pueden utilizar una vez
 * llegados al destino: alquileres de coches privados y opciones de transporte público.
 * La información se obtiene del microservicio de transporte.
 * </p>
 *
 * @param carRentals Una lista de opciones de alquiler de coches disponibles,
 *                   incluyendo diferentes agencias con sus precios.
 * @param publicTransportations Una lista de opciones de transporte público disponibles
 *                              (autobuses, metros, trenes, etc.) con sus tarifas.
 *
 * @see CarRental Para detalles sobre opciones de alquiler de coches
 * @see PublicTransportation Para detalles sobre opciones de transporte público
 */
public record Transportation(List<CarRental> carRentals,
                             List<PublicTransportation> publicTransportations) {
}
