package com.vinsguru.sec07;

import com.vinsguru.util.CommonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Describe y demuestra varios tipos de {@link ExecutorService} que se pueden
 * crear con la clase de utilidad {@link Executors}.
 */
public class Lec02ExecutorServiceTypes {

    private static final Logger log = LoggerFactory.getLogger(Lec02ExecutorServiceTypes.class);

    public static void main(String[] args) {
        // Llama al método de demostración que desees.
        // virtual();
         single();
        // fixed();
    }

    /**
     * Usa un {@link Executors#newSingleThreadExecutor()}.
     * Este executor utiliza un único hilo de plataforma para ejecutar todas las tareas
     * de forma secuencial, una tras otra.
     */
    private static void single(){
        execute(Executors.newSingleThreadExecutor(), 3);
    }

    /**
     * Usa un {@link Executors#newFixedThreadPool(int)}.
     * Este executor tiene un número fijo de hilos de plataforma. Si se envían más tareas
     * que hilos, las tareas sobrantes se encolan hasta que un hilo quede libre.
     * Ideal para cargas de trabajo limitadas por CPU o para limitar el número de conexiones salientes.
     */
    private static void fixed(){
        // Usa un pool con 5 hilos para 20 tareas.
        execute(Executors.newFixedThreadPool(5), 20);
    }

    /**
     * Usa un {@link Executors#newCachedThreadPool()}.
     * Este executor crea nuevos hilos de plataforma según sea necesario y reutiliza los
     * hilos inactivos. Si un hilo está inactivo durante 60 segundos, se elimina.
     * Puede crear un número muy grande de hilos, lo que puede ser un problema.
     */
    private static void cached(){
        execute(Executors.newCachedThreadPool(), 200);
    }

    /**
     * Usa un {@link Executors#newVirtualThreadPerTaskExecutor()}.
     * Este es el nuevo executor introducido con los hilos virtuales. Para cada tarea enviada,
     * crea un nuevo hilo virtual. Es extremadamente eficiente para un gran número de tareas
     * que realizan operaciones de E/S (bloqueantes).
     */
    private static void virtual(){
        execute(Executors.newVirtualThreadPerTaskExecutor(), 10_000);
    }

    /**
     * Usa un {@link Executors#newSingleThreadScheduledExecutor()}.
     * Este executor puede programar tareas para que se ejecuten después de un retardo
     * o periódicamente.
     */
    private static void scheduled(){
        // Nota: ScheduledExecutorService no es AutoCloseable, por lo que se debe
        // manejar su cierre manually si no se usa try-with-resources.
        try(ScheduledExecutorService executorService = Executors.newSingleThreadScheduledExecutor()){
            // Programa una tarea para que se ejecute cada segundo, después de un retardo inicial de 0 segundos.
            executorService.scheduleAtFixedRate(() -> {
                log.info("ejecutando tarea programada");
            }, 0, 1, TimeUnit.SECONDS);

            CommonUtils.sleep(Duration.ofSeconds(5)); // Permite que la tarea se ejecute varias veces.
        }
    }

    /**
     * Método auxiliar para ejecutar un número de tareas en un ExecutorService dado.
     * @param executorService El executor a usar.
     * @param taskCount El número de tareas a enviar.
     */
    private static void execute(ExecutorService executorService, int taskCount){
        try(executorService){
            for (int i = 0; i < taskCount; i++) {
                int j = i;
                executorService.submit(() -> ioTask(j));
            }
            log.info("submitted");
        }
    }

    /**
     * Tarea simple que simula una operación de E/S.
     * @param i El identificador de la tarea.
     */
    private static void ioTask(int i){
        log.info("Task started: {}. Thread Info {}", i, Thread.currentThread());
        CommonUtils.sleep(Duration.ofSeconds(5));
        log.info("Task ended: {}. Thread Info {}", i, Thread.currentThread());
    }

}
