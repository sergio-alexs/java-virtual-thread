package com.vinsguru.tripadvisor.client;

import com.vinsguru.tripadvisor.dto.Accommodation;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.client.RestClient;

import java.util.List;

/**
 * Cliente para comunicarse con el microservicio de alojamientos.
 * <p>
 * Este cliente se comunica con el servicio externo especializado en proporcionar
 * información sobre opciones de alojamiento disponibles en un destino.
 * Utiliza {@link RestClient} para manejar las peticiones HTTP.
 * </p>
 */
public class AccommodationServiceClient {

    private final RestClient client;

    /**
     * Constructor que inyecta el RestClient pre-configurado.
     *
     * @param client El cliente REST con la URL base del servicio de alojamientos.
     */
    public AccommodationServiceClient(RestClient client) {
        this.client = client;
    }

    /**
     * Obtiene todas las opciones de alojamiento disponibles para un destino.
     * <p>
     * Realiza una petición GET al microservicio de alojamientos. La respuesta
     * contiene una lista de todos los alojamientos (hoteles, apartamentos, etc.)
     * disponibles en ese destino, con sus precios y calificaciones.
     * </p>
     *
     * @param airportCode El código IATA del destino (ej. "BCN", "MAD", "AMS").
     * @return Una lista de {@link Accommodation} con las opciones de alojamiento.
     *         Lista vacía si no hay alojamientos disponibles.
     * @throws org.springframework.web.client.HttpClientErrorException Si hay un error HTTP.
     */
    public List<Accommodation> getAccommodations(String airportCode) {
        return this.client.get()
                          .uri("{airportCode}", airportCode) // Se añade el código de aeropuerto a la URL base.
                          .retrieve() // Ejecuta la petición y obtiene la respuesta.
                          // Deserializa el cuerpo de la respuesta JSON a una lista de alojamientos.
                          // ParameterizedTypeReference es necesario para tipos genéricos como List<T>.
                          .body(new ParameterizedTypeReference<List<Accommodation>>() {
                          });
    }

}
