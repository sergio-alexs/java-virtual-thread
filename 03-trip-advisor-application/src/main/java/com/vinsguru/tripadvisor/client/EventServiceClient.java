package com.vinsguru.tripadvisor.client;

import com.vinsguru.tripadvisor.dto.Event;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.client.RestClient;

import java.util.List;

/**
 * Cliente para comunicarse con el microservicio de eventos locales.
 * <p>
 * Este cliente recupera información sobre eventos que ocurren en un destino
 * (festivales, conciertos, exhibiciones, etc.) para ayudar a los viajeros a planificar
 * actividades durante su visita.
 * </p>
 */
public class EventServiceClient {

    private final RestClient client;

    /**
     * Constructor que inyecta el RestClient pre-configurado.
     *
     * @param client El cliente REST con la URL base del servicio de eventos.
     */
    public EventServiceClient(RestClient client) {
        this.client = client;
    }

    /**
     * Obtiene los eventos locales programados en un destino.
     * <p>
     * Devuelve una lista de eventos culturales, festivales y actividades especiales
     * que ocurrirán durante el período en que el viajero planea visitar el destino.
     * </p>
     *
     * @param airportCode El código IATA del destino.
     * @return Una lista de {@link Event} disponibles en ese destino.
     * @throws org.springframework.web.client.HttpClientErrorException Si hay un error HTTP.
     */
    public List<Event> getEvents(String airportCode) {
        return this.client.get()
                          .uri("{airportCode}", airportCode)
                          .retrieve()
                          .body(new ParameterizedTypeReference<List<Event>>() {
                          });
    }

}
