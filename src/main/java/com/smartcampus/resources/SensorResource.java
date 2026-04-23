package com.smartcampus.resources;

import com.smartcampus.models.GeniricDAO;
import com.smartcampus.application.DataStore;
import com.smartcampus.exceptions.LinkedResourceNotFoundException;
import com.smartcampus.models.Room;
import com.smartcampus.models.Sensor;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.ws.rs.*;
import javax.ws.rs.core.*;

/**
 * REST resource class for managing sensors in the Smart Campus system. Provides
 * endpoints to create, retrieve, and filter sensors.
 */
@Path("/sensors")
@Produces(MediaType.APPLICATION_JSON)
public class SensorResource {

    // DAO for accessing sensor data
    private GeniricDAO<Sensor> allSensors = new GeniricDAO<>(DataStore.SENSORS);

    // DAO for accessing room data
    private GeniricDAO<Room> allRooms = new GeniricDAO<>(DataStore.ROOMS);

    /*
     * Retrieve all sensors. Can optionally filter sensors by type using query
     * parameter and return HTTP 200 response with matching sensors
     */
    @GET
    public Response getAllSensors(@QueryParam("type") String type) {

        // Get all sensors from datastore
        List<Sensor> sensors = allSensors.getAll();

        // If type filter is provided, return only matching sensors
        if (type != null && !type.isBlank()) {
            List<Sensor> typeSensors = new ArrayList<>();

            for (Sensor s : sensors) {
                if (s.getType().equals(type)) {
                    typeSensors.add(s);
                }
            }

            return Response.status(Response.Status.OK)
                    .entity(typeSensors)
                    .build();
        }

        // Return all sensors if no filter is provided
        return Response.status(Response.Status.OK)
                .entity(sensors)
                .build();
    }

    /*
     * Add a new sensor to the system. Sensor must have a unique ID and must
     * belong to an existing room and return HTTP 201 if created successfully,
     * HTTP 409 if duplicate sensor ID exists, HTTP 422 if sensor ID is missing
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response addSensor(Sensor sensor) {

        // Validate sensor object and sensor ID
        if (sensor == null || sensor.getId() == null || sensor.getId().isBlank()) {
            return Response.status(422)
                    .entity(Map.of(
                            "Message", "Sensor ID is required."
                    ))
                    .build();
        }

        // Check for duplicate sensor ID
        List<Sensor> sensors = allSensors.getAll();
        for (Sensor s : sensors) {
            if (s.getId().equals(sensor.getId())) {
                return Response.status(Response.Status.CONFLICT)
                        .entity(Map.of(
                                "Message", "A sensor with ID: '" + sensor.getId() + "' already exists."
                        ))
                        .build();
            }
        }

        // Collect all room IDs
        List<Room> rooms = allRooms.getAll();
        List<String> roomIds = new ArrayList<>();

        for (Room r : rooms) {
            roomIds.add(r.getId());
        }

        // Ensure the linked room exists
        if (!roomIds.contains(sensor.getRoomId())) {
            throw new LinkedResourceNotFoundException(
                    "No room with ID '" + sensor.getRoomId() + "' does not exist."
            );
        }

        // Add sensor to datastore
        allSensors.add(sensor);

        // Add sensor ID to the assigned room's sensor list
        allRooms.getById(sensor.getRoomId())
                .getSensorIds()
                .add(sensor.getId());

        return Response.status(Response.Status.CREATED)
                .entity(sensor)
                .build();
    }

    /*
     * Retrieve a sensor by its ID and return HTTP 200 if found, HTTP 404 if not
     * found
     */
    @GET
    @Path("/{sensorId}")
    public Response getRoomById(@PathParam("sensorId") String sensorId) {

        // Search sensor list for matching sensor ID
        List<Sensor> sensors = allSensors.getAll();

        for (Sensor s : sensors) {
            if (s.getId().equals(sensorId)) {
                return Response.status(Response.Status.OK)
                        .entity(allSensors.getById(sensorId))
                        .build();
            }
        }

        // Return not found if sensor does not exist
        return Response.status(Response.Status.NOT_FOUND)
                .entity(
                        Map.of(
                                "Message", "Sensor eith ID: '" + sensorId + "' not found."
                        ))
                .build();
    }

    /**
     * Sub-resource locator for accessing sensor readings and return
     * SensorReadingResource instance
     */
    @Path("/{sensorId}/readings")
    public SensorReadingResource getReadingResource(@PathParam("sensorId") String sensorId) {

        // Check whether sensor exists
        Sensor sensor = allSensors.getById(sensorId);

        if (sensor == null) {
            throw new WebApplicationException(
                    Response.status(Response.Status.NOT_FOUND)
                            .entity(Map.of(
                                    "Message", "Sensor eith ID: '" + sensorId + "' not found."
                            ))
                            .type(MediaType.APPLICATION_JSON)
                            .build()
            );
        }

        // Return reading resource for the sensor
        return new SensorReadingResource(sensorId);
    }

}
