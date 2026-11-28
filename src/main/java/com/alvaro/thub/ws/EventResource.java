package com.alvaro.thub.ws;

import java.util.Date;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.alvaro.thub.dao.criteria.EventCriteria;
import com.alvaro.thub.model.EventDTO;
import com.alvaro.thub.service.EventService;
import com.alvaro.thub.service.ServiceException;
import com.alvaro.thub.service.impl.EventServiceImpl;
import com.alvaro.thub.utils.Results;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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
    } // http://localhost:8080/thub-ws/api/event/1
    
    @GET
    @Operation(
    	    summary = "Buscar eventos",
    	    description = "Busca eventos aplicando criterio de búsqueda."
    	)
    	@ApiResponses(value = {
    	    @ApiResponse(
    	        responseCode = "200",
    	        description = "Búsqueda realizada. Puede devolver una lista vacía.",
    	        content = @Content(
    	            mediaType = "application/json",
    	            schema = @Schema(implementation = Results.class)
    	        )
    	    ),
    	    @ApiResponse(
    	        responseCode = "400",
    	        description = "Algún parámetro tiene un formato incorrecto.",
    	        content = @Content
    	    ),
    	    @ApiResponse(
    	        responseCode = "500",
    	        description = "Error interno al buscar los eventos.",
    	        content = @Content
    	    )
    	})
    @Produces(MediaType.APPLICATION_JSON)
    public Response getByCriteria(
    		@QueryParam("id") Long id,
    		@QueryParam("name")String name,
    		@QueryParam("start-date")Date startDate,
    		@QueryParam("end-date")Date endDate,
    		@QueryParam("format") Long formatId,
            @QueryParam("creator") Long creatorUserId,
            @QueryParam("status") Long statusId,
            @QueryParam("country") Long countryId,
            @QueryParam("province") Long provinceId,
            @QueryParam("locality") Long localityId,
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
    		}catch(ServiceException se) {
    			logger.error(se.getMessage(),se,criterios);
    			return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(id).build();
    		}
    }
    // http://localhost:8080/thub-ws/api/event?nombre=liga
    
}
