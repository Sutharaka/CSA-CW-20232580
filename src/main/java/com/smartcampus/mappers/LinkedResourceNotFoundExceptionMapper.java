package com.smartcampus.mappers;

import com.smartcampus.exceptions.LinkedResourceNotFoundException;
import java.util.Map;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

/*
 * Exception mapper for handling LinkedResourceNotFoundException. This exception
 * occurs when a requested related resource such as a room linked to a sensor
 * does not exist.
 */
@Provider
public class LinkedResourceNotFoundExceptionMapper
        implements ExceptionMapper<LinkedResourceNotFoundException> {

    /*
     * Converts LinkedResourceNotFoundException into a HTTP 422 Unprocessable
     * Entity response and return JSON response containing error message
     */
    @Override
    public Response toResponse(LinkedResourceNotFoundException ex) {

        return Response.status(422)
                .type(MediaType.APPLICATION_JSON)
                .entity(Map.of(
                        "Message", ex.getMessage()
                ))
                .build();
    }
}
