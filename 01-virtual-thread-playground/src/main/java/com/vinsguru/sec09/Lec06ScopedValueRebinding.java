package com.vinsguru.sec09;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;

/**
 * Demuestra la capacidad de "rebinding" (re-ligado) de {@link ScopedValue}.
 * <p>
 * Aunque un {@link ScopedValue} es inmutable una vez ligado en un ámbito, es posible
 * crear un nuevo ámbito anidado donde el mismo `ScopedValue` se liga a un valor diferente.
 * Esto se conoce como "rebinding" o "sombrear" (shadowing) el valor exterior.
 * </p>
 * <p>
 * Cuando el ámbito anidado finaliza, el valor del `ScopedValue` revierte automáticamente
 * al que tenía en el ámbito exterior. Este comportamiento predecible, similar a una pila (stack),
 * es una de sus grandes ventajas, ya que garantiza que el estado no se filtre entre componentes.
 * </p>
 */
public class Lec06ScopedValueRebinding {

    private static final Logger log = LoggerFactory.getLogger(Lec06ScopedValueRebinding.class);
    // La "llave" para nuestro valor de ámbito, que simula un token de sesión.
    private static final ScopedValue<String> SESSION_TOKEN = ScopedValue.newInstance();

    public static void main(String[] args) {
        // El flujo comienza aquí, simulando una petición web que pasa por un filtro de autenticación.
        authFilter(() -> orderController());
    }

    /**
     * Simula un filtro web (como un WebFilter de Jakarta EE) que establece el contexto de seguridad.
     * Define el ámbito exterior, ligando el token de sesión inicial.
     * @param runnable La lógica del controlador que se ejecutará dentro de este ámbito.
     */
    private static void authFilter(Runnable runnable) {
        log.info("Entrando en authFilter");
        // Se crea el ámbito principal. SESSION_TOKEN se liga al valor devuelto por authenticate().
        ScopedValue.where(SESSION_TOKEN, authenticate())
                   .run(runnable);
        log.info("Saliendo de authFilter");
    }

    /**
     * Simula un servicio de seguridad que genera un token de sesión único.
     * @return Un nuevo token de sesión.
     */
    private static String authenticate() {
        var token = UUID.randomUUID().toString();
        log.info("token={}", token);
        return token;
    }

    /**
     * Simula un controlador que maneja una petición para crear un pedido.
     */
    private static void orderController() {
        // Dentro de este método, SESSION_TOKEN.get() devolverá el token original.
        log.info("orderController: {}", SESSION_TOKEN.get());
        orderService();
    }

    /**
     * Simula la lógica de negocio del servicio de pedidos.
     */
    private static void orderService() {
        log.info("orderService (antes del rebinding): {}", SESSION_TOKEN.get());

        // REBINDING: Se crea un ámbito anidado donde SESSION_TOKEN se liga temporalmente a un nuevo valor.
        ScopedValue.where(SESSION_TOKEN, "new-token")
                   .run(() -> callProductService());

        // Al salir del bloque .run() anterior, el valor de SESSION_TOKEN revierte automáticamente
        // al valor del ámbito exterior (el token original).
        log.info("orderService (después del rebinding): {}", SESSION_TOKEN.get());
        callInventoryService();
    }

    /**
     * Simula una llamada a un microservicio de productos.
     * Esta llamada se ejecuta DENTRO del ámbito anidado, por lo que verá el valor "new-token".
     */
    private static void callProductService() {
        log.info("calling product-service with header. Authorization: Bearer {}", SESSION_TOKEN.get());
    }

    /**
     * Simula una llamada a un microservicio de inventario.
     * Esta llamada se ejecuta FUERA del ámbito anidado, por lo que verá el token original.
     */
    private static void callInventoryService() {
        log.info("calling inventory-service with header. Authorization: Bearer {}", SESSION_TOKEN.get());
    }

}
