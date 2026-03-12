package com.vinsguru.sec03;

import com.vinsguru.util.CommonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Proporciona una tarea simulada que es intensiva en el uso de la CPU.
 * Se utiliza en {@link CPUTaskDemo} para comparar el rendimiento de diferentes tipos de hilos.
 */
public class Task {

    private static final Logger log = LoggerFactory.getLogger(Task.class);

    /**
     * Ejecuta una tarea intensiva en CPU y mide su duración.
     * @param i el número para el cual se calculará la secuencia de Fibonacci.
     */
    public static void cpuIntensive(int i){
        log.info("Iniciando tarea de CPU. Información del hilo: {}", Thread.currentThread());
        var timeTaken = CommonUtils.timer(() -> findFib(i));
        log.info("Finalizando tarea de CPU. Tiempo tomado: {} ms", timeTaken);
    }


    /**
     * Calcula el número de Fibonacci de forma recursiva.
     * <p>
     * Este algoritmo tiene una complejidad exponencial (O(2^N)) y es intencionadamente ineficiente
     * para simular una carga de trabajo que mantiene a la CPU ocupada, en lugar de
     * esperar por operaciones de E/S.
     * </p>
     * @param input el número para el que se va a calcular el Fibonacci.
     * @return el resultado del cálculo de Fibonacci.
     */
    public static long findFib(long input){
        if(input < 2)
            return input;
        return findFib(input - 1) + findFib(input - 2);
    }

}
