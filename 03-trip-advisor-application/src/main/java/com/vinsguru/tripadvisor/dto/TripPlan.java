package com.vinsguru.tripadvisor.dto;

import java.util.List;

/**
 * Representa un plan de viaje completo para un destino específico.
 * <p>
 * Este Record (una forma moderna en Java 16+) es un Data Transfer Object (DTO) que agrega
 * toda la información relevante obtenida de diferentes microservicios en una única estructura.
 * Se utiliza para devolver una respuesta completa al cliente con todas las opciones disponibles
 * para planificar y disfrutar de un viaje.
 * </p>
 * <p>
 * Un Record en Java genera automáticamente:
 * <ul>
 *   <li>Constructor que acepta todos los parámetros</li>
 *   <li>Getters para cada campo (named como el parámetro)</li>
 *   <li>Métodos {@code equals()}, {@code hashCode()} y {@code toString()}</li>
 * </ul>
 * </p>
 *
 * @param airportCode El código IATA del aeropuerto del destino (ej. "MAD", "BCN").
 * @param accommodations Una lista de opciones de alojamiento disponibles en el destino.
 *                        Puede estar vacía si no hay resultados o si hay error.
 * @param weather El pronóstico del tiempo esperado en el destino.
 *                Puede ser null si no se pudo obtener la información.
 * @param events Una lista de eventos locales que ocurren en el destino.
 *               Puede estar vacía si no hay eventos programados.
 * @param localRecommendations Recomendaciones de restaurantes y atracciones turísticas locales.
 *                             Puede ser null si no se pudo obtener.
 * @param transportation Opciones de transporte incluyendo alquiler de coches y transporte público.
 *                       Puede ser null si no está disponible.
 *
 * @see Accommodation Para detalles sobre opciones de alojamiento
 * @see Weather Para detalles sobre el pronóstico del tiempo
 * @see Event Para detalles sobre eventos locales
 * @see LocalRecommendations Para detalles sobre recomendaciones locales
 * @see Transportation Para detalles sobre opciones de transporte
 */
public record TripPlan(String airportCode,
                       List<Accommodation> accommodations,
                       Weather weather,
                       List<Event> events,
                       LocalRecommendations localRecommendations,
                       Transportation transportation) {
}
