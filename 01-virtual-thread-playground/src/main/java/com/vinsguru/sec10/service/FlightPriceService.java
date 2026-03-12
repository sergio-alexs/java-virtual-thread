package com.vinsguru.sec10.service;

import com.vinsguru.util.CommonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Simula un servicio que obtiene precios de vuelos de diferentes aerolíneas.
 * Cada método simula una llamada de red bloqueante.
 */
public class FlightPriceService {

    private static final Logger log = LoggerFactory.getLogger(FlightPriceService.class);

    /**
     * Obtiene una tarifa de Delta, simulando una llamada de 1 segundo.
     * @return el precio del vuelo como un String.
     */
    public static String getDeltaAirfare(){
        log.info("calling delta");
        CommonUtils.sleep("delta", Duration.ofSeconds(1));
        return "Delta-$" + ThreadLocalRandom.current().nextInt(100, 1000);
    }

    /**
     * Obtiene una tarifa de Frontier, simulando una llamada de 2 segundos.
     * @return el precio del vuelo como un String.
     */
    public static String getFrontierAirfare(){
        log.info("calling frontier");
        CommonUtils.sleep("frontier", Duration.ofSeconds(2));
        return "Frontier-$" + ThreadLocalRandom.current().nextInt(100, 1000);
    }

    /**
     * Simula una llamada a United que siempre falla.
     * @return nunca retorna, siempre lanza una excepción.
     */
    public static String getUnitedAirfare(){
        log.info("calling united");
        throw new RuntimeException("503: Service Unavailable");
    }

}
