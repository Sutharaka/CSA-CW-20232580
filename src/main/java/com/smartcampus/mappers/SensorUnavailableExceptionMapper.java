package com.smartcampus.mappers;

import com.smartcampus.exceptions.SensorUnavailableException;
import java.util.Map;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

/*
 * Exception mapper for handling SensorUnavailableException. This exception
 * occurs when an operation is attempted on a sensor that is currently
 * unavailable, such as when it is under maintenance.
 */
@Provider
public class SensorUnavailableExceptionMapper
        implements ExceptionMapper<SensorUnavailableException> {

    /*
     * Converts SensorUnavailableException into a HTTP 403 Forbidden response
     * and return JSON response containing error message
     */
    @Override
    public Response toResponse(SensorUnavailableException ex) {

        return Response.status(Response.Status.FORBIDDEN)
                .type(MediaType.APPLICATION_JSON)
                .entity(Map.of(
                        "Message", ex.getMessage()
                ))
                .build();
    }
}
