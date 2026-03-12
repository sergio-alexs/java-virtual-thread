package com.vinsguru.sec02;

import com.vinsguru.util.CommonUtils;

import java.time.Duration;
import java.util.stream.IntStream;

/**
 * Demuestra las diferencias en las trazas de pila (stack traces) entre hilos de plataforma y virtuales.
 * <p>
 * Los hilos virtuales, al ser gestionados por la JVM y no directamente por el sistema operativo,
 * tienen trazas de pila mucho más concisas. Omiten los detalles internos del planificador (scheduler)
 * de la JVM, mostrando únicamente las llamadas a métodos del código de la aplicación.
 * </p><p>
 * Esto hace que la depuración de aplicaciones con muchos hilos sea significativamente más sencilla.
 * </p>
 */
public class StackTraceDemo {

    /**
     * Método principal que inicia la demostración.
     */
    public static void main(String[] args) {

        // Se inicia la demostración con un constructor de hilos virtuales.
        // Para comparar, puedes cambiar 'Thread.ofVirtual()' por 'Thread.ofPlatform()'.
        // Al hacerlo, verás que las trazas de pila de los hilos de plataforma son mucho más largas y "ruidosas".
        demo(Thread.ofVirtual().name("virtual-", 1));

        // Espera un poco para dar tiempo a que los hilos se ejecuten.
        CommonUtils.sleep(Duration.ofSeconds(2));

    }

    /**
     * Crea e inicia una serie de hilos utilizando el builder proporcionado.
     * Cada hilo ejecutará una tarea que, a su vez, llamará a otros métodos.
     * @param builder El constructor de hilos (puede ser para hilos virtuales o de plataforma).
     */
    private static void demo(Thread.Builder builder){
        IntStream.range(1, 21).forEach(i -> builder.start(() -> Task.execute(i)));
    }

}
