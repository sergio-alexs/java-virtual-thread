package com.vinsguru.tripadvisor.dto;

import java.time.LocalDate;

/**
 * Solicitud del cliente para reservar un viaje.
 * <p>
 * Este Record Data Transfer Object (DTO) encapsula los datos básicos necesarios
 * para procesar una solicitud de reserva de un viaje completo. Es enviado por el cliente
 * (a través del controlador) al servicio de reservas.
 * </p>
 * <p>
 * La solicitud es simple pero contiene los elementos clave para una reserva de vuelo,
 * que es el componente principal del proceso de reserva de viaje.
 * </p>
 *
 * @param departure El código IATA del aeropuerto de salida (ej. "MAD", "BCN", "AMS").
 * @param arrival El código IATA del aeropuerto de llegada (ej. "JFK", "LAX", "CDG").
 * @param date La fecha del viaje (formato LocalDate: YYYY-MM-DD).
 *
 * @see FlightReservationResponse Para la respuesta de confirmación de reserva
 * @see TripReservationRequest Para entender el flujo de reserva
 */
public record TripReservationRequest(String departure,
                                     String arrival,
                                     LocalDate date) {
}
