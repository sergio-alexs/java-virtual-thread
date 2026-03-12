package com.vinsguru.tripadvisor.controller;

import com.vinsguru.tripadvisor.dto.FlightReservationResponse;
import com.vinsguru.tripadvisor.dto.TripPlan;
import com.vinsguru.tripadvisor.dto.TripReservationRequest;
import com.vinsguru.tripadvisor.service.TripPlanService;
import com.vinsguru.tripadvisor.service.TripReservationService;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST que expone los endpoints para planificar y reservar viajes.
 * <p>
 * Este controlador actúa como punto de entrada para las solicitudes HTTP del cliente.
 * Maneja dos operaciones principales: la obtención de planes de viaje y la reserva de vuelos.
 * Los datos se comunican en formato JSON.
 * </p>
 * <p>
 * Endpoints disponibles:
 * <ul>
 *   <li>GET /trip/{airportCode} - Obtiene un plan de viaje completo para un destino</li>
 *   <li>POST /trip/reserve - Realiza una reserva de vuelo</li>
 * </ul>
 * </p>
 *
 * @see TripPlanService Para la lógica de obtención de planes de viaje
 * @see TripReservationService Para la lógica de reserva de vuelos
 */
@RestController
@RequestMapping("trip")
public class TripController {

    private final TripPlanService planService;
    private final TripReservationService reservationService;

    /**
     * Constructor que inyecta las dependencias de servicios.
     * <p>
     * Utiliza inyección por constructor, que es la forma recomendada en Spring
     * porque facilita las pruebas unitarias y hace que las dependencias sean inmutables.
     * </p>
     *
     * @param planService El servicio encargado de crear planes de viaje.
     * @param reservationService El servicio encargado de realizar reservas de vuelos.
     */
    public TripController(TripPlanService planService, TripReservationService reservationService) {
        this.planService = planService;
        this.reservationService = reservationService;
    }

    /**
     * Obtiene un plan de viaje completo para un destino especificado.
     * <p>
     * Esta operación GET es no-bloqueante si se utilizan hilos virtuales.
     * Internamente, el servicio realiza múltiples llamadas en paralelo a otros microservicios
     * usando un patrón de fan-out/fan-in para recopilar información de vuelos, alojamientos,
     * clima, eventos, transporte y recomendaciones.
     * </p>
     *
     * @param airportCode El código IATA del aeropuerto (ej. "JFK", "LAX", "MAD").
     * @return Un objeto {@link TripPlan} con toda la información del viaje agregada.
     */
    @GetMapping("{airportCode}")
    public TripPlan planTrip(@PathVariable String airportCode){
        return this.planService.getTripPlan(airportCode);
    }

    /**
     * Realiza una reserva de vuelo.
     * <p>
     * Este método POST busca los mejores vuelos disponibles (con el precio más bajo)
     * y realiza la reserva del vuelo seleccionado. El cliente recibe una confirmación
     * con el ID de reserva, fecha y precio.
     * </p>
     *
     * @param request La solicitud de reserva que contiene los detalles del viaje
     *               (origen, destino y fecha).
     * @return Un objeto {@link FlightReservationResponse} con la confirmación de la reserva.
     * @throws IllegalStateException Si no hay vuelos disponibles para la ruta especificada.
     */
    @PostMapping("reserve")
    public FlightReservationResponse reserveFlight(@RequestBody TripReservationRequest request){
        return this.reservationService.reserve(request);
    }

}
