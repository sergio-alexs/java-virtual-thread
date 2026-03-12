package com.vinsguru.sec09;

import com.vinsguru.sec09.security.scopedvalue.AuthenticationService;
import com.vinsguru.sec09.security.scopedvalue.SecurityContextHolder;
import com.vinsguru.util.CommonUtils;

/**
 * Punto de entrada para la demostración de acceso a documentos utilizando {@link ScopedValue}.
 * <p>
 * Esta clase refactoriza el ejemplo de {@link Lec03DocumentAccessWithThreadLocal} para
 * usar {@link ScopedValue}, demostrando su seguridad, simplicidad y la potente
 * característica de "rebinding" (re-ligadura) para elevación temporal de privilegios.
 * </p>
 */
public class Lec07DocumentAccessWithScopedValue {

    private static final com.vinsguru.sec09.controller.DocumentController documentController = new com.vinsguru.sec09.controller.DocumentController(SecurityContextHolder::getContext);

    public static void main(String[] args) {

        // Se simula el flujo de trabajo para un usuario con ID 3 (que es un VIEWER).
        documentAccessWorkflow(3, "password");

        // CommonUtils.sleep(Duration.ofSeconds(1));
    }

    /**
     * Define un flujo de trabajo complejo que demuestra la re-ligadura de ScopedValue.
     * @param userId el ID del usuario.
     * @param password la contraseña del usuario.
     */
    private static void documentAccessWorkflow(Integer userId, String password){
        AuthenticationService.loginAndExecute(userId, password, () -> {
            // --- Dentro del ámbito del usuario VIEWER ---
            documentController.read(); // Éxito: VIEWER puede leer.
            // Se entra en un ámbito anidado con privilegios de ADMIN.
            AuthenticationService.runAsAdmin(() -> { // REBINDING
                // --- Dentro del ámbito temporal de ADMIN ---
                documentController.edit();
                documentController.delete();
            });
            // Se ha salido del ámbito de runAsAdmin. El contexto revierte automáticamente a VIEWER.
            try {
                documentController.delete(); // Falla: El usuario vuelve a ser VIEWER y no puede borrar.
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

}
