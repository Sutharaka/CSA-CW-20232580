package com.smartcampus.resources;

import com.smartcampus.models.GeniricDAO;
import com.smartcampus.application.DataStore;
import com.smartcampus.exceptions.RoomNotEmptyException;
import com.smartcampus.models.Room;
import com.smartcampus.models.Sensor;
import java.net.URI;
import java.util.List;
import java.util.Map;
import javax.ws.rs.*;
import javax.ws.rs.core.*;

/**
 * REST resource class for managing rooms in the Smart Campus system. Provides
 * endpoints to create, retrieve, and delete rooms.
 */
@Path("/rooms")
@Produces(MediaType.APPLICATION_JSON)
public class SensorRoom {

    // DAO for accessing room data
    private GeniricDAO<Room> allRooms = new GeniricDAO<>(DataStore.ROOMS);

    // DAO for accessing sensor data
    private GeniricDAO<Sensor> allSensors = new GeniricDAO<>(DataStore.SENSORS);

    /*
     * Retrieve all available rooms return HTTP 200 response with list of rooms
     */
    @GET
    public Response getAllRooms() {
        return Response.status(Response.Status.OK)
                .entity(allRooms.getAll())
                .build();
    }

    /*
     * Add a new room to the system and return HTTP 201 if created successfully,
     * HTTP 409 if duplicate ID exists, HTTP 422 if room ID is missing
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response addRoom(Room room) {

        // Validate room object and ensure room ID is provided
        if (room == null || room.getId() == null || room.getId().isBlank()) {
            return Response.status(422)
                    .entity(Map.of(
                            "Message", "Room ID is required."
                    ))
                    .build();
        }

        // Check whether a room with the same ID already exists
        List<Room> rooms = allRooms.getAll();
        for (Room r : rooms) {
            if (r.getId().equals(room.getId())) {
                return Response.status(Response.Status.CONFLICT)
                        .entity(Map.of(
                                "Message", "A room with ID '" + room.getId() + "' already exists."
                        ))
                        .build();
            }
        }

        // Add the new room to datastore
        allRooms.add(room);

        // Create URI for the newly created room resource
        URI location = UriBuilder.fromPath("/api/v1/rooms/{id}")
                .build(room.getId());

        return Response.status(Response.Status.CREATED)
                .location(location)
                .entity(room)
                .build();
    }

    /*
     * Retrieve a room by its ID and return HTTP 200 if found, HTTP 404 if not found
     */
    @GET
    @Path("/{roomId}")
    public Response getRoomById(@PathParam("roomId") String roomId) {

        // Search room list for matching room ID
        List<Room> rooms = allRooms.getAll();
        for (Room r : rooms) {
            if (r.getId().equals(roomId)) {
                return Response.status(Response.Status.OK)
                        .entity(allRooms.getById(roomId))
                        .build();
            }
        }

        // Return not found response if room does not exist
        return Response.status(Response.Status.NOT_FOUND)
                .entity(Map.of(
                        "Message", "Room with room ID: '" + roomId + "' not found."
                ))
                .build();
    }

    /*
     * Delete a room by its ID. A room cannot be deleted if it contains active
     * sensors. And return HTTP 200 if deleted, HTTP 404 if room not found and
     * throws RoomNotEmptyException if active sensors exist in room
     */
    @DELETE
    @Path("/{roomId}")
    public Response deleteRoom(@PathParam("roomId") String roomId) {

        // Check whether room exists
        Room room = allRooms.getById(roomId);
        if (room == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of(
                            "Message", "Room with room ID: '" + roomId + "' not found."
                    ))
                    .build();
        }

        // Retrieve all sensors and sensors assigned to this room
        List<Sensor> sensors = allSensors.getAll();
        List<String> roomSensors = room.getSensorIds();

        // Prevent deletion if any assigned sensor is ACTIVE
        for (String sr : roomSensors) {
            for (Sensor s : sensors) {
                if (sr.equals(s.getId()) && s.getStatus().equals("ACTIVE")) {
                    throw new RoomNotEmptyException(
                            "Room '" + roomId + "' cannot be deleted: it still has active sensors assigned."
                    );
                }
            }
        }

        // Delete room if no active sensors are assigned
        allRooms.delete(room);

        return Response.status(Response.Status.OK)
                .entity(Map.of(
                        "Message", "Room with id " + roomId + " deleted succesfully"
                ))
                .build();
    }
}
