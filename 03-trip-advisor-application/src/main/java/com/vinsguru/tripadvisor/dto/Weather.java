package com.vinsguru.tripadvisor.dto;

/**
 * Representa el pronóstico del tiempo para un destino.
 * <p>
 * Este Record contiene información básica sobre las condiciones climáticas esperadas
 * en un lugar, útil para que los viajeros planifiquen qué prendas empacar y qué actividades realizar.
 * </p>
 *
 * @param temperature La temperatura esperada en grados Celsius (o la unidad configurada).
 * @param conditions Descripción textual del estado del clima (ej. "Soleado", "Nublado",
 *                  "Lluvioso", "Tormentoso", "Parcialmente Nublado").
 */
public record Weather(int temperature,
                      String conditions){
}
