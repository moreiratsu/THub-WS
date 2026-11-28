package com.alvaro.thub.ws;

import java.util.Date;
import org.apache.commons.lang3.time.DateUtils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.alvaro.thub.dao.criteria.EventCriteria;
import com.alvaro.thub.model.EventDTO;
import com.alvaro.thub.service.EventService;
import com.alvaro.thub.service.ServiceException;
import com.alvaro.thub.service.impl.EventServiceImpl;
import com.alvaro.thub.utils.Results;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Servicio Web para eventos deportivos
 */
@Path("/event")
public class EventResource {
	
	private static Logger logger = LogManager.getLogger(EventResource.class);
	
	private EventService eventService = null;

	public EventResource() {
		eventService = new EventServiceImpl();
	}

    @GET
    @Path("/{id}")
    @Operation(
    		summary = "Obtener un evento",
    		description = "Devuelve un eventoa partir de su ID"
    	)
    @ApiResponses({
        @ApiResponse(
                responseCode = "200",
                description = "Evento encontrado",
                content = @Content(schema = @Schema(implementation = EventDTO.class))
        ),
        @ApiResponse(
                responseCode = "404",
                description = "Evento no encontrado",
                content = @Content
        ),
        @ApiResponse(
                responseCode = "500",
                description = "Error interno en la búsqueda",
                content = @Content
        )
})
    @Produces(MediaType.APPLICATION_JSON)
    public Response getById(@PathParam("id") long id) {
    	try {
    		EventDTO event = eventService.findById(id);
    		if (event == null) {
                return Response.status(Response.Status.NOT_FOUND).build();
            }
        	return  Response.ok(event).build();
    	} catch(ServiceException se) {
    		logger.error(se.getMessage(),se,id);
    		return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(id).build();
    	}
    }
    
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getByCriteria(@QueryParam("id") Long id,
    		@QueryParam("nombre")String nombre,
    		@QueryParam("fecha-desde")Date fechaDesde,
    		@QueryParam("fecha-hasta")Date fechaHasta,
    		@QueryParam("estado")Long idEstado){
    	
    		EventCriteria ec = new EventCriteria();
    		try {
    			ec.setName(nombre);
    			ec.setStartDate(fechaDesde==null?null:DateUtils.toLocalDateTime(fechaDesde));
    			ec.setEndDate(fechaHasta==null?null:DateUtils.toLocalDateTime(fechaHasta));
    			ec.setStatusId(idEstado);
    			Results<EventDTO> results = eventService.findBy(ec, 1, Integer.MAX_VALUE);
    			return Response.ok(results).build();
    		}catch(ServiceException se) {
    			logger.error(se.getMessage(),se,ec);
    			return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(id).build();
    		}
    }
}
