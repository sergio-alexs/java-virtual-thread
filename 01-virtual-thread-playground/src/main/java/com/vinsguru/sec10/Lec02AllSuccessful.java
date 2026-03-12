package com.vinsguru.sec10;

import com.vinsguru.sec10.service.FlightPriceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.Subtask;

/**
 * Demuestra la política "Shutdown on Failure" (Cerrar en caso de fallo) de {@link StructuredTaskScope}.
 * <p>
 * Esta política se utiliza cuando el resultado de la operación global solo es válido
 * si TODAS las subtareas tienen éxito. Si una subtarea falla, las demás se cancelan
 * y la operación global falla inmediatamente.
 * </p>
 */
public class Lec02AllSuccessful {

    private static final Logger log = LoggerFactory.getLogger(Lec02AllSuccessful.class);

    public static void main(String[] args) {

        // Se usa `ShutdownOnFailure` para implementar la política de "fallo rápido".
        try(var scope = new StructuredTaskScope.ShutdownOnFailure()){

            // Se inician las subtareas. Una de ellas (United) está diseñada para fallar.
            Subtask<String> subtask1 = scope.fork(FlightPriceService::getDeltaAirfare);
            Subtask<String> subtask2 = scope.fork(FlightPriceService::getUnitedAirfare);

            // join() espera hasta que todas las tareas se completen con éxito, O HASTA
            // QUE LA PRIMERA FALLE. En este caso, cuando `getUnitedAirfare` falle,
            // el `scope` cancelará `getDeltaAirfare` y `join()` retornará.
            scope.join();

            // throwIfFailed() es el método clave para esta política. Si el ámbito se cerró
            // debido a un fallo, este método lanzará la excepción de la subtarea que falló.
            // Si no hubo fallos, no hace nada.
            scope.throwIfFailed();

            // Este código solo se ejecuta si TODAS las tareas tienen éxito.
            log.info("subtask1 state: {}", subtask1.state());
            log.info("subtask2 state: {}", subtask2.state());

            log.info("subtask1 result: {}", subtask1.get());
            log.info("subtask2 result: {}", subtask2.get());


        }catch (Exception e){
            // La excepción lanzada por `throwIfFailed()` se captura aquí.
            log.error("Error capturado: {}", e.getMessage());
        }

    }

}
