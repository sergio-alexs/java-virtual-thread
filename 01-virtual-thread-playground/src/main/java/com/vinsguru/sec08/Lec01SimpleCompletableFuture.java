package com.vinsguru.sec08;

import com.vinsguru.util.CommonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;

/**
 * Una demostración simple del funcionamiento básico de {@link CompletableFuture}.
 * <p>
 * A diferencia de los ejemplos que usan métodos de factoría como `supplyAsync`,
 * aquí se crea un `CompletableFuture` manualmente y se completa explícitamente.
 * Esto ayuda a entenderlo como un contenedor de un resultado que estará disponible "en el futuro".
 * </p>
 */
public class Lec01SimpleCompletableFuture {

    private static final Logger log = LoggerFactory.getLogger(Lec01SimpleCompletableFuture.class);

    public static void main(String[] args) {
        log.info("main se inicia");

        // Obtenemos un CompletableFuture de una tarea que se ejecuta lentamente.
        // La llamada a slowTask() no es bloqueante; retorna inmediatamente.
        var cf = slowTask();
        // thenAccept() registra una acción (un callback) que se ejecutará cuando
        // el Future se complete. Esta llamada tampoco es bloqueante.
        cf.thenAccept(v -> log.info("value={}", v));

        // Si descomentamos la siguiente línea, el hilo `main` se bloquearía aquí
        // hasta que el Future se complete para obtener y mostrar el valor.
       // log.info("value={}", cf.join());
        log.info("main finaliza");

        // Se necesita una pausa aquí porque el hilo `main` (que no es daemon) podría
        // terminar antes de que el hilo virtual dentro de `slowTask` complete su trabajo
        // y se ejecute el callback de `thenAccept`.
        CommonUtils.sleep(Duration.ofSeconds(2));
    }

    /**
     * Crea un CompletableFuture y lo completa inmediatamente.
     * @return un Future ya completado.
     */
    private static CompletableFuture<String> fastTask(){
        log.info("method starts");
        var cf = new CompletableFuture<String>();
        cf.complete("hi");
        log.info("method ends");
        return cf;
    }

    /**
     * Crea un CompletableFuture y lo completa de forma asíncrona después de un retardo.
     * @return un Future que se completará después de 1 segundo.
     */
    private static CompletableFuture<String> slowTask(){
        log.info("method starts");
        var cf = new CompletableFuture<String>();
        Thread.ofVirtual().start(() -> {
            CommonUtils.sleep(Duration.ofSeconds(1));
            // Después de 1 segundo, se completa el Future.
            // Esto disparará la ejecución de cualquier callback registrado (como thenAccept).
            cf.complete("hi");
        });
        log.info("method ends");
        return cf;
    }

}
