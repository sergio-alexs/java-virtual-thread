package com.vinsguru.externalservices.sec02.dto;

import java.time.LocalDate;
import java.util.Objects;

public record Flight(String flightNumber, String airline, int price, LocalDate date, int flightDurationInMinutes) {
    public Flight(String flightNumber, String airline, int price, LocalDate date, int flightDurationInMinutes) {
        date = (LocalDate)Objects.requireNonNullElse(date, LocalDate.now());
        this.flightNumber = flightNumber;
        this.airline = airline;
        this.price = price;
        this.date = date;
        this.flightDurationInMinutes = flightDurationInMinutes;
    }
}
