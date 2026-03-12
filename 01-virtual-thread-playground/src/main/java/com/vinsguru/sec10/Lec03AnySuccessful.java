package com.vinsguru.sec10;

import com.vinsguru.sec10.service.FlightPriceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.StructuredTaskScope;

/**
 * Demuestra la política "Shutdown on Success" (Cerrar en caso de éxito) de {@link StructuredTaskScope}.
 * <p>
 * Esta política se utiliza cuando se tienen múltiples fuentes para obtener un mismo
 * dato y solo se necesita el resultado de la primera que responda con éxito (una "carrera").
 * Es ideal para sistemas con servicios redundantes.
 * </p>
 */
public class Lec03AnySuccessful {

    private static final Logger log = LoggerFactory.getLogger(Lec03AnySuccessful.class);

    public static void main(String[] args) {

        // Se usa `ShutdownOnSuccess` para implementar la política de "carrera hacia el éxito".
        try(var scope = new StructuredTaskScope.ShutdownOnSuccess<String>()){

            // Se inician las subtareas. Compiten para ver cuál termina primero.
            // United fallará, Delta tardará 1s, Frontier 2s.
            scope.fork(FlightPriceService::getDeltaAirfare);
            scope.fork(FlightPriceService::getFrontierAirfare);
            scope.fork(FlightPriceService::getUnitedAirfare);

            // join() espera hasta que la PRIMERA tarea se complete con ÉXITO.
            // En este caso, `getDeltaAirfare` será la primera.
            // Inmediatamente después, el `scope` cancelará las otras tareas en ejecución (Frontier y United).
            scope.join();

            log.info("El join ha terminado.");

            // result() devuelve el resultado de la primera subtarea que tuvo éxito.
            // Si todas las tareas fallan, este método lanzará una ExecutionException.
            log.info("El resultado más rápido es: {}", scope.result());

        }catch (ExecutionException | InterruptedException e){
            log.error("Error: todas las tareas fallaron", e);
        }

    }

}
