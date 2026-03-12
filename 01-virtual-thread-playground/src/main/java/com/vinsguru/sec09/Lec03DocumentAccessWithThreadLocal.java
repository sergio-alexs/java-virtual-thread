package com.vinsguru.sec09;

import com.vinsguru.sec09.controller.DocumentController;
import com.vinsguru.sec09.security.threadlocal.AuthenticationService;
import com.vinsguru.sec09.security.threadlocal.SecurityContextHolder;
import com.vinsguru.util.CommonUtils;

import java.time.Duration;

/**
 * Punto de entrada para la demostración de acceso a documentos utilizando {@link ThreadLocal}.
 * <p>
 * Esta clase simula dos usuarios concurrentes (un admin y un editor) que intentan
 * realizar operaciones. Cada usuario se ejecuta en su propio hilo virtual,
 * y su contexto de seguridad se gestiona a través de un ThreadLocal.
 * </p>
 */
public class Lec03DocumentAccessWithThreadLocal {

    // Se crea una instancia del controlador, inyectándole el método para obtener el
    // contexto de seguridad del hilo actual.
    private static final DocumentController documentController = new DocumentController(SecurityContextHolder::getContext);

    public static void main(String[] args) {

        // Se simulan dos peticiones concurrentes, cada una en un hilo virtual.
        // Como cada hilo tiene su propio ThreadLocal, el contexto de un usuario
        // no interfiere con el del otro.
        Thread.ofVirtual().name("admin-thread").start(() -> documentAccessWorkflow(1, "password"));
        Thread.ofVirtual().name("editor-thread").start(() -> documentAccessWorkflow(2, "password"));

        // Se espera un momento para que los hilos virtuales terminen su ejecución.
        CommonUtils.sleep(Duration.ofSeconds(1));

    }

    /**
     * Define el flujo de trabajo para una sesión de usuario: autenticación y acciones.
     * @param userId el ID del usuario.
     * @param password la contraseña del usuario.
     */
    private static void documentAccessWorkflow(Integer userId, String password){
        // El método loginAndExecute se encarga de establecer y limpiar el ThreadLocal.
        AuthenticationService.loginAndExecute(userId, password, () -> {
            // Este código se ejecuta "dentro" de la sesión autenticada.
            documentController.read();
            try {
                documentController.edit();
            } catch (Exception e) {
                // Se esperan excepciones de seguridad, se registran en lugar de detener todo.
                e.printStackTrace();
            }
            try {
                documentController.delete();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

}
