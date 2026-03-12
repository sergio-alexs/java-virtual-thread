package com.vinsguru.externalservices.sec02.dto;

import java.time.LocalDate;
import java.util.UUID;
/**
 * Representa la respuesta de una reserva de vuelo exitosa.
 * Es un 'record' de Java, que es una clase inmutable para contener datos.
 * @param reservationId ID único de la reserva.
 * @param departure Aeropuerto de salida.
 * @param arrival Aeropuerto de llegada.
 * @param flightNumber Número de vuelo.
 * @param tripDate Fecha del viaje.
 * @param price Precio del vuelo.
 */
public record FlightReservationResponse(UUID reservationId, String departure, String arrival, String flightNumber, LocalDate tripDate, int price) {
}