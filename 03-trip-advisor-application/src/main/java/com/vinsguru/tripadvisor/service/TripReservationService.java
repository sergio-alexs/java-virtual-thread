package com.vinsguru.tripadvisor.service;

import com.vinsguru.tripadvisor.client.FlightReservationServiceClient;
import com.vinsguru.tripadvisor.client.FlightSearchServiceClient;
import com.vinsguru.tripadvisor.dto.Flight;
import com.vinsguru.tripadvisor.dto.FlightReservationRequest;
import com.vinsguru.tripadvisor.dto.FlightReservationResponse;
import com.vinsguru.tripadvisor.dto.TripReservationRequest;
import org.springframework.stereotype.Service;

import java.util.Comparator;

/**
 * Servicio de dominio para procesar reservas de viajes.
 * <p>
 * Este servicio implementa la lógica de negocio para:
 * <ul>
 *   <li>Buscar vuelos disponibles entre dos destinos</li>
 *   <li>Seleccionar el vuelo más económico (mejor precio)</li>
 *   <li>Realizar la reserva del vuelo seleccionado</li>
 * </ul>
 * </p>
 * <p>
 * El servicio actúa como intermediario entre el controlador y los clientes
 * de microservicios especializados en búsqueda y reserva de vuelos.
 * </p>
 *
 * @see FlightSearchServiceClient Para búsquedas de vuelos disponibles
 * @see FlightReservationServiceClient Para realizar las reservas
 */
@Service
public class TripReservationService {

    private final FlightSearchServiceClient searchServiceClient;
    private final FlightReservationServiceClient reservationServiceClient;

    /**
     * Constructor que inyecta los clientes de servicios necesarios.
     * <p>
     * Utiliza inyección por constructor para garantizar que el servicio
     * tenga todas sus dependencias disponibles desde su creación.
     * </p>
     *
     * @param searchServiceClient El cliente para buscar vuelos disponibles.
     * @param reservationServiceClient El cliente para realizar reservas de vuelos.
     */
    public TripReservationService(FlightSearchServiceClient searchServiceClient, FlightReservationServiceClient reservationServiceClient) {
        this.searchServiceClient = searchServiceClient;
        this.reservationServiceClient = reservationServiceClient;
    }

    /**
     * Procesa una solicitud de reserva de viaje de forma completa.
     * <p>
     * El proceso consta de tres pasos:
     * <ol>
     *   <li><strong>Búsqueda:</strong> Obtiene todos los vuelos disponibles entre origen y destino</li>
     *   <li><strong>Selección:</strong> Encuentra el vuelo con el precio más bajo (mejor cliente)
     *       Lanza una excepción si no hay vuelos disponibles</li>
     *   <li><strong>Reserva:</strong> Realiza la reserva del vuelo seleccionado</li>
     * </ol>
     * </p>
     * <p>
     * Este método sigue un patrón de tratamiento secuencial (no paralelo) porque
     * cada paso depende del resultado del anterior.
     * </p>
     *
     * @param request La solicitud que contiene el aeropuerto de salida, llegada y fecha del viaje.
     * @return Un objeto {@link FlightReservationResponse} con los detalles de la reserva confirmada.
     * @throws IllegalStateException Si no hay vuelos disponibles para la ruta especificada.
     *
     * @see Flight Para más detalles sobre la estructura de los vuelos
     * @see TripReservationRequest Para la estructura de la solicitud de entrada
     * @see FlightReservationResponse Para la estructura de la respuesta
     */
    public FlightReservationResponse reserve(TripReservationRequest request){
        // Paso 1: Búsqueda - Obtener todos los vuelos disponibles
        var flights = this.searchServiceClient.getFlights(request.departure(), request.arrival());
        
        // Paso 2: Selección - Encontrar el vuelo con el precio más bajo
        // .min() devuelve un Optional que puede estar vacío si no hay vuelos
        var bestDeal = flights.stream().min(Comparator.comparingInt(Flight::price));
        
        // Si no hay vuelos, lanzamos una excepción
        var flight = bestDeal.orElseThrow(() -> new IllegalStateException("no flights found"));
        
        // Paso 3: Reserva - Crear la solicitud de reserva y realizarla
        var reservationRequest = new FlightReservationRequest(request.departure(), request.arrival(), flight.flightNumber(), request.date());
        return this.reservationServiceClient.reserve(reservationRequest);
    }

}
