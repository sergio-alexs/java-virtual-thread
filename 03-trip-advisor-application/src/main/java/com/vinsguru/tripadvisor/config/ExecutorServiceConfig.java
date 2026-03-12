package com.vinsguru.tripadvisor.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnThreading;
import org.springframework.boot.thread.Threading;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Configuración de Spring para proveer un bean de {@link ExecutorService}.
 * <p>
 * Esta clase utiliza la configuración condicional de Spring Boot para crear
 * un tipo de ExecutorService u otro, dependiendo de si los hilos virtuales
 * están habilitados en la aplicación.
 * </p>
 * <p>
 * <strong>Hilos Virtuales vs Hilos de Plataforma:</strong>
 * <ul>
 *   <li><strong>Hilos virtuales:</strong> Más ligeros, mejor rendimiento para E/S (Java 21+)</li>
 *   <li><strong>Hilos de plataforma:</strong> Hilos del sistema operativo, alternativa compatible</li>
 * </ul>
 * </p>
 * <p>
 * La elección se controla mediante la propiedad {@code spring.threads.virtual.enabled}
 * en {@code application.properties}.
 * </p>
 *
 * @see java.util.concurrent.ExecutorService Para más información sobre el servicio de ejecución
 * @see org.springframework.boot.thread.Threading Para las opciones de configuración
 */
@Configuration
public class ExecutorServiceConfig {

    /**
     * Crea un bean de ExecutorService que utiliza hilos virtuales.
     * <p>
     * Este método se invoca SOLO si {@code spring.threads.virtual.enabled} es {@code true}
     * en la configuración de la aplicación.
     * </p>
     * <p>
     * Los hilos virtuales son ideales para tareas de E/S (entrada/salida) como:
     * <ul>
     *   <li>Llamadas a servicios REST externos</li>
     *   <li>Consultas a bases de datos</li>
     *   <li>Lectura/escritura de archivos</li>
     * </ul>
     * Pueden crear y destruir millonesde instancias sin impacto en rendimiento.
     * </p>
     *
     * @return Un {@link ExecutorService} que crea un nuevo hilo virtual para cada tarea.
     *         Verá el código comentado: {@code Executors.newVirtualThreadPerTaskExecutor()}.
     */
    @Bean
    @ConditionalOnThreading(Threading.VIRTUAL)
    public ExecutorService virtualThreadExecutor(){
        // Ideal para las tareas de E/S de esta aplicación.
        return Executors.newVirtualThreadPerTaskExecutor();
    }

    /**
     * Crea un bean de ExecutorService que utiliza hilos de plataforma (un pool cacheado).
     * <p>
     * Este método se invoca SOLO si los hilos virtuales están deshabilitados
     * (cuando {@code spring.threads.virtual.enabled} es {@code false}).
     * </p>
     * <p>
     * Utiliza un pool cacheado que:
     * <ul>
     *   <li>Reutiliza hilos existentes cuando están disponibles</li>
     *   <li>Crea nuevos hilos bajo demanda si es necesario</li>
     *   <li>Destruye hilos que no se hayan usado en 60 segundos</li>
     * </ul>
     * </p>
     * <p>
     * Es una alternativa compatible para entornos que no soportan Java 21+ o hilos virtuales.
     * </p>
     *
     * @return Un {@link ExecutorService} con un pool cacheado de hilos de plataforma.
     *
     * @see java.util.concurrent.Executors#newCachedThreadPool() Para detalles del pool cacheado
     */
    @Bean
    @ConditionalOnThreading(Threading.PLATFORM)
    public ExecutorService platformThreadExecutor(){
        return Executors.newCachedThreadPool();
    }

}
