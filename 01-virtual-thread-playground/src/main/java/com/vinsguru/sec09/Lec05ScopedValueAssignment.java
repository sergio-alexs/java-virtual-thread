package com.vinsguru.sec09;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;

/**
 * Demuestra cómo refactorizar el patrón de `ThreadLocal` a `ScopedValue`.
 * <p>
 * Este ejemplo es el equivalente a {@link Lec01ThreadLocal}, pero usando `ScopedValue`.
 * Nótese la simplicidad y seguridad que introduce.
 * </p>
 */
public class Lec05ScopedValueAssignment {

    private static final Logger log = LoggerFactory.getLogger(Lec05ScopedValueAssignment.class);
    // Se define el ScopedValue que contendrá el token.
    private static final ScopedValue<String> SESSION_TOKEN = ScopedValue.newInstance();

    public static void main(String[] args) {

        // Se simulan dos peticiones. Cada una tendrá su propio ámbito y valor para SESSION_TOKEN.
        authFilter(() -> orderController());
        authFilter(() -> orderController());

    }

    /**
     * Simula un filtro de autenticación usando ScopedValue.
     * <p>
     * La diferencia clave con la versión de ThreadLocal es la ausencia del bloque `try-finally`
     * y la llamada a `remove()`. El valor `SESSION_TOKEN` solo existe durante la ejecución
     * del `Runnable` pasado a `run()`. La gestión del ciclo de vida es automática y segura.
     * </p>
     * @param runnable la lógica de negocio a ejecutar dentro del ámbito autenticado.
     */
    // Filtro Web
    private static void authFilter(Runnable runnable) {
        ScopedValue.where(SESSION_TOKEN, authenticate())
                   .run(runnable);
    }

    /**
     * Simula la generación de un token.
     */
    // Servicio de Seguridad
    private static String authenticate() {
        var token = UUID.randomUUID().toString();
        log.info("token={}", token);
        return token;
    }

    /**
     * El resto de la cadena de llamadas no necesita cambios.
     * Siguen accediendo al valor contextual de la misma manera.
     */
    // Controlador de Pedidos
    private static void orderController() {
        log.info("orderController: {}", SESSION_TOKEN.get());
        orderService();
    }

    private static void orderService() {
        log.info("orderService: {}", SESSION_TOKEN.get());
        callProductService();
        callInventoryService();
    }

    // Cliente del servicio de productos
    private static void callProductService() {
        log.info("calling product-service with header. Authorization: Bearer {}", SESSION_TOKEN.get());
    }

    // Cliente del servicio de inventario
    private static void callInventoryService() {
        log.info("calling inventory-service with header. Authorization: Bearer {}", SESSION_TOKEN.get());
    }

}
