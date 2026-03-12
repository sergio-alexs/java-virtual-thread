package com.vinsguru.sec05;

import com.vinsguru.util.CommonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Demuestra cómo solucionar la condición de carrera de {@link Lec01RaceCondition} usando `synchronized`.
 * <p>
 * Al declarar el método que modifica el estado compartido (`inMemoryTask`) como `synchronized`,
 * se garantiza la "exclusión mutua". Esto significa que solo un hilo a la vez puede
 * ejecutar este método. Si un hilo intenta entrar mientras otro ya está dentro, tendrá que esperar.
 * Esto evita que los hilos interfieran entre sí, asegurando un resultado predecible.
 * </p>
 */
public class Lec02Synchronization {

    private static final Logger log = LoggerFactory.getLogger(Lec02Synchronization.class);
    private static final List<Integer> list = new ArrayList<>();

    public static void main(String[] args) {

        // Inicia la demostración con hilos virtuales.
        demo(Thread.ofVirtual());

        // Espera un tiempo para que todos los hilos completen su ejecución.
        CommonUtils.sleep(Duration.ofSeconds(2));

        // Imprime el tamaño de la lista. Gracias a `synchronized`, el tamaño ahora sí será el correcto:
        // 50 hilos * 200 inserciones = 10000.
        log.info("Tamaño de la lista: {}", list.size());
    }

    /**
     * Inicia 50 hilos, cada uno de los cuales ejecutará la tarea sincronizada 200 veces.
     * @param builder El constructor de hilos a utilizar.
     */
    private static void demo(Thread.Builder builder){
        for (int i = 0; i < 50; i++) {
            builder.start(() -> {
                log.info("Tarea iniciada. {}", Thread.currentThread());
                for (int j = 0; j < 200; j++) {
                    inMemoryTask();
                }
                log.info("Tarea finalizada. {}", Thread.currentThread());
            });
        }
    }

    /**
     * Tarea que modifica la lista compartida de forma segura.
     * La palabra clave `synchronized` en la firma del método actúa como un "cerrojo" (lock).
     * Como el método es `static`, el cerrojo se aplica sobre el objeto de la clase
     * (`Lec02Synchronization.class`). Esto asegura que solo un hilo puede ejecutar este
     * código a la vez en toda la aplicación, previniendo la condición de carrera.
     */
    private static synchronized void inMemoryTask(){
        list.add(1);
    }

}
