package com.smartcampus.mappers;

import com.smartcampus.exceptions.RoomNotEmptyException;
import java.util.Map;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

/*
 * Exception mapper for handling RoomNotEmptyException. This exception occurs
 * when attempting to delete a room that still contains active sensors.
 */
@Provider
public class RoomNotEmptyExceptionMapper
        implements ExceptionMapper<RoomNotEmptyException> {

    /**
     * Converts RoomNotEmptyException into a HTTP 409 Conflict response and
     * return JSON response containing error message
     */
    @Override
    public Response toResponse(RoomNotEmptyException ex) {

        return Response.status(Response.Status.CONFLICT)
                .type(MediaType.APPLICATION_JSON)
                .entity(Map.of(
                        "Message", ex.getMessage()
                ))
                .build();
    }
}
