package com.vinsguru.sec07;

import com.vinsguru.sec07.externalservice.Client;
import com.vinsguru.util.CommonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Demuestra cómo usar un {@link ScheduledExecutorService} en combinación con hilos virtuales
 * para ejecutar tareas de E/S programadas de manera eficiente.
 */
public class Lec07ScheduledExecutorWithVirtualThreads {

    private static final Logger log = LoggerFactory.getLogger(Lec07ScheduledExecutorWithVirtualThreads.class);

    public static void main(String[] args) {
        scheduled();
    }

    /**
     * El patrón recomendado para tareas programadas que son intensivas en E/S.
     * <p>
     * Se utilizan dos executors:
     * 1. Un {@link ScheduledExecutorService} (basado en un hilo de plataforma) cuya única
     *    responsabilidad es la programación, es decir, "disparar" la tarea en los momentos adecuados.
     * 2. Un {@link Executors#newVirtualThreadPerTaskExecutor()} que se encarga de ejecutar
     *    realmente la tarea.
     * </p>
     * <p>
     * De esta forma, la tarea de E/S se ejecuta en un hilo virtual, por lo que no bloquea
     * el hilo del scheduler. Esto asegura que el scheduler pueda seguir programando otras
     * tareas con precisión, incluso si la tarea de E/S tarda mucho en completarse.
     * </p>
     */
    private static void scheduled(){
        // El scheduler usa un hilo de plataforma para la precisión de la programación.
        var scheduler = Executors.newSingleThreadScheduledExecutor();
        // El executor de tareas usa hilos virtuales para la eficiencia en E/S.
        var executor = Executors.newVirtualThreadPerTaskExecutor();
        try(scheduler; executor){
            // Se programa la tarea para que se ejecute cada 3 segundos.
            // La tarea en sí misma es simplemente enviar la verdadera tarea al executor de hilos virtuales.
            scheduler.scheduleAtFixedRate(() -> {
                executor.submit(() -> printProductInfo(1));
            }, 0, 3, TimeUnit.SECONDS);

            // Se deja la aplicación corriendo por 15 segundos para ver varias ejecuciones.
            CommonUtils.sleep(Duration.ofSeconds(15));
        }
    }

    private static void printProductInfo(int id){
        log.info("{} => {}", id, Client.getProduct(id));
    }

}
