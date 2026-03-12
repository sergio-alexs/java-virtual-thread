package com.vinsguru.sec07;

import com.vinsguru.sec07.externalservice.Client;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

/**
 * Demuestra la necesidad de limitar la concurrencia al interactuar con servicios externos.
 * <p>
 * Un problema potencial de {@link Executors#newVirtualThreadPerTaskExecutor()} es que crea
 * un hilo virtual para CADA tarea enviada. Si enviamos 1000 tareas que llaman a un servicio
 * externo, se realizarán 1000 llamadas concurrentes, lo que puede sobrecargar y tumbar
 * el servicio (problema conocido como "estampida" o "thundering herd").
 * </p>
 * <p>
 * Este ejemplo simula un contrato con un servicio de terceros que solo permite 3 llamadas
 * concurrentes.
 * </p>
 */
public class Lec05ConcurrencyLimit {

    private static final Logger log = LoggerFactory.getLogger(Lec05ConcurrencyLimit.class);

    public static void main(String[] args) {
        // Una forma de limitar la concurrencia es usar un ExecutorService con un número fijo
        // de hilos de PLATAFORMA. En este caso, `newFixedThreadPool(3)` asegura que no haya
        // más de 3 tareas ejecutándose al mismo tiempo.
        // Sin embargo, esto nos hace perder el beneficio de los hilos virtuales para tareas de E/S,
        // ya que estamos usando hilos de plataforma que son un recurso más pesado.
        execute(Executors.newFixedThreadPool(3), 20);
    }

    private static void execute(ExecutorService executorService, int taskCount){
        try(executorService){
            // Se envían 20 tareas, pero el pool de 3 hilos asegura que solo 3 se ejecuten a la vez.
            IntStream.rangeClosed(1, taskCount)
                     .forEach(i -> executorService.submit(() -> printProductInfo(i)));
            log.info("Tareas enviadas");
        }
    }

    /**
     * Simula la llamada a un servicio de terceros que tiene un límite de concurrencia.
     * Contrato: solo se permiten 3 llamadas concurrentes.
     * @param id el ID del producto a obtener.
     */
    private static void printProductInfo(int id){
        log.info("{} => {}", id, Client.getProduct(id));
    }
}
