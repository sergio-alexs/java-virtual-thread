package com.vinsguru.externalservices.sec01.service;

import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

/**
 * Servicio para proporcionar calificaciones (ratings).
 * Las calificaciones se generan aleatoriamente y se almacenan en memoria al iniciar el servicio.
 */
@Service
public class RatingService {
    // Un mapa para almacenar las calificaciones, donde la clave es el ID del producto y el valor es la calificación.
    private Map<Integer, Integer> map;

    /**
     * Método de inicialización que se ejecuta después de que se construye el bean.
     * Rellena el mapa con calificaciones aleatorias (de 1 a 5) para los IDs del 1 al 50.
     */
    @PostConstruct
    private void init() {
        this.map = (Map)IntStream.rangeClosed(1, 50).boxed().collect(Collectors.toMap(Function.identity(), (k) -> ThreadLocalRandom.current().nextInt(1, 6)));
    }

    /**
     * Obtiene la calificación para un ID de producto específico.
     * @param id El ID del producto.
     * @return La calificación como un Integer, o null si el ID no es válido (no está entre 1 y 50).
     */
    public Integer getRating(Integer id) {
        return id > 0 && id <= 50 ? (Integer)this.map.get(id) : null;
    }
}
