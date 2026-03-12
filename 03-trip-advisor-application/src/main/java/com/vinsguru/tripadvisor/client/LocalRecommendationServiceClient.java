package com.vinsguru.tripadvisor.client;

import com.vinsguru.tripadvisor.dto.LocalRecommendations;
import org.springframework.web.client.RestClient;

/**
 * Cliente para comunicarse con el microservicio de recomendaciones locales.
 * <p>
 * Este cliente obtiene recomendaciones personalizadas sobre lugares de interés local,
 * incluyendo restaurantes y atracciones turísticas en un destino.
 * </p>
 */
public class LocalRecommendationServiceClient {

    private final RestClient restClient;

    /**
     * Constructor que inyecta el RestClient pre-configurado.
     *
     * @param restClient El cliente REST con la URL base del servicio de recomendaciones.
     */
    public LocalRecommendationServiceClient(RestClient restClient) {
        this.restClient = restClient;
    }

    /**
     * Obtiene las recomendaciones locales para un destino.
     * <p>
     * Devuelve una colección de restaurantes recomendados y atracciones turísticas
     * que el viajero puede disfrutar en el destino.
     * </p>
     *
     * @param airportCode El código IATA del destino.
     * @return Un objeto {@link LocalRecommendations } con restaurantes y atracciones.
     * @throws org.springframework.web.client.HttpClientErrorException Si hay un error HTTP.
     */
    public LocalRecommendations getRecommendations(String airportCode) {
        return this.restClient.get()
                              .uri("{airportCode}", airportCode)
                              .retrieve()
                              .body(LocalRecommendations.class);
    }

}
