package com.vinsguru.sec07;

import com.vinsguru.sec07.externalservice.Client;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.stream.Gatherers;
import java.util.stream.IntStream;

/**
 * Demuestra el uso de {@code Gatherers.mapConcurrent}, una nueva característica de la API de Streams
 * (introducida como preview en JDK 22 y finalizada en JDK 23) para procesar elementos de un stream en paralelo.
 * <p>
 * {@link Gatherers#mapConcurrent(int, java.util.function.Function)} proporciona una forma
 * declarativa y concisa de aplicar una función a cada elemento de un stream de forma concurrente,
 * utilizando hilos virtuales internamente y respetando un límite de concurrencia.
 * </p>
 * <p>
 * Esto simplifica enormemente el patrón "fan-out/gather" que se implementó manualmente en
 * ejemplos anteriores con ExecutorService y Futures.
 * </p>
 */
public class Lec08MapConcurrent {

    private static final Logger log = LoggerFactory.getLogger(Lec08MapConcurrent.class);

    public static void main(String[] args) {

       // Se crea una lista de IDs de 1 a 50.
       List<String> list = IntStream.rangeClosed(1, 50)
                .boxed()
                // gather() es un operador intermedio que usa un Gatherer para transformar el stream.
                // mapConcurrent() aplica la función getProductName a cada elemento.
                // El primer argumento (50) es el límite de concurrencia: hasta 50 tareas pueden ejecutarse en paralelo.
                .gather(Gatherers.mapConcurrent(50, Lec08MapConcurrent::getProductName))
                .toList();

        log.info("size: {}", list.size());
    }

    /**
     * La función de mapeo que llama al servicio externo.
     * @param id el ID del producto.
     * @return el nombre del producto.
     */
    private static String getProductName(int id){
        var product = Client.getProduct(id);
        log.info("{} => {}", id, product);
        return product;
    }

}
