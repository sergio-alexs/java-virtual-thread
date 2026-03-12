package com.vinsguru.tripadvisor.dto;

import java.time.LocalDate;

/**
 * Representa una oferta de vuelo disponible en el sistema.
 * <p>
 * Este Record contiene toda la información necesaria para un vuelo que puede ser consultado
 * por pasajeros. Es devuelto por el microservicio de búsqueda de vuelos y se utiliza
 * para mostrar opciones disponibles o seleccionar un vuelo para reserva.
 * </p>
 *
 * @param flightNumber El número de vuelo único (ej. "UA-234", "IB-556").
 *                      Generalmente en formato AEROLONEA-CODIGO.
 * @param airline El nombre de la aerolínea (ej. "United Airlines", "Iberia").
 * @param price El precio del vuelo en la moneda de la aplicación.
 * @param date La fecha del vuelo (formato LocalDate: YYYY-MM-DD).
 * @param flightDurationInMinutes La duración total del vuelo en minutos.
 *                                No incluye esperas en escalas.
 *
 * @see FlightReservationRequest Para la estructura de solicitud de reserva
 * @see FlightReservationResponse Para la confirmación de una reserva realizada
 */
public record Flight(String flightNumber,
                     String airline,
                     int price,
                     LocalDate date,
                     int flightDurationInMinutes) {
}
