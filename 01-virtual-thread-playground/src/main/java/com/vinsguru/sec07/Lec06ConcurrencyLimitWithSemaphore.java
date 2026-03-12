package com.vinsguru.sec07;

import com.vinsguru.sec07.concurrencylimit.ConcurrencyLimiter;
import com.vinsguru.sec07.externalservice.Client;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.Executors;
import java.util.stream.IntStream;

/**
 * Demuestra la forma idiomática de limitar la concurrencia con hilos virtuales
 * utilizando un Semáforo.
 * <p>
 * Esta es la solución al problema planteado en {@link Lec05ConcurrencyLimit}. En lugar
 * de recurrir a un pool de hilos de plataforma fijos, se utiliza un
 * {@link Executors#newVirtualThreadPerTaskExecutor()} y se envuelve en nuestro
 * {@link ConcurrencyLimiter} personalizado.
 * </p>
 * <p>
 * Este enfoque combina lo mejor de ambos mundos:
 * 1. Se pueden crear miles de tareas y hilos virtuales ligeros.
 * 2. El {@link ConcurrencyLimiter} (que usa un Semáforo internamente) actúa como
 *    un guardián, asegurando que solo un número limitado de hilos virtuales acceda
 *    al recurso crítico (el servicio externo) simultáneamente.
 * Los hilos virtuales que esperan un permiso del semáforo no bloquean los hilos
 * portadores del sistema operativo, por lo que este enfoque es muy eficiente en recursos.
 * </p>
 */
public class Lec06ConcurrencyLimitWithSemaphore {

    private static final Logger log = LoggerFactory.getLogger(Lec06ConcurrencyLimitWithSemaphore.class);

    public static void main(String[] args) throws Exception {
        // Se crea una factoría de hilos virtuales para poder darles un nombre.
        var factory = Thread.ofVirtual().name("vins", 1).factory();
        // Se crea un ConcurrencyLimiter que usa un executor de hilos virtuales y un límite de 3.
        var limiter = new ConcurrencyLimiter(Executors.newThreadPerTaskExecutor(factory), 3);
        execute(limiter, 200);
    }

    private static void execute(ConcurrencyLimiter concurrencyLimiter, int taskCount) throws Exception {
        // El ConcurrencyLimiter es AutoCloseable, por lo que se puede usar en un try-with-resources.
        try(concurrencyLimiter){
            IntStream.rangeClosed(1, taskCount)
                    .forEach(i -> concurrencyLimiter.submit(() -> printProductInfo(i)));
            log.info("Todas las 200 tareas han sido enviadas.");
            // El bloque try-with-resources esperará a que el executor se cierre.
        }
    }

    /**
     * Tarea que llama al servicio externo.
     * Contrato: solo se permiten 3 llamadas concurrentes.
     * @param id el ID del producto.
     * @return la descripción del producto.
     */
    private static String printProductInfo(int id){
        var product = Client.getProduct(id);
        log.info("{} => {}", id, product);
        return product;
    }
}
