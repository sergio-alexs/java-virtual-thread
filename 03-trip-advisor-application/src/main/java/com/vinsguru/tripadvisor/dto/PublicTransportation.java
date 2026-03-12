package com.vinsguru.tripadvisor.dto;

/**
 * Representa una opción de transporte público.
 * <p>
 * Este Record describe un medio de transporte público disponible en un destino
 * (autobús, metro, tren, tranvía, etc.) y su precio, facilitando que los viajeros
 * planifiquen sus desplazamientos locales de forma económica.
 * </p>
 *
 * @param type El tipo de transporte público (ej. "Bus", "Metro", "Tren", "Tranvía", "Ferrý").
 * @param price El precio de un billete o tarjeta de transporte en la moneda de la aplicación.
 */
public record PublicTransportation(String type,
                                   double price) {
}
