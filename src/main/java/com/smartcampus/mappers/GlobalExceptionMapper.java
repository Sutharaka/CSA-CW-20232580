package com.smartcampus.mappers;

import java.util.Map;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

/*
 * Global exception mapper for handling all unhandled exceptions in the Smart
 * Campus application.
 */
@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Throwable> {

    /*
     * Converts any unhandled exception into a HTTP 500 response and return
     * Standardized JSON error response
     */
    @Override
    public Response toResponse(Throwable exception) {
        return Response.status(500)
                .type(MediaType.APPLICATION_JSON)
                .entity(Map.of("Message", "An unexpected error occurred."))
                .build();
    }
}
