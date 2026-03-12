# Java Virtual Thread Playground

Este proyecto es un "patio de juegos" diseñado para explorar, aprender y experimentar con las características de concurrencia moderna introducidas en Java a través del Proyecto Loom, con un enfoque especial en los Hilos Virtuales.

## Conceptos Clave Demostrados

El código está organizado en secciones, cada una enfocada en un concepto específico:

*   **Hilos Virtuales vs. Hilos de Plataforma:**
    *   Creación y coste comparativo.
    *   Diferencias en las trazas de pila (`Stack Traces`).

*   **Rendimiento y Planificación:**
    *   Comportamiento en tareas limitadas por **CPU** (CPU-bound) vs. tareas limitadas por **E/S** (I/O-bound).
    *   **Planificación Cooperativa** (`Cooperative Scheduling`) y el uso de `Thread.yield()`.

*   **Problemas de Concurrencia y Soluciones:**
    *   **Condiciones de Carrera** (`Race Conditions`) con estado mutable compartido.
    *   **Sincronización:** Uso de `synchronized` y `ReentrantLock`.
    *   **Fijación de Hilos** (`Thread Pinning`): Qué es, por qué ocurre con `synchronized` y cómo `ReentrantLock` lo soluciona.

*   **Gestión de Datos en Hilos:**
    *   El clásico `ThreadLocal` y sus peligros (fugas de memoria si no se usa `remove()`).
    *   El moderno `ScopedValue`: inmutabilidad, ciclo de vida automático y propagación segura.
    *   **Re-ligado** (`Rebinding`) de `ScopedValue` para elevación temporal de privilegios.

*   **Concurrencia Estructurada:**
    *   Uso de `StructuredTaskScope` para gestionar grupos de tareas como una unidad.
    *   Políticas de finalización:
        *   `ShutdownOnFailure`: Todo o nada. Falla si una subtarea falla.
        *   `ShutdownOnSuccess`: Carrera. Toma el primer resultado exitoso.
    *   Propagación automática de `ScopedValue` a los hilos hijos.

*   **Patrones Adicionales:**
    *   Uso de `ThreadFactory` para centralizar la creación de hilos.
    *   Limitación de concurrencia usando un `Semaphore`.

## Estructura del Proyecto

El código fuente se encuentra en `src/main/java/com/vinsguru` y está dividido en los siguientes paquetes:

-   `sec01`: Creación de Hilos Virtuales y de Plataforma.
-   `sec02`: Demostración de las diferencias en las Trazas de Pila.
-   `sec03`: Comparativa de rendimiento en tareas intensivas en CPU.
-   `sec04`: Demostración de la Planificación Cooperativa.
-   `sec05`: Condiciones de Carrera, `synchronized`, `Thread Pinning` y `ReentrantLock`.
-   `sec06`: Uso de `ThreadFactory` y otros métodos de la clase `Thread`.
-   `sec07`: Implementación de un limitador de concurrencia.
-   `sec09`: Comparativa entre `ThreadLocal`, `InheritableThreadLocal` y `ScopedValue`.
-   `sec10`: Ejemplos de `StructuredTaskScope` y su integración con `ScopedValue`.

## Cómo Ejecutar los Ejemplos

Este es un proyecto Maven estándar. Puedes abrirlo en tu IDE favorito (IntelliJ, Eclipse, VSCode) y ejecutar los métodos `main` de cada clase `LecXX...java`.

### Requisitos

-   **JDK 21** o superior.

### Opciones de la JVM

Algunas demostraciones requieren argumentos específicos en la JVM para funcionar o para observar ciertos comportamientos. Asegúrate de añadirlos en la configuración de ejecución de tu IDE.

*   **Para `ScopedValue` y `StructuredTaskScope` (`sec09`, `sec10`):**
    Estas características están en modo "preview" en JDK 21. Debes habilitarlas:
    ```
    --enable-preview
    ```

*   **Para `Lec03ThreadPinning.java` y `Lec05ReentrantLockWithIO.java`:**
    Para que la JVM te avise cuando un hilo virtual es "fijado" a su hilo portador, usa:
    ```
    -Djdk.tracePinnedThreads=short
    ```
    (También puedes usar `full` para una traza de pila completa).

*   **Para `CooperativeSchedulingDemo.java`:**
    Para forzar que todos los hilos virtuales se ejecuten en un único hilo de plataforma y así observar claramente el efecto de la planificación cooperativa, usa:
    ```
    -Djdk.virtualThreadScheduler.parallelism=1
    ```

## Pruebas de Carga con JMeter

El directorio `04-jmeter-test-scripts` contiene planes de prueba de JMeter (`.jmx`) que se pueden usar para generar carga en las aplicaciones de ejemplo (como el servicio de reserva de viajes) y observar el comportamiento del sistema bajo estrés.

---

¡Feliz codificación!