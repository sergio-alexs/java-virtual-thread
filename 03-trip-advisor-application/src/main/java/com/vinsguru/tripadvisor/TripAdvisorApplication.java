package com.vinsguru.tripadvisor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Clase principal de la aplicación Trip Advisor.
 * <p>
 * Esta es la clase de punto de entrada (main entry point) para la aplicación Spring Boot.
 * Se encarga de inicializar y ejecutar el contexto de Spring, permitiendo que todos los
 * componentes y configuraciones se carguen automáticamente.
 * </p>
 * <p>
 * La aplicación es un servicio que planifica y reserva viajes, orquestando llamadas a
 * múltiples microservicios para recopilar información sobre vuelos, alojamientos,
 * clima, eventos, transporte y recomendaciones locales.
 * </p>
 *
 * @author Vins Guru
 * @version 1.0
 * @since 1.0
 */
@SpringBootApplication
public class TripAdvisorApplication {

	/**
	 * Método principal que inicia la aplicación Spring Boot.
	 * <p>
	 * Este método es el punto de entrada de la aplicación. Spring Boot lo utiliza para
	 * crear el contexto de aplicación, escanear componentes anotados (@Service, @Controller, etc.),
	 * inyectar dependencias y levantar el servidor.
	 * </p>
	 *
	 * @param args Argumentos de línea de comandos pasados a la aplicación (pueden estar vacíos).
	 */
	public static void main(String[] args) {
		SpringApplication.run(TripAdvisorApplication.class, args);
	}

}
