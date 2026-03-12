package com.vinsguru.sec07.externalservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;

/**
 * Un cliente simulado para interactuar con servicios externos.
 * <p>
 * Esta clase realiza llamadas de red reales (bloqueantes) a un servicio que se
 * espera que esté corriendo en `localhost:7070`. Este servicio está provisto
 * en el archivo `02-external-services/external-services.jar`.
 * </p>
 */
public class Client {

    private static final Logger log = LoggerFactory.getLogger(Client.class);
    private static final String PRODUCT_REQUEST_FORMAT = "http://localhost:7070/sec01/product/%d";
    private static final String RATING_REQUEST_FORMAT = "http://localhost:7070/sec01/rating/%d";

    /**
     * Llama al servicio externo para obtener la descripción de un producto.
     * @param id el ID del producto.
     * @return la descripción del producto como un String.
     */
    public static String getProduct(int id){
        return callExternalService(PRODUCT_REQUEST_FORMAT.formatted(id));
    }

    /**
     * Llama al servicio externo para obtener la calificación de un producto.
     * @param id el ID del producto.
     * @return la calificación como un Integer.
     */
    public static Integer getRating(int id){
        return Integer.parseInt(
                callExternalService(RATING_REQUEST_FORMAT.formatted(id))
        );
    }

    /**
     * Realiza la llamada de red HTTP GET a la URL dada y devuelve el cuerpo de la respuesta.
     * <p>
     * Esta es una operación de E/S bloqueante. Cuando se ejecuta en un hilo virtual,
     * el hilo será "desmontado", liberando su hilo portador hasta que la respuesta de la red
     * sea recibida.
     * </p>
     * @param url la URL del servicio a llamar.
     * @return el cuerpo de la respuesta como un String.
     * @throws RuntimeException si la llamada de red falla.
     */
    private static String callExternalService(String url){
        log.info("calling {}", url);
        // Se usa try-with-resources para asegurar que el stream se cierre correctamente.
        try(var stream = URI.create(url).toURL().openStream()){ // stream should be closed
            // Lee todos los bytes de la respuesta y los convierte a un String.
            // Esto es adecuado para respuestas pequeñas.
            return new String(stream.readAllBytes()); // responsive size is small
        }catch (Exception e){
            throw new RuntimeException(e);
        }
    }

}
