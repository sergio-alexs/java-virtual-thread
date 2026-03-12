package com.vinsguru.sec06;

import com.vinsguru.util.CommonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

/**
 * Demuestra varios métodos útiles de la clase {@link Thread}.
 */
public class Lec02ThreadMethodsDemo {


    private static final Logger log = LoggerFactory.getLogger(Lec02ThreadMethodsDemo.class);

    public static void main(String[] args) throws InterruptedException {
        // Ejecuta la demostración del método join().
        join();
        // Espera un segundo para que los logs no se mezclen si se ejecutan otras demos.
        CommonUtils.sleep(Duration.ofSeconds(1));
    }

    /**
     * Demuestra el uso de {@link Thread#isVirtual()} para diferenciar entre
     * hilos de plataforma y virtuales.
     */
    private static void isVirtual() {
        var t1 = Thread.ofVirtual().start(() -> CommonUtils.sleep(Duration.ofSeconds(2)));
        var t2 = Thread.ofPlatform().start(() -> CommonUtils.sleep(Duration.ofSeconds(2)));
        log.info("Is t1 virtual: {}", t1.isVirtual());
        log.info("Is t2 virtual: {}", t2.isVirtual());
        log.info("Is current thread virtual: {}", Thread.currentThread().isVirtual());
    }


    /**
     * Demuestra el uso de {@link Thread#join()} para esperar a que uno o más
     * hilos terminen su ejecución.
     * <p>El hilo que llama a `t.join()` se bloqueará hasta que el hilo `t` haya terminado
     * (muerto).
     * Esto es útil para descargar trabajo a otros hilos y luego recolectar los resultados
     * o simplemente asegurarse de que han terminado antes de continuar.
     * </p>
     * @throws InterruptedException si el hilo actual es interrumpido mientras espera.
     */
    private static void join() throws InterruptedException {
        var t1 = Thread.ofVirtual().start(() -> {
            CommonUtils.sleep(Duration.ofSeconds(2));
            log.info("called product service");
        });
        var t2 = Thread.ofVirtual().start(() -> {
            CommonUtils.sleep(Duration.ofSeconds(2));
            log.info("called pricing service");
        });
        // El hilo 'main' se bloquea aquí hasta que t1 termine.
        t1.join();
        // Luego, el hilo 'main' se bloquea aquí hasta que t2 termine.
        t2.join();
    }

    /**
     * Demuestra cómo interrumpir un hilo y verificar su estado de interrupción.
     * <p>
     * {@link Thread#interrupt()} establece la bandera de interrupción del hilo.
     * Si el hilo está bloqueado en una operación como `sleep()`, `wait()` o `join()`,
     * lanzará una {@link InterruptedException}. Si no está bloqueado, la bandera simplemente se establece
     * y el hilo puede comprobarla periódicamente usando {@link Thread#isInterrupted()}.
     * </p>
     */
    private static void interrupt() {
        var t1 = Thread.ofVirtual().start(() -> {
            CommonUtils.sleep(Duration.ofSeconds(2));
            log.info("called product service");
        });
        log.info("is t1 interrupted: {}", t1.isInterrupted());
        t1.interrupt();
        log.info("is t1 interrupted: {}", t1.isInterrupted());
    }

}
