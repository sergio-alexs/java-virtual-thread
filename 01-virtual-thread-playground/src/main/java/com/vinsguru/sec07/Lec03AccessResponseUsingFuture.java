package com.vinsguru.sec07;

import com.vinsguru.sec07.externalservice.Client;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Demuestra cómo obtener respuestas de tareas asíncronas utilizando objetos {@link Future}.
 * <p>
 * Cuando se envía una tarea de tipo {@link java.util.concurrent.Callable} a un
 * {@link ExecutorService}, este devuelve un objeto {@link Future}. Este Future es un
 * marcador de posición para el resultado de la tarea, que se completará en algún momento.
 * </p>
 */
public class Lec03AccessResponseUsingFuture {

    private static final Logger log = LoggerFactory.getLogger(Lec03AccessResponseUsingFuture.class);

    public static void main(String[] args) {

        // Usamos un executor que crea un hilo virtual por tarea, ideal para E/S.
        try(var executor = Executors.newVirtualThreadPerTaskExecutor()){

            // Se envían las tareas para obtener tres productos. Estas llamadas no son bloqueantes.
            // Las tareas comienzan a ejecutarse en paralelo en hilos virtuales.
            var product1 = executor.submit(() -> Client.getProduct(1));
            var product2 = executor.submit(() -> Client.getProduct(2));
            var product3 = executor.submit(() -> Client.getProduct(3));

            // Para obtener el resultado, llamamos al método get() del Future.
            // ¡Esta es una llamada BLOQUEANTE!
            // El hilo principal se detendrá aquí hasta que el resultado de product1 esté disponible.
            log.info("product-1: {}", product1.get());
            // Una vez que get() de product1 retorna, el hilo principal continúa y se bloquea
            // aquí esperando el resultado de product2.
            log.info("product-2: {}", product2.get());
            log.info("product-3: {}", product3.get());

        } catch (ExecutionException | InterruptedException e) {
            // ExecutionException envuelve cualquier excepción lanzada por el Callable.
            // InterruptedException se lanza si el hilo actual es interrumpido mientras espera en get().
            throw new RuntimeException(e);
        }

    }


}
