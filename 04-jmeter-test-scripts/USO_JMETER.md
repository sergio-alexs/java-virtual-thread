# Uso de los archivos JMeter

Este documento explica los pasos para utilizar los archivos `.jmx` presentes en el repositorio y las pruebas que pueden ejecutarse.

## Requisitos previos

1. Instalar Apache JMeter (versión 5.5 o superior recomendada).
2. Java JDK instalado (al menos 11).
3. Configurar la variable de entorno `JAVA_HOME` apuntando al directorio del JDK.
4. Descargar o clonar este repositorio en el equipo.

## Estructura del proyecto

- `trip-plan.jmx`: Plan de prueba para simulación de planificación de viajes.
- `trip-reserve.jmx`: Plan de prueba para simulación de reserva de viajes.

## Pasos para ejecutar una prueba

1. Abrir una terminal o línea de comandos.
2. Navegar al directorio donde están los archivos `.jmx`:
   ```
   cd "\java-virtual-thread\04-jmeter-test-scripts"
   ```
3. Iniciar JMeter en modo GUI (opcional, para editar o explorar los planes):
   ```
   jmeter
   ```
   - Cargar el archivo deseado (`File > Open`).
   - Revisar o ajustar los parámetros (usuarios, ramp-up, etc.).
   - Guardar cambios si se realizan.

4. Ejecutar pruebas desde la línea de comandos:
   ```
   jmeter -n -t trip-plan.jmx -l resultados-plan.jtl
   ```
   - Reemplazar `trip-plan.jmx` por `trip-reserve.jmx` según la prueba.
   - El archivo de salida (`-l`) contendrá los resultados en formato JTL.

5. Analizar resultados:
   - Abrir el archivo `.jtl` con el GUI de JMeter (`File > Open Recent` o `Listener > View Results Tree`).
   - También se pueden generar reportes HTML:
     ```
     jmeter -g resultados-plan.jtl -o reporte-plan
     ```
   - Explorar el directorio `reporte-plan` en un navegador para visualizar métricas.

## Pruebas sugeridas

- **Prueba de carga básica**: ejecutar con 100 usuarios simultáneos, ramp-up de 60 segundos.
- **Prueba de estrés**: incrementar usuarios hasta observar fallos o tiempos altos.
- **Escenarios de flujo**: combinar ambos archivos para simular un flujo completo (planificar y luego reservar).

## Consejos adicionales

- Ajustar los valores de `Thread Group` según el objetivo de la prueba.
- Utilizar `CSV Data Set Config` para alimentar datos variables.
- Revisar configuraciones de timeout y conexiones en los `HTTP Request`.

---

Estos pasos permiten ejecutar y analizar las pruebas definidas por los archivos JMeter presentes en el directorio.