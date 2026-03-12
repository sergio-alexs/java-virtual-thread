package com.vinsguru.tripadvisor.service;

import com.vinsguru.tripadvisor.client.*;
import com.vinsguru.tripadvisor.dto.TripPlan;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

/**
 * Servicio de negocio para crear planes de viaje completos.
 * <p>
 * Este servicio orquesta llamadas a múltiples microservicios de forma paralela
 * utilizando un patrón de fan-out/fan-in. Recopila información sobre:
 * <ul>
 *   <li>Alojamientos disponibles</li>
 *   <li>Pronóstico del clima</li>
 *   <li>Eventos locales</li>
 *   <li>Recomendaciones de restaurantes y atracciones</li>
 *   <li>Opciones de transporte (coches de alquiler y transporte público)</li>
 * </ul>
 * </p>
 * <p>
 * La paralelización es crucial para mejorar el rendimiento. En lugar de hacer
 * llamadas secuenciales (una tras otra), todas las peticiones se envían simultáneamente,
 * reduciendo significativamente el tiempo de respuesta total.
 * </p>
 * <p>
 * Utiliza {@link ExecutorService} (con hilos virtuales o de plataforma según la configuración)
 * para gestionar la ejecución paralela de las tareas.
 * </p>
 *
 * @see TripPlan Para la estructura de datos del plan de viaje completo
 * @see ExecutorService Para entender la ejecución paralela
 */
@Service
public class TripPlanService {

    private static final Logger log = LoggerFactory.getLogger(TripPlanService.class);
    private final EventServiceClient eventServiceClient;
    private final WeatherServiceClient weatherServiceClient;
    private final AccommodationServiceClient accommodationServiceClient;
    private final TransportationServiceClient transportationServiceClient;
    private final LocalRecommendationServiceClient localRecommendationServiceClient;
    private final ExecutorService executor;

    /**
     * Constructor que inyecta todos los clientes de servicios y el ExecutorService.
     * <p>
     * Todos los parámetros son proporcionados por Spring mediante inyección de dependencias.
     * El ExecutorService se configura en {@link com.vinsguru.tripadvisor.config.ExecutorServiceConfig}
     * para usar hilos virtuales o hilos de plataforma según la configuración de la aplicación.
     * </p>
     *
     * @param eventServiceClient Cliente para obtener eventos locales.
     * @param weatherServiceClient Cliente para obtener el pronóstico del clima.
     * @param accommodationServiceClient Cliente para obtener opciones de alojamiento.
     * @param transportationServiceClient Cliente para obtener opciones de transporte.
     * @param localRecommendationServiceClient Cliente para obtener recomendaciones locales.
     * @param executor El servicio de ejecución para paralelizar las tareas.
     */
    public TripPlanService(EventServiceClient eventServiceClient, WeatherServiceClient weatherServiceClient, AccommodationServiceClient accommodationServiceClient, TransportationServiceClient transportationServiceClient, LocalRecommendationServiceClient localRecommendationServiceClient, ExecutorService executor) {
        this.eventServiceClient = eventServiceClient;
        this.weatherServiceClient = weatherServiceClient;
        this.accommodationServiceClient = accommodationServiceClient;
        this.transportationServiceClient = transportationServiceClient;
        this.localRecommendationServiceClient = localRecommendationServiceClient;
        this.executor = executor;
    }

    /**
     * Obtiene un plan de viaje completo para un destino especificado.
     * <p>
     * Este método sigue el patrón de fan-out/fan-in:
     * <ul>
     *   <li><strong>Fan-out:</strong> Se envían 5 peticiones en paralelo a diferentes microservicios
     *       sin esperar respuestas. Cada llamada devuelve un {@link java.util.concurrent.Future}</li>
     *   <li><strong>Fan-in:</strong> Se recopilan los resultados de todos los Futures,
     *       esperando a que se completen. Si una falla, se usa un valor por defecto</li>
     * </ul>
     * </p>
     * <p>
     * Este enfoque es mucho más eficiente que hacer las llamadas secuencialmente.
     * Por ejemplo, si cada llamada tarda 100ms, una versión secuencial tardara 500ms,
     * pero en paralelo se completa en aproximadamente 100ms.
     * </p>
     *
     * @param airportCode El código IATA del aeropuerto de destino (ej. "JFK", "LAX", "MAD").
     * @return Un objeto {@link TripPlan} con toda la información del viaje agregada.
     *         Si alguna petición falla, se incluyen valores por defecto (listas vacías o nulos).
     *
     * @see #getOrElse(java.util.concurrent.Future, Object) Para el manejo de errores en los Futures
     */
    public TripPlan getTripPlan(String airportCode){
        // Fan-out: Se envían todas las tareas a los servicios externos en paralelo.
        // Cada llamada a `submit` no es bloqueante y devuelve un Future.
        var events = this.executor.submit(() -> this.eventServiceClient.getEvents(airportCode));
        var weather = this.executor.submit(() -> this.weatherServiceClient.getWeather(airportCode));
        var accommodations = this.executor.submit(() -> this.accommodationServiceClient.getAccommodations(airportCode));
        var transportation = this.executor.submit(() -> this.transportationServiceClient.getTransportation(airportCode));
        var recommendations = this.executor.submit(() -> this.localRecommendationServiceClient.getRecommendations(airportCode));

        // Gather: Se recolectan los resultados y se construye el DTO.
        // La recolección se hace a través del método getOrElse.
        return new TripPlan(
                airportCode,
                getOrElse(accommodations, Collections.emptyList()),
                getOrElse(weather, null),
                getOrElse(events, Collections.emptyList()),
                getOrElse(recommendations, null),
                getOrElse(transportation, null)
        );
    }

    /**
     * Método de ayuda para extraer el resultado de un Future de forma segura.
     * <p>
     * Este método implementa un patrón segúro para trabajar con Futures. Realiza una
     * llamada bloqueante a {@link java.util.concurrent.Future#get()}, esperando a que la
     * tarea asincrónica se complete y devuelva su resultado.
     * </p>
     * <p>
     * Si la ejecución de la tarea falla (excepción lanzada en el hilo de ejecución),
     * se registra un error en los logs y se devuelve un valor por defecto. Esto asegura
     * que la falla de un microservicio no afecte la respuesta completa.
     * </p>
     *
     * @param future El Future del cual se desea extraer el resultado.
     * @param defaultValue El valor a devolver si la obtención del resultado falla.
     * @return El resultado del Future si se completa exitosamente, o {@code defaultValue} si falla.
     * @param <T> El tipo genérico del resultado del Future.
     */
    private <T> T getOrElse(Future<T> future, T defaultValue){
        try {
            // future.get() es una llamada bloqueante. El hilo esperará aquí.
            return future.get();
        } catch (Exception e) {
            // Si la llamada al servicio externo falla, se registra el error y se devuelve un valor por defecto.
            log.error("error", e);
        }
        return defaultValue;
    }

}
