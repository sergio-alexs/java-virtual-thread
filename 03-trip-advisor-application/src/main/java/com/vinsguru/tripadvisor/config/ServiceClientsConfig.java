package com.vinsguru.tripadvisor.config;

import com.vinsguru.tripadvisor.client.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.util.concurrent.Executors;

/**
 * Configuración de Spring para crear los beans de los clientes de servicios externos.
 * <p>
 * Esta clase es responsable de instanciar cada cliente (ej. {@link AccommodationServiceClient})
 * y de configurar el {@link RestClient} que utilizan para comunicarse.
 * </p>
 */
@Configuration
public class ServiceClientsConfig {

    private static final Logger log = LoggerFactory.getLogger(ServiceClientsConfig.class);

    // Inyecta el valor de la propiedad `spring.threads.virtual.enabled` de `application.properties`.
    @Value("${spring.threads.virtual.enabled}")
    private boolean isVirtualThreadEnabled;

    @Bean
    public AccommodationServiceClient accommodationServiceClient(@Value("${service.url.accommodation}") String baseUrl){
        return new AccommodationServiceClient(buildRestClient(baseUrl));
    }

    @Bean
    public EventServiceClient eventServiceClient(@Value("${service.url.event}") String baseUrl){
        return new EventServiceClient(buildRestClient(baseUrl));
    }

    @Bean
    public WeatherServiceClient weatherServiceClient(@Value("${service.url.weather}") String baseUrl){
        return new WeatherServiceClient(buildRestClient(baseUrl));
    }

    @Bean
    public TransportationServiceClient transportationServiceClient(@Value("${service.url.transportation}") String baseUrl){
        return new TransportationServiceClient(buildRestClient(baseUrl));
    }

    @Bean
    public LocalRecommendationServiceClient recommendationServiceClient(@Value("${local-recommendation.service.url}") String baseUrl){
        return new LocalRecommendationServiceClient(buildRestClient(baseUrl));
    }

    @Bean
    public FlightSearchServiceClient flightSearchServiceClient(@Value("${flight-search.service.url}") String baseUrl){
        return new FlightSearchServiceClient(buildRestClient(baseUrl));
    }

    @Bean
    public FlightReservationServiceClient reservationServiceClient(@Value("${flight-reservation.service.url}") String baseUrl){
        return new FlightReservationServiceClient(buildRestClient(baseUrl));
    }

    /**
     * Método de fábrica privado para construir una instancia de RestClient.
     * <p>
     * La parte más importante es la configuración condicional del cliente HTTP subyacente.
     * Si los hilos virtuales están habilitados, configura el RestClient para que use un
     * {@link java.net.http.HttpClient} que ejecuta sus tareas en hilos virtuales,
     * lo cual es óptimo para las operaciones de E/S de red.
     * </p>
     * @param baseUrl la URL base del servicio externo.
     * @return una instancia de RestClient configurada.
     */
    private RestClient buildRestClient(String baseUrl){
        log.info("base url: {}", baseUrl);
        var builder = RestClient.builder().baseUrl(baseUrl);
        if(isVirtualThreadEnabled){
            // Si los hilos virtuales están activos, se personaliza el cliente HTTP.
            builder = builder.requestFactory(new JdkClientHttpRequestFactory(
                    HttpClient.newBuilder().executor(Executors.newVirtualThreadPerTaskExecutor()).build()
            ));
        }
        return builder.build();
    }

}
