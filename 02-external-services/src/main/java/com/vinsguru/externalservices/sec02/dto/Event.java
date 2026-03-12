package com.vinsguru.externalservices.sec02.dto;

import java.time.LocalDate;
import java.util.concurrent.ThreadLocalRandom;
/**
 * Representa un evento con un nombre, descripción y fecha.
 * Es un 'record' de Java.
 * @param name Nombre del evento.
 * @param description Descripción del evento.
 * @param date Fecha del evento.
 */
public record Event(String name, String description, LocalDate date) {
    /**
     * Constructor personalizado para el record Event.
     * Asigna una fecha aleatoria al evento, entre hoy y mañana, para simular datos dinámicos.
     */
    public Event(String name, String description, LocalDate date) {
        date = LocalDate.now().plusDays((long)ThreadLocalRandom.current().nextInt(0, 2));
        this.name = name;
        this.description = description;
        this.date = date;
    }
}
