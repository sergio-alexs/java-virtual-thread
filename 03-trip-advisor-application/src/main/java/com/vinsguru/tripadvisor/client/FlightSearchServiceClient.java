package com.vinsguru.tripadvisor.client;

import com.vinsguru.tripadvisor.dto.Flight;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.client.RestClient;

import java.util.List;

/**
 * Cliente para comunicarse con el microservicio de búsqueda de vuelos.
 * <p>
 * Este cliente encapsula la lógica de comunicación con un servicio externo especializando en
 * búsquedas de vuelos disponibles entre dos destinos. Utiliza {@link RestClient} de Spring
 * para realizar peticiones HTTP de forma no-bloqueante (especialmente con hilos virtuales).
 * </p>
 * <p>
 * Responsabilidades:
 * <ul>
 *   <li>Construir la URL de la petición GET correctamente</li>
 *   <li>Serializar/deserializar datos JSON</li>
 *   <li>Manejar la respuesta HTTP del servidor</li>
 *   <li>Propagar excepciones si la comunicación falla</li>
 * </ul>
 * </p>
 * <p>
 * <strong>Patrón utilizado:</strong> Cliente REST básico sin reintentos ni circuit breaker.
 * Si el microservicio no responde, la excepción se propaga hacia arriba al servicio de dominio.
 * </p>
 *
 * @see org.springframework.web.client.RestClient Para entender el cliente HTTP utilizado
 * @see FlightSearchServiceClient#getFlights(String, String) Para el único método público
 */
public class FlightSearchServiceClient {

    private final RestClient client;

    /**
     * Constructor que inyecta la instancia de RestClient pre-configurada.
     * <p>
     * El RestClient es proporcionado por Spring mediante inyección de dependencias.
     * Es pre-configurado en {@link com.vinsguru.tripadvisor.config.ServiceClientsConfig}
     * con la URL base del servicio de búsqueda de vuelos.
     * </p>
     *
     * @param client El cliente REST pre-configurado con la URL base y configuración HTTP.
     */
    public FlightSearchServiceClient(RestClient client) {
        this.client = client;
    }

    /**
     * Busca y recupera vuelos disponibles entre dos destinos.
     * <p>
     * Este método realiza una petición GET al microservicio de búsqueda de vuelos.
     * La URL se construye combine la URL base con las variables de ruta especificadas
     * (ej: "https://flight-service.com/MAD/JFK").
     * </p>
     * <p>
     * <strong>Comportamiento:</strong>
     * <ul>
     *   <li>No es bloqueante si se ejecuta en hilos virtuales</li>
     *   <li>Deserializa la respuesta JSON a una lista de objetos {@link Flight}</li>
     *   <li>Si la respuesta es vacía, devuelve una lista vacía (no null)</li>
     *   <li>Si hay error HTTP (4xx, 5xx), lanza {@link org.springframework.web.client.HttpClientErrorException}</li>
     * </ul>
     * </p>
     *
     * @param departure El código IATA del aeropuerto de salida (ej. "MAD" para Madrid).
     * @param arrival El código IATA del aeropuerto de llegada (ej. "JFK" para Nueva York).
     * @return Una lista de {@link Flight} que cumplen con los criterios de búsqueda.
     *         Lista vacía si no hay vuelos disponibles para esa ruta.
     * @throws org.springframework.web.client.HttpClientErrorException Si hay un error HTTP
     *         (cliente de error como 404, 400, etc).
     * @throws org.springframework.web.client.HttpServerErrorException Si hay un error en el servidor
     *         (error 5xx como 500, 503, etc).
     * @throws org.springframework.web.client.ResourceAccessException Si hay un problema de conectividad.
     */
    public List<Flight> getFlights(String departure, String arrival){
        return this.client.get()
                // La URI se construye con dos variables de ruta.
                .uri("/{departure}/{arrival}", departure, arrival)
                .retrieve()
                .body(new ParameterizedTypeReference<List<Flight>>() {
                });
    }

}
