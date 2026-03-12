package com.vinsguru.sec05;

import com.vinsguru.util.CommonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Demuestra una "condición de carrera" (race condition) al usar hilos virtuales.
 * <p>
 * Aunque los hilos virtuales son ideales para tareas de E/S, no resuelven los problemas
 * de concurrencia fundamentales como las condiciones de carrera. Cuando múltiples hilos
 * (virtuales o de plataforma) acceden y modifican un estado compartido mutable sin la
 * sincronización adecuada, el resultado es impredecible.
 * </p>
 */
public class Lec01RaceCondition {

    private static final Logger log = LoggerFactory.getLogger(Lec01RaceCondition.class);
    // 'list' es un estado compartido y mutable. ArrayList no es "thread-safe" (seguro para hilos),
    // lo que significa que si varios hilos lo modifican a la vez, puede corromperse.
    private static final List<Integer> list = new ArrayList<>();

    public static void main(String[] args) {

        // Inicia la demostración con hilos virtuales.
        demo(Thread.ofVirtual());

        // Espera un tiempo suficiente para que la mayoría de los hilos terminen.
        CommonUtils.sleep(Duration.ofSeconds(2));

        // Imprime el tamaño final de la lista.
        // Si no hubiera una condición de carrera, el tamaño debería ser exactamente 50 * 200 = 10000.
        // Sin embargo, al ejecutar esto, notarás que el tamaño es casi siempre menor a 10000.
        // Esto ocurre porque múltiples hilos intentan escribir en la lista al mismo tiempo,
        // y algunas de esas operaciones de escritura se "pierden" o sobreescriben.
        log.info("Tamaño de la lista: {}", list.size());
    }

    /**
     * Crea e inicia un grupo de hilos que ejecutan una tarea en memoria.
     * Cada hilo intentará añadir 200 elementos a la lista compartida.
     *
     * @param builder El constructor de hilos a utilizar.
     */
    private static void demo(Thread.Builder builder){
        // Crea 50 hilos.
        for (int i = 0; i < 50; i++) {
            builder.start(() -> {
                log.info("Tarea iniciada. {}", Thread.currentThread());
                // Cada hilo intenta agregar 200 elementos a la lista.
                for (int j = 0; j < 200; j++) {
                    inMemoryTask();
                }
                log.info("Tarea finalizada. {}", Thread.currentThread());
            });
        }
    }

    /**
     * Esta es la sección crítica. Modifica el estado compartido (la lista).
     * La operación `list.add(1)` no es "atómica", es decir, no ocurre en un solo paso indivisible.
     * Internamente, implica verificar la capacidad del array, posiblemente crear uno nuevo más grande
     * y copiar los elementos, y finalmente añadir el nuevo elemento. Varios hilos pueden
     * interferir entre sí durante estos sub-pasos, causando la condición de carrera.
     */
    private static void inMemoryTask(){
        list.add(1);
    }

}
