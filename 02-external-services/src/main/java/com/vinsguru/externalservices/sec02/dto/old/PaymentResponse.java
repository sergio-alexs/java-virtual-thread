package com.vinsguru.externalservices.sec02.dto.old;

import java.util.UUID;

public record PaymentResponse(UUID paymentId, User user) {
}
