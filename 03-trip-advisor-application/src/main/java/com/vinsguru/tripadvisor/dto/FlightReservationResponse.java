package com.vinsguru.tripadvisor.dto;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Respuesta de confirmación para una reserva de vuelo exitosa.
 * <p>
 * Este Record contiene toda la información de confirmación para una reserva de vuelo realizada.
 * Se devuelve al cliente después de procesar exitosamente una solicitud de reserva.
 * El cliente debe guardar el {@code reservationId} como comprobante y referencia de su reserva.
 * </p>
 * <p>
 * Nota importante: Este objeto representa una reserva confirmada y pagada. El cliente
 * recibe la confirmación del total pagado (price) junto con todos los detalles del vuelo.
 * </p>
 *
 * @param reservationId El identificador único de la reserva (UUID).
 *                       Se utiliza para rastrear y consultar la reserva posteriormente.
 * @param departure El código IATA del aeropuerto de salida.
 * @param arrival El código IATA del aeropuerto de llegada.
 * @param flightNumber El número del vuelo reservado.
 * @param tripDate La fecha del viaje (formato LocalDate: YYYY-MM-DD).
 * @param price El precio total pagado por la reserva en la moneda de la aplicación.
 *
 * @see FlightReservationRequest Para la solicitud que generó esta respuesta
 * @see java.util.UUID Para entender el identificador de reserva
 */
public record FlightReservationResponse(UUID reservationId,
                                        String departure,
                                        String arrival,
                                        String flightNumber,
                                        LocalDate tripDate,
                                        int price) {
}
