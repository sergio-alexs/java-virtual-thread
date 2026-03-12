package com.vinsguru.externalservices.sec02.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vinsguru.externalservices.sec02.dto.Trip;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
/**
 * Servicio para gestionar la información de los viajes.
 * Carga los datos de los viajes desde un archivo JSON al iniciar la aplicación.
 */
@Service
public class TripService {
    private static final Logger log = LoggerFactory.getLogger(TripService.class);
    // Inyecta el recurso (archivo) 'trip.json' ubicado en el classpath.
    @Value("classpath:trip.json")
    private Resource resource;
    // Inyecta el ObjectMapper de Jackson, que se usa para convertir JSON a objetos Java y viceversa.
    @Autowired
    private ObjectMapper mapper;
    // Mapa para almacenar los viajes, usando el código del aeropuerto como clave para un acceso rápido.
    private Map<String, Trip> map;

    /**
     * Método de inicialización que se ejecuta después de que se construye el bean.
     * Lee el archivo 'trip.json', lo convierte en una lista de objetos Trip y
     * luego lo transforma en un mapa para un acceso eficiente.
     * @throws IOException si hay un error al leer el archivo.
     */
    @PostConstruct
    private void init() throws IOException {
        List<Trip> trips = (List)this.mapper.readValue(this.resource.getInputStream(), new TypeReference<List<Trip>>() {
        });
        this.map = (Map)trips.stream().collect(Collectors.toMap(Trip::airportCode, Function.identity()));
    }

    /**
     * Obtiene la información de un viaje para un código de aeropuerto específico.
     * @param airportCode El código del aeropuerto (ej. "JFK").
     * @return El objeto Trip correspondiente al código del aeropuerto, o null si no se encuentra.
     */
    public Trip getTrip(String airportCode) {
        return (Trip)this.map.get(airportCode);
    }
}
