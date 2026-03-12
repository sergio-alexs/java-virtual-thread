package com.vinsguru.tripadvisor.client;

import com.vinsguru.tripadvisor.dto.Transportation;
import org.springframework.web.client.RestClient;

/**
 * Cliente para comunicarse con el microservicio de transporte.
 * <p>
 * Este cliente obtiene información sobre las opciones de transporte disponibles
 * en un destino, incluyendo alquiler de coches y sistemas de transporte público.
 * </p>
 */
public class TransportationServiceClient {

    private final RestClient restClient;

    /**
     * Constructor que inyecta el RestClient pre-configurado.
     *
     * @param restClient El cliente REST con la URL base del servicio de transporte.
     */
    public TransportationServiceClient(RestClient restClient) {
        this.restClient = restClient;
    }

    /**
     * Obtiene las opciones de transporte disponibles en un destino.
     * <p>
     * Incluye tanto servicios de alquiler de vehículos como opciones de transporte
     * público (autobuses, metros, trenes, etc.).
     * </p>
     *
     * @param airportCode El código IATA del destino.
     * @return Un objeto {@link Transportation} con todas las opciones de transporte.
     * @throws org.springframework.web.client.HttpClientErrorException Si hay un error HTTP.
     */
    public Transportation getTransportation(String airportCode) {
        return this.restClient.get()
                              .uri("{airportCode}", airportCode)
                              .retrieve()
                              .body(Transportation.class);
    }

}
