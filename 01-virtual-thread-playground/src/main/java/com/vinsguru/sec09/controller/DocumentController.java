package com.vinsguru.sec09.controller;

import com.vinsguru.sec09.security.SecurityContext;
import com.vinsguru.sec09.security.UserRole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Supplier;

/**
 * Simula un controlador que maneja operaciones sobre un documento,
 * con lógica de autorización para cada operación.
 */
//@RestController
public class DocumentController {

    private static final Logger log = LoggerFactory.getLogger(DocumentController.class);
    private final Supplier<SecurityContext> securityContextSupplier;

    /**
     * Construye el controlador.
     * @param securityContextSupplier Un proveedor (Supplier) que dará acceso al contexto
     *                                de seguridad actual. Usar un Supplier en lugar de
     *                                acoplarse directamente a una clase estática como
     *                                SecurityContextHolder hace que esta clase sea más
     *                                fácil de probar unitariamente.
     */
    public DocumentController(Supplier<SecurityContext> securityContextSupplier) {
        this.securityContextSupplier = securityContextSupplier;
    }

    /**
     * Simula la lectura de un documento. Requiere al menos el rol de VIEWER.
     */
    //@HasRole(VIEWER)
    public void read(){
        this.validateUserRole(UserRole.VIEWER);
        log.info("reading");
    }

    /**
     * Simula la edición de un documento. Requiere al menos el rol de EDITOR.
     */
    //@HasRole(EDITOR)
    public void edit(){
        this.validateUserRole(UserRole.EDITOR);
        log.info("editing");
    }

    /**
     * Simula la eliminación de un documento. Requiere el rol de ADMIN.
     */
    //@HasRole(ADMIN)
    public void delete(){
        this.validateUserRole(UserRole.ADMIN);
        log.info("deleting");
    }

    /**
     * Valida que el usuario en el contexto de seguridad actual tenga el rol requerido.
     * @param requiredRole El rol mínimo necesario para realizar la operación.
     * @throws SecurityException si el usuario no tiene los permisos suficientes.
     */
    private void validateUserRole(UserRole requiredRole){
        // Obtiene el contexto de seguridad actual a través del Supplier.
        var securityContext = this.securityContextSupplier.get();
        // Comprueba el permiso.
        if(!securityContext.hasPermission(requiredRole)){
            log.error("user {} does not have {} permission", securityContext.userId(), requiredRole);
            throw new SecurityException("Unauthorized access. Required role: " + requiredRole);
        }
    }

}
