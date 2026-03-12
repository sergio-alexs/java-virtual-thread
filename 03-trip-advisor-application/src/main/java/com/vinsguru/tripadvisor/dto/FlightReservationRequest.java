package com.vinsguru.tripadvisor.dto;

import java.time.LocalDate;

/**
 * Solicitud para reservar un vuelo especificado.
 * <p>
 * Este Record contiene todos los detalles necesarios para realizar una reserva de un vuelo
 * en particular. Es generado internamente por el servicio de reservas después de procesar
 * una solicitud de viaje y seleccionar el mejor vuelo disponible.
 * </p>
 * <p>
 * Es diferente a {@link TripReservationRequest} porque especifica el número de vuelo
 * exacto a reservar, mientras que TripReservationRequest solo proporciona origen y destino.
 * </p>
 *
 * @param departure El código IATA del aeropuerto de salida.
 * @param arrival El código IATA del aeropuerto de llegada.
 * @param flightNumber El número exacto del vuelo a reservar (ej. "UA-234").
 * @param tripDate La fecha del viaje (formato LocalDate: YYYY-MM-DD).
 *
 * @see TripReservationRequest Para entender cómo se obtiene esta información
 * @see FlightReservationResponse Para la respuesta de confirmación
 */
public record FlightReservationRequest(String departure,
                                       String arrival,
                                       String flightNumber,
                                       LocalDate tripDate) {
}
