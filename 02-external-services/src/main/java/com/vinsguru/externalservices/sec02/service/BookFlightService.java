
package com.vinsguru.externalservices.sec02.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vinsguru.externalservices.sec02.dto.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
/**
 * Servicio para gestionar la búsqueda y reserva de vuelos.
 * Carga los datos de los vuelos desde un archivo JSON y proporciona métodos para interactuar con ellos.
 */
@Service
public class BookFlightService {
    // Inyecta el recurso (archivo) 'flights.json'.
    @Value("classpath:flights.json")
    private Resource resource;
    // Inyecta el ObjectMapper de Jackson para la manipulación de JSON.
    @Autowired
    private ObjectMapper mapper;
    // Mapa para almacenar los vuelos por código de aeropuerto.
    private Map<String, Flights> map;
    // Mapa anidado para un acceso más rápido a un vuelo específico por código de aeropuerto y número de vuelo.
    private Map flightsMap;

    /**
     * Inicializa el servicio cargando los datos de vuelos desde el archivo 'flights.json'.
     * Los datos se estructuran en mapas para un acceso eficiente.
     * @throws IOException si ocurre un error al leer el archivo.
     */
    @PostConstruct
    private void init() throws IOException {

        List<Flights> flightInternals = (List) this.mapper.readValue(this.resource.getInputStream(), new TypeReference<List<Flights>>() {
        });

        this.map = (Map) flightInternals.stream().collect(Collectors.toMap(Flights::airportCode, Function.identity()));

        this.flightsMap = (Map) flightInternals.stream().map((f) -> {
            return new Pair(f.airportCode(), (Map) f.flights().stream().collect(Collectors.toMap(Flight::flightNumber, Function.identity())));
        }).collect(Collectors.toMap(Pair::code, Pair::map));
    }

    /**
     * Comprueba si un código de aeropuerto es válido.
     * @param airportCode El código de aeropuerto a validar.
     * @return true si el código existe en los datos cargados, false en caso contrario.
     */
    public boolean isAirportCodeValid(String airportCode) {
        return this.map.containsKey(airportCode);
    }

    /**
     * Comprueba si un número de vuelo es válido para un aeropuerto de llegada específico.
     * @param airportCode El código del aeropuerto de llegada.
     * @param flightNumber El número de vuelo a validar.
     * @return true si el número de vuelo es válido para ese aeropuerto, false en caso contrario.
     */
    public boolean isFlightNumberValid(String airportCode, String flightNumber) {
        return ((Map<?, ?>) this.flightsMap.get(airportCode)).containsKey(flightNumber);
    }

    /**
     * Obtiene la lista de vuelos para un aeropuerto de llegada.
     * @param airportCode El código del aeropuerto de llegada.
     * @return Una lista de objetos Flight.
     */
    public List<Flight> getFlights(String airportCode) {
        return ((Flights) this.map.get(airportCode)).flights();
    }

    /**
     * Crea una respuesta de reserva de vuelo a partir de una solicitud.
     * Simula el proceso de reserva generando un ID de reserva y obteniendo el precio del vuelo.
     * @param request La solicitud de reserva de vuelo.
     * @return Un objeto FlightReservationResponse con los detalles de la reserva.
     */
    public FlightReservationResponse book(FlightReservationRequest request) {
        return new FlightReservationResponse(UUID.randomUUID(), request.departure(), request.arrival(), request.flightNumber(), request.tripDate(), ((Flight) ((Map) this.flightsMap.get(request.arrival())).get(request.flightNumber())).price());
    }
}
