package com.vinsguru.externalservices.sec02.dto;

import java.util.List;

public record Transportation(List<CarRental> carRentals, List<PublicTransportation> publicTransportations) {
}