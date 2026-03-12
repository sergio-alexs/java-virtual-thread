package com.vinsguru.sec07.concurrencylimit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Queue;
import java.util.concurrent.*;

/**
 * Un decorador para un {@link ExecutorService} que limita el número de tareas
 * que pueden ejecutarse concurrentemente.
 * <p>
 * Esta clase utiliza un {@link Semaphore} para controlar el nivel de concurrencia.
 * Actúa como una puerta de entrada: aunque se pueden enviar muchas tareas, solo un
 * número limitado (definido por los permisos del semáforo) puede pasar y ejecutarse
 * al mismo tiempo.
 * </p>
 * <p>
 * El patrón es:
 * 1. Una tarea se envía a través de `submit()`.
 * 2. La tarea se encola internamente.
 * 3. Se envía una meta-tarea al executor subyacente.
 * 4. La meta-tarea intenta adquirir un permiso del semáforo (bloqueándose si no hay disponibles).
 * 5. Una vez adquirido, toma la tarea original de la cola y la ejecuta.
 * 6. Finalmente, libera el permiso del semáforo para que otra tarea pueda proceder.
 * </p>
 */
public class ConcurrencyLimiter implements AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(ConcurrencyLimiter.class);

    private final ExecutorService executor;
    private final Semaphore semaphore;
    private final Queue<Callable<?>> queue;

    /**
     * Construye un limitador de concurrencia.
     * @param executor el executor subyacente que ejecutará las tareas.
     * @param limit el número máximo de tareas que pueden ejecutarse simultáneamente.
     */
    public ConcurrencyLimiter(ExecutorService executor, int limit) {
        this.executor = executor;
        this.semaphore = new Semaphore(limit);
        this.queue = new ConcurrentLinkedQueue<>();
    }

    /**
     * Envía una tarea para su ejecución, respetando el límite de concurrencia.
     * @param callable la tarea a ejecutar.
     * @return un Future que representa el resultado de la tarea.
     * @param <T> el tipo de resultado de la tarea.
     */
    public <T> Future<T> submit(Callable<T> callable){
        this.queue.add(callable);
        // Envía una tarea "trabajadora" al executor. Esta trabajadora es la que
        // manejará el semáforo y la ejecución de la tarea real.
        return executor.submit(() -> executeTask() );
    }

    private <T> T executeTask(){
        try{
            // Adquiere un permiso. Esta es la parte bloqueante que limita la concurrencia.
            // Si no hay permisos, el hilo virtual se "desmonta", liberando el hilo portador.
            semaphore.acquire();
            // Una vez que se obtiene el permiso, se toma una tarea de la cola y se ejecuta.
            return (T) this.queue.poll().call();
        }catch (Exception e){
            log.error("error al ejecutar la tarea", e);
            // En un caso real, se debería manejar mejor la excepción.
        }finally {
            // Libera el permiso para que otra tarea pueda ejecutarse.
            // Esto es crucial y debe estar en un bloque finally.
            semaphore.release();
        }
        return null;
    }

    /**
     * Cierra el ExecutorService subyacente.
     */
    @Override
    public void close() throws Exception {
        this.executor.close();
    }
}
