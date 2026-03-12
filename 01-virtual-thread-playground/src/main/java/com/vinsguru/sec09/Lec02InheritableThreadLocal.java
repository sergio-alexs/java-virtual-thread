package com.vinsguru.sec09;

import com.vinsguru.util.CommonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.UUID;

/**
 * Demuestra el uso de {@link InheritableThreadLocal}.
 * <p>
 * A diferencia de un {@link ThreadLocal} normal, un {@link InheritableThreadLocal}
 * permite que los hilos hijos hereden los valores del hilo padre en el momento de la
 * creación del hilo hijo.
 * </p>
 * <p>
 * Aunque esto puede parecer conveniente, su uso es problemático y se desaconseja
 * fuertemente, en especial con hilos virtuales. La herencia solo ocurre en la creación del hilo,
 * y el manejo del ciclo de vida y la limpieza se vuelven muy complejos, pudiendo
 * causar fugas de memoria y comportamiento inesperado.
 * </p>
 */
public class Lec02InheritableThreadLocal {

    private static final Logger log = LoggerFactory.getLogger(Lec02InheritableThreadLocal.class);
    // Se usa InheritableThreadLocal para que los hilos hijos puedan acceder al token.
    private static final ThreadLocal<String> sessionTokenHolder = new InheritableThreadLocal<>();

    public static void main(String[] args) {

        authFilter(() -> orderController());

        CommonUtils.sleep(Duration.ofSeconds(1));
    }

    /**
     * Simula un filtro de autenticación.
     */
    // Filtro Web
    private static void authFilter(Runnable runnable) {
        try {
            var token = authenticate();
            sessionTokenHolder.set(token);
            // Procesamiento de la petición
            runnable.run();
        } finally {
            // La limpieza sigue siendo igual de crítica.
            sessionTokenHolder.remove();
        }
    }

    /**
     * Simula la generación de un token.
     */
    // Servicio de Seguridad
    private static String authenticate(){
        var token = UUID.randomUUID().toString();
        log.info("token={}", token);
        return token;
    }

    /**
     * Simula un controlador.
     */
    // Controlador de Pedidos
    private static void orderController(){
        log.info("orderController: {}", sessionTokenHolder.get());
        orderService();
    }

    /**
     * Simula un servicio que, a su vez, inicia nuevas tareas en hilos hijos.
     */
    private static void orderService(){
        log.info("orderService: {}", sessionTokenHolder.get());
        // Se inician dos hilos virtuales hijos.
        // Gracias a InheritableThreadLocal, estos hilos "heredan" el valor de sessionTokenHolder
        // que tenía el hilo padre en el momento en que se llamó a .start().
        Thread.ofVirtual().name("child-1").start(() -> callProductService());
        Thread.ofVirtual().name("child-2").start(() -> callInventoryService());
    }

    /**
     * Simula una llamada a un servicio de productos desde un hilo hijo.
     */
    // Cliente del servicio de productos
    private static void callProductService(){
        log.info("calling product-service with header. Authorization: Bearer {}", sessionTokenHolder.get());
    }

    /**
     * Simula una llamada a un servicio de inventario desde un hilo hijo.
     */
    // Cliente del servicio de inventario
    private static void callInventoryService(){
        log.info("calling inventory-service with header. Authorization: Bearer {}", sessionTokenHolder.get());
    }

}
