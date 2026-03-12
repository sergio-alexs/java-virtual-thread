package com.vinsguru.externalservices.sec02.dto;

import java.util.List;

public record Trip(String airportCode, String destinationName, List<Accommodation> accommodations, Weather weather, List<Event> events, LocalRecommendations localRecommendations, Transportation transportation) {
}
