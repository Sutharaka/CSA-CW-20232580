package com.smartcampus.resources;

import com.smartcampus.models.GeniricDAO;
import com.smartcampus.application.DataStore;
import com.smartcampus.exceptions.SensorUnavailableException;
import com.smartcampus.models.Sensor;
import com.smartcampus.models.SensorReading;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.ws.rs.*;
import javax.ws.rs.core.*;

/**
 * Sub-resource class for managing readings of a specific sensor. Handles
 * retrieval and creation of sensor readings.
 */
@Produces(MediaType.APPLICATION_JSON)
public class SensorReadingResource {

    // Sensor ID passed from parent resource
    private final String sensorId;

    // Stores sensor readings grouped by sensor ID
    private Map<String, List<SensorReading>> allSensorReadings = DataStore.READINGS;

    // DAO for accessing sensor data
    private GeniricDAO<Sensor> allSensors = new GeniricDAO<>(DataStore.SENSORS);

    /*
     * Constructor receives sensor ID from SensorResource.
     */
    public SensorReadingResource(String sensorId) {
        this.sensorId = sensorId;
    }

    /*
     * Retrieve all readings for the selected sensor, along with sensor details
     * and return HTTP 200 response with sensor data and readings
     */
    @GET
    public Response getReadings() {

        // Retrieve sensor details
        Sensor sensor = allSensors.getById(sensorId);

        // Retrieve all readings related to sensor
        List<SensorReading> idReadings = allSensorReadings.get(sensorId);

        // Return sensor details together with readings
        return Response.status(Response.Status.OK)
                .entity(Map.of(
                        "sensorId", sensor.getId(),
                        "type", sensor.getType(),
                        "status", sensor.getStatus(),
                        "currentValue", sensor.getCurrentValue(),
                        "roomId", sensor.getRoomId(),
                        "readings", idReadings
                ))
                .build();
    }

    /*
     * Add a new reading to the selected sensor. Sensor cannot accept readings
     * while under maintenance. And return HTTP 201 if reading added
     * successfully, HTTP 422 if request body is missing and throws
     * SensorUnavailableException if sensor is under maintenance
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response addReading(SensorReading reading) {

        // Prevent adding readings if sensor is under maintenance
        if ("MAINTENANCE".equalsIgnoreCase(
                allSensors.getById(sensorId).getStatus())) {

            throw new SensorUnavailableException(
                    "Sensor '" + sensorId + "' is under maintenance."
            );
        }

        // Validate request body
        if (reading == null) {
            return Response.status(422)
                    .entity(Map.of(
                            "Message", "Reading body is required."
                    ))
                    .build();
        }

        // Auto-generate reading ID and timestamp
        SensorReading newReading = new SensorReading(reading.getValue());

        // Create reading list if sensor has no previous readings
        if (allSensorReadings.get(sensorId) == null) {
            allSensorReadings.put(sensorId, new ArrayList<>());
        }

        // Add reading to sensor history
        allSensorReadings.get(sensorId).add(reading);

        // Update current sensor value
        allSensors.getById(sensorId)
                .setCurrentValue(reading.getValue());

        // Return created reading
        return Response.status(Response.Status.CREATED)
                .entity(newReading)
                .build();
    }

}
