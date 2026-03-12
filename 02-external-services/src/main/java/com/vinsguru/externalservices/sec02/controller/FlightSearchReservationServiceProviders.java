
package com.vinsguru.externalservices.sec02.controller;

import com.vinsguru.externalservices.sec02.dto.Flight;
import com.vinsguru.externalservices.sec02.dto.FlightReservationRequest;
import com.vinsguru.externalservices.sec02.dto.FlightReservationResponse;
import com.vinsguru.externalservices.sec02.service.BookFlightService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import java.time.Duration;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
/**
 * Controlador REST para los servicios de búsqueda y reserva de vuelos.
 * Simula tiempos de respuesta para emular llamadas a servicios externos.
 */
@RestController
@RequestMapping({"sec02"})
@Api(
        tags = {"sec02"}
)
public class FlightSearchReservationServiceProviders {
    // Retraso en la respuesta para los puntos de conexión de este controlador, por defecto 500ms.
    @Value("${delay.response:500}")
    private Integer responseDelay;

    // Servicio que contiene la lógica de negocio para la reserva de vuelos.
    private final BookFlightService bookFlightService;

    /**
     * Constructor para inyectar el servicio de reserva de vuelos.
     * @param bookFlightService El servicio para gestionar vuelos.
     */
    public FlightSearchReservationServiceProviders(BookFlightService bookFlightService) {
        this.bookFlightService = bookFlightService;
    }

    /**
     * Busca vuelos disponibles entre un código de aeropuerto de salida y uno de llegada.
     * @param departureCode Código del aeropuerto de salida.
     * @param arrivalCode Código del aeropuerto de llegada.
     * @return Un Mono que emite una respuesta con la lista de vuelos o un 404 si los códigos no son válidos.
     */
    @GetMapping({"flight/search/{departureCode}/{arrivalCode}"})
    @ApiOperation(
            value = "Flights Search Service",
            notes = "Provides the list of available flights for the given search criteria.\nPlease use one of these codes <code>JFK, ATL, LAS, LAX, ORD, SFO, MIA, SEA, BOS, DFW, DEN, IAH, MCO, IAD, PHL</code>\nThis service takes <b>500ms</b> to respond.\n"
    )
    public Mono<ResponseEntity<List<Flight>>> getFlights(@PathVariable String departureCode, @PathVariable String arrivalCode) {
        return Mono.delay(Duration.ofMillis(this.responseDelay))
                .filter(delaySignal -> this.bookFlightService.isAirportCodeValid(departureCode) && this.bookFlightService.isAirportCodeValid(arrivalCode))
                .map(delaySignal -> this.bookFlightService.getFlights(arrivalCode))
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    /**
     * Reserva un vuelo basado en la solicitud proporcionada.
     * @param request Un Mono que contiene la solicitud de reserva de vuelo.
     * @return Un Mono que emite una respuesta con los detalles de la reserva o un 400 (Bad Request) si la solicitud no es válida.
     */
    @PostMapping({"flight/reserve"})
    @ApiOperation(
            value = "Flights Reservation Service",
            notes = "To reserve the flight, provide valid arrival airport code and the corresponding flight number.\nPlease use one of these codes <code>JFK, ATL, LAS, LAX, ORD, SFO, MIA, SEA, BOS, DFW, DEN, IAH, MCO, IAD, PHL</code>\nThis service takes <b>500ms</b> to respond.\n"
    )
    public Mono<ResponseEntity<FlightReservationResponse>> book(@RequestBody Mono<FlightReservationRequest> request) {
        var validatedRequest = Mono.delay(Duration.ofMillis(this.responseDelay))
                .then(request)
                .filter(flightRequest -> this.bookFlightService.isFlightNumberValid(flightRequest.arrival(), flightRequest.flightNumber()));

        return validatedRequest.map(this.bookFlightService::book)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.badRequest().build());
    }
}
