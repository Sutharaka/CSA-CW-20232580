package com.smartcampus.application;

import com.smartcampus.models.Room;
import com.smartcampus.models.Sensor;
import com.smartcampus.models.SensorReading;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*
 * In-memory data store for the Smart Campus application. This class simulates a
 * database using static collections to store rooms, sensors, and sensor
 * readings. It is initialized with sample data at application startup.
 */
public class DataStore {

    // List of all rooms in the system
    public static final List<Room> ROOMS = new ArrayList<>();

    // List of all sensors in the system
    public static final List<Sensor> SENSORS = new ArrayList<>();

    // Map of sensor readings grouped by sensor ID
    public static final Map<String, List<SensorReading>> READINGS = new HashMap<>();

    static {

        // Initialize SENSORS with sample data
        SENSORS.add(new Sensor("Temp-001", "Temperature", "ACTIVE", 10.0, "LIB-301"));
        SENSORS.add(new Sensor("CO2-001", "CO2", "MAINTENANCE", 20.0, "LIB-301"));
        SENSORS.add(new Sensor("Temp-002", "Temperature", "OFFLINE", 30.0, "LIB-301"));
        SENSORS.add(new Sensor("Temp-003", "Temperature", "OFFLINE", 40.0, "LIB-301"));

        // Assign sensors to room LEC-301
        List<String> sensorsLec301 = new ArrayList<>();
        sensorsLec301.add("Temp-001");
        sensorsLec301.add("Temp-002");
        sensorsLec301.add("Temp-003");
        sensorsLec301.add("CO2-001");

        // Initialize ROOMS with sample data
        ROOMS.add(new Room("LIB-301", "Library Quiet Study", 500, sensorsLec301));
        ROOMS.add(new Room("LIB-302", "Library Quiet Study", 200, new ArrayList<>()));

        // Initialize sensor readings
        READINGS.put("Temp-001", new ArrayList<>());
        READINGS.get("Temp-001").add(new SensorReading(15.0));
        READINGS.get("Temp-001").add(new SensorReading(30.0));
    }
}
