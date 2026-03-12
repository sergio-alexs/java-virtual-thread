package com.vinsguru.externalservices.sec02.dto.old;

import java.time.LocalDate;
import java.util.UUID;
/**
 * Representa la información de un envío.
 * Es un 'record' de Java para el transporte de datos de forma inmutable.
 * @param orderId ID del pedido original.
 * @param shipmentId ID único del envío.
 * @param address Dirección de entrega.
 * @param deliveryDate Fecha estimada de entrega.
 */
public record Shipment(UUID orderId, UUID shipmentId, String address, LocalDate deliveryDate) {
}
