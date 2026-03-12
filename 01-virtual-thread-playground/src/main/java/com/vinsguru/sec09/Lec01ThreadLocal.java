package com.vinsguru.sec09;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;

/**
 * Demuestra el uso de {@link ThreadLocal} para mantener un contexto a lo largo
 * de una cadena de llamadas dentro del mismo hilo.
 * <p>
 * {@link ThreadLocal} permite almacenar datos que solo son accesibles por un hilo específico.
 * Es una forma de tener una variable "global" pero aislada por hilo.
 * </p>
 * <p>
 * El caso de uso clásico es para pasar información contextual (como un ID de usuario,
 * token de sesión o ID de transacción) sin tener que añadirlo como parámetro a cada método
 * en la cadena de llamadas.
 * </p>
 */
public class Lec01ThreadLocal {

    private static final Logger log = LoggerFactory.getLogger(Lec01ThreadLocal.class);
    // Se crea una instancia de ThreadLocal para almacenar el token de sesión.
    // Cada hilo tendrá su propia copia de este String.
    private static final ThreadLocal<String> sessionTokenHolder = new ThreadLocal<>();

    public static void main(String[] args) {
        // Simula el procesamiento de dos peticiones, una después de la otra.
        authFilter(Lec01ThreadLocal::orderController);
        log.info("--------------------");
        authFilter(Lec01ThreadLocal::orderController);

    }

    /**
     * Simula un filtro de autenticación de un framework web (ej. un WebFilter de Jakarta EE).
     * @param runnable la lógica de negocio a ejecutar (ej. el controlador).
     */
    // WebFilter
    private static void authFilter(Runnable runnable) {
        try {
            // 1. Se autentica y se obtiene un token.
            var token = authenticate();
            // 2. Se establece el token en el ThreadLocal para el hilo actual.
            sessionTokenHolder.set(token);
            // 3. Se procesa la petición (se llama al controlador, servicios, etc.).
            runnable.run();
        } finally {
            // 4. ¡CRÍTICO! Se limpia el valor del ThreadLocal.
            // Si no se hace, y el hilo es reutilizado por un "pool" (como en servidores de
            // aplicaciones o con hilos virtuales), el token de esta petición podría "filtrarse"
            // y ser visto por otra petición no relacionada que use el mismo hilo.
            log.info("limpiando el token");
            sessionTokenHolder.remove();
        }
    }

    /**
     * Simula la generación de un token de autenticación.
     */
    // Servicio de Seguridad
    private static String authenticate(){
        var token = UUID.randomUUID().toString();
        log.info("token={}", token);
        return token;
    }

    /**
     * Simula un controlador que procesa una petición de pedido.
     */
    // Controlador de Pedidos
    private static void orderController(){
        log.info("orderController: {}", sessionTokenHolder.get());
        orderService();
    }

    /**
     * Simula la capa de servicio.
     */
    private static void orderService(){
        log.info("orderService: {}", sessionTokenHolder.get());
        callProductService();
        callInventoryService();
    }

    /**
     * Simula una llamada a un microservicio de productos, pasando el token.
     */
    // Cliente del servicio de productos
    private static void callProductService(){
        log.info("calling product-service with header. Authorization: Bearer {}", sessionTokenHolder.get());
    }

    /**
     * Simula una llamada a un microservicio de inventario, pasando el token.
     */
    // Cliente del servicio de inventario
    private static void callInventoryService(){
        log.info("calling inventory-service with header. Authorization: Bearer {}", sessionTokenHolder.get());
    }

}
