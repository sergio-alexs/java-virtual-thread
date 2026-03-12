package com.vinsguru.externalservices.sec02.dto;

import java.util.List;

public record Flights(String airportCode, List<Flight> flights) {
}
