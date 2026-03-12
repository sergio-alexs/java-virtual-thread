
package com.vinsguru.externalservices.sec02.service;

import java.util.Objects;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;
/**
 * Un servicio de prueba que se ejecuta al inicio de la aplicación para verificar la integridad de los datos.
 * Implementa CommandLineRunner, por lo que el método 'run' se ejecuta después de que el contexto de Spring se haya cargado.
 */
@Service
public class TestService implements CommandLineRunner {
    // Inyección del servicio para reservar vuelos.
    @Autowired
    private BookFlightService service;
    // Inyección del servicio que gestiona la información de los viajes.
    @Autowired
    private TripService tripService;

    /**
     * Este método se ejecuta al arrancar la aplicación.
     * Verifica que todos los códigos de aeropuerto predefinidos sean válidos y que tengan datos de viaje asociados.
     * @param args Argumentos de la línea de comandos (no se usan aquí).
     * @throws Exception Si la verificación de datos falla, se lanza una RuntimeException.
     */
    public void run(String... args) throws Exception {
        Set<String> set = Set.of("JFK", "ATL", "LAS", "LAX", "ORD", "SFO", "MIA", "SEA", "BOS", "DFW", "DEN", "IAH", "MCO", "IAD", "PHL");
        if (!set.stream().allMatch((s) -> this.service.isAirportCodeValid(s))) {
            throw new RuntimeException("data setup 1 not correct");
        } else if (!set.stream().allMatch((s) -> Objects.nonNull(this.tripService.getTrip(s)))) {
            throw new RuntimeException("data setup 2 not correct");
        }
    }
}