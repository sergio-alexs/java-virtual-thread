package com.vinsguru.tripadvisor.client;

import com.vinsguru.tripadvisor.dto.FlightReservationRequest;
import com.vinsguru.tripadvisor.dto.FlightReservationResponse;
import org.springframework.web.client.RestClient;

/**
 * Cliente para comunicarse con el microservicio de reservas de vuelos.
 * <p>
 * Este cliente es responsable de procesar las solicitudes de reserva de vuelos
 * y comunicarse con el servicio externo de reservas. A diferencia de otros clientes
 * que usan GET, este utiliza POST para enviar una solicitud con información detallada
 * del vuelo a reservar.
 * </p>
 * <p>
 * <strong>Transaccional:</strong> Esta operación debe ser atómica. Si falla por cualquier
 * razón (error de red, error del servidor, etc.), la reserva no se crea.
 * </p>
 */
public class FlightReservationServiceClient {

    private final RestClient client;

    /**
     * Constructor que inyecta el RestClient pre-configurado.
     *
     * @param client El cliente REST con la URL base del servicio de reservas.
     */
    public FlightReservationServiceClient(RestClient client) {
        this.client = client;
    }

    /**
     * Envía una solicitud de reserva de vuelo al microservicio y obtiene la confirmación.
     * <p>
     * Este método realiza una petición HTTP POST con el cuerpo de la solicitud,
     * lo que causa que el servidor cree una nueva reserva de vuelo. Si la operación
     * es exitosa, se devuelve una respuesta con el ID de la reserva y confirmación.
     * </p>
     * <p>
     * <strong>Importante:</strong>
     * <ul>
     *   <li>Esta es una operación que modifica estado en el servidor (crea una reserva)</li>
     *   <li>Es responsabilidad del llamador manejar los fallos y posibles reintentos</li>
     *   <li>Si hay un error, el servidor puede haber aplicado la reserva parcialmente</li>
     * </ul>
     * </p>
     *
     * @param request El objeto con todos los detalles de la reserva a procesar.
     * @return Un objeto {@link FlightReservationResponse} con confirmación y ID de reserva.
     * @throws org.springframework.web.client.HttpClientErrorException Si hay un error HTTP
     *         (ej. vuelo no disponible, datos inválidos).
     * @throws org.springframework.web.client.HttpServerErrorException Si hay un error en el servidor.
     * @throws org.springframework.web.client.ResourceAccessException Si hay un problema de conectividad.
     *
     * @see FlightReservationRequest Para la estructura de la solicitud
     * @see FlightReservationResponse Para la estructura de la respuesta
     */
    public FlightReservationResponse reserve(FlightReservationRequest request) {
        return this.client.post() // Realiza una petición POST.
                          .body(request) // Establece el cuerpo de la petición.
                          .retrieve() // Ejecuta la petición.
                          .body(FlightReservationResponse.class); // Deserializa la respuesta.
    }

}
