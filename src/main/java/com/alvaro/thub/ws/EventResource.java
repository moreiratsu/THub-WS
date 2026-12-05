package com.alvaro.thub.ws;

import java.util.Date;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.alvaro.thub.dao.criteria.EventCriteria;
import com.alvaro.thub.model.Event;
import com.alvaro.thub.model.EventDTO;
import com.alvaro.thub.service.EventService;
import com.alvaro.thub.service.ServiceException;
import com.alvaro.thub.service.impl.EventServiceImpl;
import com.alvaro.thub.utils.Results;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.servers.Server;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Servicio Web para eventos deportivos
 */
@OpenAPIDefinition(servers = { @Server(url = "/thub-ws/api") })
// http://localhost:8080/thub-ws/swagger-ui

@Path("/event")
public class EventResource {

	private static Logger logger = LogManager.getLogger(EventResource.class);

	private EventService eventService = null;

	public EventResource() {
		eventService = new EventServiceImpl();
	}

	@GET
	@Path("/{id}")
	@Operation(summary = "Obtener un evento", description = "Devuelve un eventoa partir de su ID")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Evento encontrado", content = @Content(schema = @Schema(implementation = EventDTO.class))),
			@ApiResponse(responseCode = "404", description = "Evento no encontrado", content = @Content),
			@ApiResponse(responseCode = "500", description = "Error interno en la búsqueda", content = @Content) })
	@Produces(MediaType.APPLICATION_JSON)
	public Response getById(@PathParam("id") long id) {
		try {
			EventDTO event = eventService.findById(id);
			if (event == null) {
				return Response.status(Response.Status.NOT_FOUND).build();
			}
			return Response.ok(event).build();
		} catch (ServiceException se) {
			logger.error(se.getMessage(), se, id);
			return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(id).build();
		}
	} // http://localhost:8080/thub-ws/api/event/1

	@GET
	@Operation(summary = "Buscar eventos", description = "Busca eventos aplicando criterio de búsqueda.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Búsqueda realizada. Puede devolver una lista vacía.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = EventDTO[].class))),
			@ApiResponse(responseCode = "400", description = "Algún parámetro tiene un formato incorrecto.", content = @Content),
			@ApiResponse(responseCode = "500", description = "Error interno al buscar los eventos.", content = @Content) })
	@Produces(MediaType.APPLICATION_JSON)
	public Response getByCriteria(@QueryParam("id") Long id, @QueryParam("name") String name,
			@QueryParam("start-date") Date startDate, @QueryParam("end-date") Date endDate,
			@QueryParam("format") Long formatId, @QueryParam("creator") Long creatorUserId,
			@QueryParam("status") Long statusId, @QueryParam("country") Long countryId,
			@QueryParam("province") Long provinceId, @QueryParam("locality") Long localityId,
			@QueryParam("sport") Long sportId) {

		EventCriteria criterios = new EventCriteria();

		criterios.setId(id);
		criterios.setName(name);
		criterios.setStartDate(startDate);
		criterios.setEndDate(endDate);
		criterios.setFormatId(formatId);
		criterios.setCreatorUserId(creatorUserId);
		criterios.setStatusId(statusId);
		criterios.setCountryId(countryId);
		criterios.setProvinceId(provinceId);
		criterios.setLocalityId(localityId);
		criterios.setSportId(sportId);

		try {
			Results<EventDTO> resultados = eventService.findBy(criterios, 1, Integer.MAX_VALUE);
			return Response.ok(resultados).build();
		} catch (ServiceException se) {
			logger.error(se.getMessage(), se, criterios);
			return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(id).build();
		}
	}
	// http://localhost:8080/thub-ws/api/event?nombre=liga

	@POST
	@Path("/create")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	@Operation(summary = "Guarda un evento", description = "Guarda en persistencia un nuevo evento deportivo.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Evento creado", content = @Content(schema = @Schema(implementation = EventDTO.class))),
			@ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content),
			@ApiResponse(responseCode = "500", description = "Error interno al guardar el evento", content = @Content) })
	public Response createEvent(Event evento) { // es mejor pasar el POJO

		try {
			EventDTO nuevoEvento = eventService.create(evento, null);
			return Response.ok(nuevoEvento).build();
		} catch (ServiceException se) {
			logger.error(se.getMessage(), se, evento);
	        return Response.status(Response.Status.BAD_REQUEST).build();
		}
	} // http://localhost:8080/thub-ws/swagger-ui/#/default/createEvent
	/*
	 * {
  "name": "Torneo de prueba x",
  "startDate": "2026-12-10T10:00:00Z",
  "endDate": "2026-12-10T18:00:00Z",
  "formatId": 1,
  "statusId": 1,
  "creatorUserId": 1
}
	 */

	@PUT
	@Path("/update")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	@Operation(summary = "Actualiza un evento", description = "Actualiza un evento deportivo.")
	@RequestBody(description = "Datos del evento a actualizar", required = true, content = @Content(schema = @Schema(implementation = Event.class)))
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Evento actualizdo", content = @Content(schema = @Schema(implementation = EventDTO.class))),
			@ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content),
			@ApiResponse(responseCode = "500", description = "Error interno al actualizar el evento", content = @Content) })
	public Response updateEvent(Event evento) {

		try {
			boolean eventoActualizado = eventService.update(evento, null);
			return Response.ok(eventoActualizado).build();
		} catch (ServiceException se) {
			logger.error(se.getMessage(), se, evento);
			return Response.status(Response.Status.BAD_REQUEST).entity(evento).build();
		}
	} // http://localhost:8080/thub-ws/swagger-ui/#/default/updateEvent
	/*
	 * {
  "id": 23, aqui va el id del evento creado en el anterior
  "name": "Torneo de prueba actualizado",
  "startDate": "2026-12-10T10:00:00Z",
  "endDate": "2026-12-10T18:00:00Z",
  "formatId": 1,
  "statusId": 1,
  "creatorUserId": 1
}
	 */
	
	@DELETE
	@Path("/delete/{id}")
	@Produces(MediaType.APPLICATION_JSON)
	@Operation(
		summary = "Elimina un evento deportivo",
		description = "Elimina de forma permanente el evento deportivo identificado por su ID."
	)
	@ApiResponses({
		@ApiResponse(
			responseCode = "200",
			description = "Resultado de la operación de eliminación (true si se eliminó, false si no existía)",
			content = @Content(
				mediaType = MediaType.APPLICATION_JSON,
				schema = @Schema(implementation = Boolean.class, example = "true")
			)
		),
		@ApiResponse(
			responseCode = "400",
			description = "El identificador proporcionado no tiene un formato válido",
			content = @Content
		),
		@ApiResponse(
			responseCode = "404",
			description = "No se encontró ningún evento con el ID indicado",
			content = @Content
		),
		@ApiResponse(
			responseCode = "500",
			description = "Error interno del servidor al eliminar el evento; devuelve el ID solicitado",
			content = @Content(
				mediaType = MediaType.APPLICATION_JSON,
				schema = @Schema(implementation = Long.class, example = "101")
			)
		)
	})
	public Response deleteEvent(@PathParam("id") long id) {
		try {
			boolean deleted = eventService.delete(id);
			return Response.ok(deleted).build();
		} catch (ServiceException se) {
			logger.error(se.getMessage(), se, id);
			return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(id).build();
		}
	}
}
