package com.vinsguru.tripadvisor.client;

import com.vinsguru.tripadvisor.dto.Weather;
import org.springframework.web.client.RestClient;

/**
 * Cliente para comunicarse con el microservicio del pronóstico del tiempo.
 * <p>
 * Este cliente recupera información sobre las condiciones climáticas esperadas
 * en un destino, permitiendo que los viajeros preparen el equipaje y actividades adecuados.
 * </p>
 */
public class WeatherServiceClient {

    private final RestClient restClient;

    /**
     * Constructor que inyecta el RestClient pre-configurado.
     *
     * @param restClient El cliente REST con la URL base del servicio de clima.
     */
    public WeatherServiceClient(RestClient restClient) {
        this.restClient = restClient;
    }

    /**
     * Obtiene el pronóstico del tiempo para un destino.
     * <p>
     * Devuelve información sobre temperatura y condiciones climáticas esperadas
     * para el destino especificado.
     * </p>
     *
     * @param airportCode El código IATA del destino.
     * @return Un objeto {@link Weather} con la información climática.
     * @throws org.springframework.web.client.HttpClientErrorException Si hay un error HTTP.
     */
    public Weather getWeather(String airportCode) {
        return this.restClient.get()
                              .uri("{airportCode}", airportCode)
                              .retrieve()
                              .body(Weather.class);
    }

}
