
package com.vinsguru.externalservices.sec02.controller;

import com.vinsguru.externalservices.sec02.dto.Accommodation;
import com.vinsguru.externalservices.sec02.dto.Event;
import com.vinsguru.externalservices.sec02.dto.LocalRecommendations;
import com.vinsguru.externalservices.sec02.dto.Transportation;
import com.vinsguru.externalservices.sec02.dto.Trip;
import com.vinsguru.externalservices.sec02.dto.Weather;
import com.vinsguru.externalservices.sec02.service.TripService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import java.time.Duration;
import java.util.List;
import java.util.function.Function;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
/**
 * Controlador REST que proporciona puntos de conexión para diversos servicios de planificación de viajes.
 * Cada punto de conexión simula una llamada a un servicio externo con un retraso configurable.
 */
@RestController
@RequestMapping({"sec02"})
@Api(
        tags = {"sec02"}
)
public class TripPlanningServiceProviders {
    // Logger para registrar información, advertencias y errores.
    private static final Logger log = LoggerFactory.getLogger(TripPlanningServiceProviders.class);
    // Inyecta el valor de la propiedad 'delay.response'. Si no se define, usa 1000ms por defecto.
    // Este valor simula el tiempo de respuesta de un servicio externo.
    @Value("${delay.response:1000}")
    private Integer delay;
    // Inyección de dependencia del servicio que gestiona la lógica de los viajes.
    @Autowired
    private TripService tripService;

    /**
     * Obtiene la lista de alojamientos disponibles cerca de un aeropuerto específico.
     * @param airportCode El código del aeropuerto (ej. JFK, ATL).
     * @return Un Mono que emite una respuesta con la lista de alojamientos o un error 404 si no se encuentra.
     */
    @GetMapping({"accommodations/{airportCode}"})
    @ApiOperation(
            value = "Accommodation Service",
            notes = "Provides the list of available accommodations near the given airport code for the user to plan their trip.\nPlease use one of these codes <code>JFK, ATL, LAS, LAX, ORD, SFO, MIA, SEA, BOS, DFW, DEN, IAH, MCO, IAD, PHL</code>\n"
    )
    public Mono<ResponseEntity<List<Accommodation>>> getAccommodation(@PathVariable String airportCode) {
        return this.get(airportCode, Trip::accommodations);
    }

    /**
     * Obtiene la información meteorológica para la ciudad asociada a un código de aeropuerto.
     * @param airportCode El código del aeropuerto.
     * @return Un Mono que emite una respuesta con el tiempo o un error 404.
     */
    @GetMapping({"weather/{airportCode}"})
    @ApiOperation(
            value = "Weather Service",
            notes = "Provides the weather information for the specified city associated with the given airport code, helping users in trip planning.\nPlease use one of these codes <code>JFK, ATL, LAS, LAX, ORD, SFO, MIA, SEA, BOS, DFW, DEN, IAH, MCO, IAD, PHL</code>\n"
    )
    public Mono<ResponseEntity<Weather>> getWeather(@PathVariable String airportCode) {
        return this.get(airportCode, Trip::weather);
    }

    /**
     * Proporciona una lista de eventos culturales y recreativos en la ciudad de un aeropuerto.
     * @param airportCode El código del aeropuerto.
     * @return Un Mono que emite una respuesta con la lista de eventos o un error 404.
     */
    @GetMapping({"events/{airportCode}"})
    @ApiOperation(
            value = "Event Service",
            notes = "Provides information about cultural and recreational events, such as shows, exhibitions, and performances, in the designated city linked to the provided airport code, assisting users with trip planning.\nPlease use one of these codes <code>JFK, ATL, LAS, LAX, ORD, SFO, MIA, SEA, BOS, DFW, DEN, IAH, MCO, IAD, PHL</code>\n"
    )
    public Mono<ResponseEntity<List<Event>>> getEvents(@PathVariable String airportCode) {
        return this.get(airportCode, Trip::events);
    }

    /**
     * Recupera recomendaciones locales de restaurantes y lugares de interés.
     * @param airportCode El código del aeropuerto.
     * @return Un Mono que emite una respuesta con las recomendaciones locales o un error 404.
     */
    @GetMapping({"local-recommendations/{airportCode}"})
    @ApiOperation(
            value = "Local Recommendation Service",
            notes = "Retrieve local recommendations for restaurants and sightseeing in the city associated with the provided airport code. This API helps users discover popular dining options and tourist attractions, enhancing their travel experience.\nPlease use one of these codes <code>JFK, ATL, LAS, LAX, ORD, SFO, MIA, SEA, BOS, DFW, DEN, IAH, MCO, IAD, PHL</code>\n"
    )
    public Mono<ResponseEntity<LocalRecommendations>> getRecommendations(@PathVariable String airportCode) {
        return this.get(airportCode, Trip::localRecommendations);
    }

    /**
     * Proporciona opciones de transporte, como alquiler de coches y transporte público.
     * @param airportCode El código del aeropuerto.
     * @return Un Mono que emite una respuesta con las opciones de transporte o un error 404.
     */
    @GetMapping({"transportation/{airportCode}"})
    @ApiOperation(
            value = "Transportation Service",
            notes = "Access transportation options for the city associated with the provided airport code, including car rentals and public transportation.\nPlease use one of these codes <code>JFK, ATL, LAS, LAX, ORD, SFO, MIA, SEA, BOS, DFW, DEN, IAH, MCO, IAD, PHL</code>\n"
    )
    public Mono<ResponseEntity<Transportation>> getTransportation(@PathVariable String airportCode) {
        return this.get(airportCode, Trip::transportation);
    }

    /**
     * Método genérico para obtener datos de un viaje, aplicar una función y devolver una respuesta HTTP.
     * Simula un retraso para emular una llamada a un servicio de red.
     * @param airportCode El código del aeropuerto para buscar el viaje.
     * @param function La función a aplicar sobre el objeto Trip para extraer la información deseada.
     * @param <R> El tipo del resultado que se devolverá en el cuerpo de la respuesta.
     * @return Un Mono que emite una ResponseEntity con los datos extraídos o un 404 si no se encuentra el viaje.
     */
    private <R> Mono<ResponseEntity<R>> get(String airportCode, Function<Trip, R> function) {
        return Mono.delay(Duration.ofMillis((long)this.delay)).then(Mono.justOrEmpty(this.tripService.getTrip(airportCode))).map(function).map(ResponseEntity::ok).defaultIfEmpty(ResponseEntity.notFound().build());
    }
}
