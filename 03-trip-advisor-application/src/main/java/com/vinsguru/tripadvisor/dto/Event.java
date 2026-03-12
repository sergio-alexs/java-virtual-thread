package com.vinsguru.tripadvisor.dto;

import java.time.LocalDate;

/**
 * Representa un evento local que ocurre en un destino.
 * <p>
 * Este Record contiene información sobre actividades, festivales, conciertos o eventos culturales
 * que el viajero puede disfrutar durante su visita al destino.
 * </p>
 *
 * @param name El nombre del evento (ej. "Festival de Cine de San Sebastián").
 * @param description Descripción detallada de qué es el evento y por qué puede interesar.
 * @param date La fecha en que ocurre el evento (formato LocalDate: YYYY-MM-DD).
 */
public record Event(String name,
                    String description,
                    LocalDate date) {
}
