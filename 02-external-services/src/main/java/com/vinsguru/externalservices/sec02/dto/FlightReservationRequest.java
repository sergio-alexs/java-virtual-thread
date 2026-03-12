package com.vinsguru.externalservices.sec02.dto;

import java.time.LocalDate;

public record FlightReservationRequest(String departure, String arrival, String flightNumber, LocalDate tripDate) {
}
