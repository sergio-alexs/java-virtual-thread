package com.vinsguru.sec01;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

/**
 * Clase de utilidad que define tareas simuladas para ser ejecutadas por hilos.
 * Estas tareas están diseñadas para simular cargas de trabajo específicas, como
 * operaciones intensivas en Entrada/Salida (E/S).
 */
public class Task {

    private static final Logger log = LoggerFactory.getLogger(Task.class);

    /**
     * Simula una tarea intensiva en E/S (Entrada/Salida) que bloquea el hilo actual.
     * <p>
     * Este método utiliza {@link Thread#sleep(Duration)} para pausar la ejecución del hilo
     * durante un tiempo determinado, simulando una operación de red o de disco que estaría
     * esperando una respuesta.
     * </p>
     * Durante este tiempo de espera, un hilo de plataforma tradicional (platform thread)
     * permanecería bloqueado y consumiría recursos del sistema operativo. En contraste,
     * un hilo virtual (virtual thread) se "desmontaría" de su hilo portador del SO,
     * liberando ese recurso para que otros hilos virtuales puedan usarlo.
     *
     * @param i Un identificador numérico para la tarea, usado para el logging.
     */
    public static void ioIntensive(int i){

        try {
            // Registra el inicio de la tarea, mostrando el identificador y la información del hilo actual.
            log.info("starting I/O task {}. Thread Info: {}", i, Thread.currentThread());
            // Pausa el hilo durante 10 segundos para simular una operación de E/S de larga duración.
            Thread.sleep(Duration.ofSeconds(10));
            // Registra el final de la tarea.
            log.info("ending I/O task {}. Thread Info: {}", i, Thread.currentThread());
        } catch (InterruptedException e) {
            // Si el hilo es interrumpido mientras duerme, se lanza una excepción en tiempo de ejecución.
            throw new RuntimeException(e);
        }

    }

}
