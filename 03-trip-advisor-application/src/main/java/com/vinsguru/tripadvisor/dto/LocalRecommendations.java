package com.vinsguru.tripadvisor.dto;

import java.util.List;

/**
 * Representa recomendaciones de lugares locales de interés en un destino.
 * <p>
 * Este Record agrupa dos tipos de recomendaciones: restaurantes donde comer experiencias
 * culinarias locales, y sitios turísticos que no deben perderse. La información proviene
 * del microservicio de recomendaciones locales.
 * </p>
 *
 * @param restaurants Una lista de nombres de restaurantes recomendados en el destino.
 *                    Idealmente lugares con buena relación calidad-precio y comida local.
 * @param sightseeing Una lista de nombres de atracciones turísticas recomendadas.
 *                    Pueden ser museos, parques, monumentos históricos, etc.
 */
public record LocalRecommendations(List<String> restaurants,
                                   List<String> sightseeing) {
}
