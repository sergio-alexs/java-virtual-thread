package com.vinsguru.sec02;

import com.vinsguru.util.CommonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

/**
 * Define una tarea con una cadena de llamadas a métodos para demostrar
 * cómo se construyen las trazas de pila (stack traces).
 * Esta clase se utiliza en conjunto con {@link StackTraceDemo}.
 */
public class Task {

    private static final Logger log = LoggerFactory.getLogger(Task.class);

    /**
     * Punto de entrada para ejecutar la tarea.
     * Invoca una secuencia de métodos y maneja cualquier excepción que ocurra.
     * @param i un identificador para la tarea, que puede influir en su comportamiento.
     */
    public static void execute(int i){
        log.info("Iniciando tarea {}", i);
        try{
            method1(i);
        }catch (Exception e){
            // Captura y registra cualquier excepción de la cadena de llamadas.
            log.error("Error en la tarea {} ", i, e);
        }
        log.info("Finalizando tarea {}", i);
    }

    /**
     * Primer método en la cadena de llamadas.
     * Introduce un pequeño retardo y propaga las excepciones.
     * @param i el identificador de la tarea.
     */
    private static void method1(int i){
        CommonUtils.sleep(Duration.ofMillis(300));
        try{
            method2(i);
        }catch (Exception e){
            // Re-lanza la excepción para que sea capturada por el método `execute` de nivel superior.
            throw new RuntimeException(e);
        }
    }

    /**
     * Segundo método en la cadena de llamadas.
     * @param i el identificador de la tarea.
     */
    private static void method2(int i){
        CommonUtils.sleep(Duration.ofMillis(100));
        method3(i);
    }

    /**
     * Tercer y último método en la cadena de llamadas.
     * Este método puede lanzar una excepción bajo una condición específica,
     * lo que generará una traza de pila que se remonta hasta `execute`.
     * @param i el identificador de la tarea.
     */
    private static void method3(int i){
        CommonUtils.sleep(Duration.ofMillis(500));
        // Condición para simular un error.
        if(i == 4){
            throw new IllegalArgumentException("i no puede ser 4");
        }
    }

}
