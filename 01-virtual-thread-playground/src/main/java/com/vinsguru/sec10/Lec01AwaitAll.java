package com.vinsguru.sec10;

import com.vinsguru.sec10.service.FlightPriceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.Subtask;

/**
 * Demuestra el uso básico de {@link StructuredTaskScope} para esperar a que todas
 * las subtareas se completen.
 * <p>
 * {@link StructuredTaskScope} (Ámbito de Tarea Estructurada) es un nuevo modelo de concurrencia
 * que trata a un grupo de tareas concurrentes como una única unidad de trabajo.
 * Simplifica la gestión de errores, la cancelación y el ciclo de vida de las tareas.
 * </p>
 * Nota: Esta es una característica en vista previa (preview) en JDK 21.
 */
public class Lec01AwaitAll {

    private static final Logger log = LoggerFactory.getLogger(Lec01AwaitAll.class);

    public static void main(String[] args) {

        // Se crea el ámbito dentro de un try-with-resources. Esto garantiza que el ámbito
        // se cierre al salir del bloque, cancelando cualquier tarea que aún no haya terminado.
        try(var scope = new StructuredTaskScope<String>()){

            // 1. Fork: Se inician las subtareas. Cada llamada a fork() crea un nuevo hilo virtual.
            // Devuelve un "manejador" (Subtask) para la tarea.
            Subtask<String> subtask1 = scope.fork(FlightPriceService::getDeltaAirfare);
            Subtask<String> subtask2 = scope.fork(FlightPriceService::getFrontierAirfare);

            // 2. Join: Se espera a que TODAS las subtareas iniciadas en este ámbito terminen.
            // El hilo principal se bloquea aquí.
            scope.join();

            log.info("Todas las subtareas han terminado.");

            // 3. Resultados: Una vez que join() retorna, se pueden inspeccionar los resultados.
            // Se comprueba el estado de cada subtarea.
            log.info("subtask1 state: {}", subtask1.state());
            log.info("subtask2 state: {}", subtask2.state());

            // Se obtiene el resultado. Si la tarea falló, .get() lanzará una excepción al accederlo.
            log.info("subtask1 result: {}", subtask1.get());
            log.info("subtask2 result: {}", subtask2.get());


        }catch (Exception e){
            throw new RuntimeException(e);
        }

    }

}
