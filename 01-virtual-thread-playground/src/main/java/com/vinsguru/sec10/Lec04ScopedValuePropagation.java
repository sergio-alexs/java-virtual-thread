package com.vinsguru.sec10;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;
import java.util.concurrent.StructuredTaskScope;

/**
 * Demuestra cómo los {@link ScopedValue} se propagan automáticamente a las subtareas
 * creadas dentro de un {@link StructuredTaskScope}.
 * <p>
 * Esta es una de las sinergias más potentes de la concurrencia estructurada con hilos virtuales.
 * El contexto (como tokens de sesión, IDs de transacción, etc.) establecido en el hilo padre
 * se transmite sin esfuerzo a todos los hilos hijos, de forma segura y robusta.
 * </p>
 */
public class Lec04ScopedValuePropagation {

    private static final Logger log = LoggerFactory.getLogger(Lec04ScopedValuePropagation.class);
    private static final ScopedValue<String> SESSION_TOKEN = ScopedValue.newInstance();

    public static void main(String[] args) {

        // Simula el inicio de una petición web que pasa por un filtro de autenticación.
        authFilter(() -> orderController());

    }

    /**
     * Simula un filtro web que intercepta una petición, autentica al usuario y establece
     * el token de sesión en un ScopedValue.
     * @param runnable La lógica del controlador a ejecutar.
     */
    private static void authFilter(Runnable runnable) {
        // Se liga el SESSION_TOKEN a un nuevo valor para el ámbito de esta petición.
        ScopedValue.where(SESSION_TOKEN, authenticate())
                   .run(runnable);
    }

    /**
     * Simula la generación de un token de sesión.
     * @return Un nuevo token.
     */
    private static String authenticate() {
        var token = UUID.randomUUID().toString();
        log.info("token={}", token);
        return token;
    }

    /**
     * Simula un controlador que recibe la petición y delega al servicio de negocio.
     */
    private static void orderController() {
        // El token está disponible aquí.
        log.info("orderController: {}", SESSION_TOKEN.get());
        orderService();
    }

    /**
     * El servicio de pedidos divide el trabajo en subtareas concurrentes usando StructuredTaskScope.
     */
    private static void orderService() {
        // El token también está disponible aquí.
        log.info("orderService: {}", SESSION_TOKEN.get());

        // Se crea un StructuredTaskScope DENTRO del ámbito donde SESSION_TOKEN ya está ligado.
        try(var scope = new StructuredTaskScope.ShutdownOnFailure()){

            // ¡MAGIA! Al llamar a fork(), los nuevos hilos virtuales creados para estas subtareas
            // HEREDAN automáticamente todos los ScopedValues ligados en el hilo actual (padre).
            // No es necesario pasar el token manualmente.
            scope.fork(Lec04ScopedValuePropagation::callProductService);
            scope.fork(Lec04ScopedValuePropagation::callInventoryService);

            // Espera a que ambas subtareas (product e inventory) terminen.
            scope.join();
            scope.throwIfFailed(); // Lanza una excepción si alguna de las subtareas falló.
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Simula una llamada a un servicio de productos. Se ejecuta en un hilo hijo.
     * @return null, ya que es un Callable<Void>.
     */
    private static Void callProductService() {
        log.info("calling product-service with header. Authorization: Bearer {}", SESSION_TOKEN.get());
        return null;
    }

    /**
     * Simula una llamada a un servicio de inventario. Se ejecuta en otro hilo hijo.
     * @return null, ya que es un Callable<Void>.
     */
    private static Void callInventoryService() {
        log.info("calling inventory-service with header. Authorization: Bearer {}", SESSION_TOKEN.get());
        return null;
    }

}
