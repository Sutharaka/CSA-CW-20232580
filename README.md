# 🏫 Smart Campus Sensor & Room Management API

**Module:** 5COSC022W – Client-Server Architectures  
**Student:** W. R. Sutharaka Fernando  
**IIT ID:** 20232580 / **UoW ID:** w2120487  
**Submission Date:** 24th April 2026

---

## 📋 Overview

This project implements a RESTful API for the University's **Smart Campus** initiative, built using **JAX-RS (Jersey)** and an embedded **Grizzly HTTP server**. The API manages campus Rooms and their associated Sensors, including historical Sensor Readings. All data is stored in-memory using `ConcurrentHashMap` and `CopyOnWriteArrayList` — no database is used.

### API Base URL

```
http://localhost:8080/api/v1
```

### Resource Hierarchy

```
/api/v1
├── /rooms
│   ├── GET    /             → List all rooms
│   ├── POST   /             → Create a new room
│   ├── GET    /{roomId}     → Get room by ID
│   └── DELETE /{roomId}     → Delete room (blocked if sensors are assigned)
│
├── /sensors
│   ├── GET    /             → List all sensors (optional ?type= filter)
│   ├── POST   /             → Register a new sensor (validates roomId)
│   └── /{sensorId}/readings
│       ├── GET  /           → Get all readings for a sensor
│       └── POST /           → Add a new reading (updates sensor's currentValue)
│
└── GET /                    → Discovery endpoint (API metadata + resource links)
```

---

## 🛠️ Tech Stack

| Component      | Technology                                              |
| -------------- | ------------------------------------------------------- |
| Language       | Java 11+                                                |
| REST Framework | JAX-RS via Jersey 3.x                                   |
| HTTP Server    | Eclipse Grizzly (embedded)                              |
| JSON Binding   | Jackson (via Jersey Media Jackson)                      |
| Build Tool     | Apache Maven                                            |
| Data Store     | In-memory (`ConcurrentHashMap`, `CopyOnWriteArrayList`) |

---

## 🚀 Build & Run Instructions

### Prerequisites

- Java 11 or higher installed
- Apache Maven 3.6+ installed
- Git installed

### Step 1 — Clone the Repository

```bash
git clone https://github.com/Sutharaka/CSA-CW-20232580.git
cd CSA-CW-20232580
```

### Step 2 — Build the Project

```bash
mvn clean package
```

This compiles the project and packages it as a runnable JAR in the `target/` directory.

### Step 3 — Run the Server

```bash
java -jar target/smart-campus-api-1.0-SNAPSHOT.jar
```

The server starts on **http://localhost:8080/smartcampusapi/**. You should see output like:

```
Jersey app started at http://localhost:8080/api/v1
Press ENTER to stop it...
```

### Step 4 — Verify the Server

Open your browser or run:

```bash
curl http://localhost:8080/smartcampusapi//api/v1
```

You should receive the discovery JSON response.

---

## 🔁 Sample `curl` Commands

### 1. Discovery Endpoint — GET /api/v1

```bash
curl -X GET http://localhost:8080/api/v1 \
  -H "Accept: application/json"
```

**Expected Response (200 OK):**

```json
{
  "version": "1.0",
  "description": "Smart Campus Sensor & Room Management API",
  "contact": "admin@smartcampus.ac.uk",
  "resources": {
    "rooms": "/api/v1/rooms",
    "sensors": "/api/v1/sensors"
  }
}
```

---

### 2. Create a Room — POST /api/v1/rooms

```bash
curl -X POST http://localhost:8080/api/v1/rooms \
  -H "Content-Type: application/json" \
  -d '{
    "id": "LIB-301",
    "name": "Library Quiet Study",
    "capacity": 40
  }'
```

**Expected Response (201 Created):**

```json
{
  "id": "LIB-301",
  "name": "Library Quiet Study",
  "capacity": 40,
  "sensorIds": []
}
```

---

### 3. Register a Sensor — POST /api/v1/sensors

```bash
curl -X POST http://localhost:8080/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{
    "id": "TEMP-001",
    "type": "Temperature",
    "status": "ACTIVE",
    "currentValue": 22.5,
    "roomId": "LIB-301"
  }'
```

**Expected Response (201 Created):**

```json
{
  "id": "TEMP-001",
  "type": "Temperature",
  "status": "ACTIVE",
  "currentValue": 22.5,
  "roomId": "LIB-301"
}
```

---

### 4. Filter Sensors by Type — GET /api/v1/sensors?type=Temperature

```bash
curl -X GET "http://localhost:8080/api/v1/sensors?type=Temperature" \
  -H "Accept: application/json"
```

**Expected Response (200 OK):**

```json
[
  {
    "id": "TEMP-001",
    "type": "Temperature",
    "status": "ACTIVE",
    "currentValue": 22.5,
    "roomId": "LIB-301"
  }
]
```

---

### 5. Add a Sensor Reading — POST /api/v1/sensors/{sensorId}/readings

```bash
curl -X POST http://localhost:8080/api/v1/sensors/TEMP-001/readings \
  -H "Content-Type: application/json" \
  -d '{
    "value": 24.3
  }'
```

**Expected Response (201 Created):**

```json
{
  "id": "a3f9b2c1-...",
  "timestamp": 1745400000000,
  "value": 24.3
}
```

> **Note:** This also updates the `currentValue` on `TEMP-001` to `24.3`.

---

### 6. Attempt to Delete a Room with Active Sensors — DELETE /api/v1/rooms/{roomId}

```bash
curl -X DELETE http://localhost:8080/api/v1/rooms/LIB-301
```

**Expected Response (409 Conflict):**

```json
{
  "error": "RoomNotEmpty",
  "message": "Room LIB-301 cannot be deleted because it still has sensors assigned to it.",
  "status": 409
}
```

---

### 7. Register a Sensor with a Non-Existent Room — POST /api/v1/sensors

```bash
curl -X POST http://localhost:8080/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{
    "id": "CO2-999",
    "type": "CO2",
    "status": "ACTIVE",
    "currentValue": 400.0,
    "roomId": "GHOST-999"
  }'
```

**Expected Response (422 Unprocessable Entity):**

```json
{
  "error": "LinkedResourceNotFound",
  "message": "The specified roomId 'GHOST-999' does not exist.",
  "status": 422
}
```

---

## 📁 Project Structure

```
smart-campus-api/
├── src/
│   └── main/
│       └── java/
│           └── com/smartcampus/
│               ├── Main.java                         ← Grizzly server bootstrap
│               ├── SmartCampusApplication.java       ← @ApplicationPath("/api/v1")
│               ├── model/
│               │   ├── Room.java
│               │   ├── Sensor.java
│               │   └── SensorReading.java
│               ├── data/
│               │   └── MockDatabase.java             ← In-memory data store
│               ├── resource/
│               │   ├── DiscoveryResource.java        ← GET /api/v1
│               │   ├── SensorRoomResource.java       ← /api/v1/rooms
│               │   ├── SensorResource.java           ← /api/v1/sensors
│               │   └── SensorReadingResource.java    ← /api/v1/sensors/{id}/readings
│               ├── exception/
│               │   ├── RoomNotEmptyException.java
│               │   ├── LinkedResourceNotFoundException.java
│               │   ├── SensorUnavailableException.java
│               │   └── mapper/
│               │       ├── RoomNotEmptyExceptionMapper.java
│               │       ├── LinkedResourceNotFoundExceptionMapper.java
│               │       ├── SensorUnavailableExceptionMapper.java
│               │       └── GlobalExceptionMapper.java
│               └── filter/
│                   └── LoggingFilter.java            ← Request & response logging
├── pom.xml
└── README.md
```

---

## 📝 Conceptual Report

### Part 1 — Service Architecture & Setup

#### 1.1 JAX-RS Resource Lifecycle & Concurrency

JAX-RS, by default, is per-request, with each request to a resource class starting a new instance of that resource class and the instance being destroyed after the response has been produced. As a result, instance-level fields in a resource class are recreated per request, and cannot store shared state across requests.

Under this per-request model, SensorRoomResource, SensorResource, and SensorReadingResource are used in this implementation. In order to allow persistence of data between requests, a shared in-memory data store is used in the form of a static MockDatabase class. The collections that are identified with the help of the static keyword in the MockDatabase.java are on the level of the classes and as such are shared between all the resource instances.
All resource classes control these shared collections by the generic BaseDAO abstraction, instantiated with references to the underlying lists (e.g., new BaseDAO(MockDatabase).ROOMS)). As Java does not copy, but passes the object references, all instances of resources are based on the identical underlying data structures.

Nevertheless, this practice creates possible race conditions since neither ArrayList nor HashMap are thread safe. Parallel changes, like many requests making multiple invocations of ROOMS.add() in parallel, can corrupt the data. This problem can be solved by substituting these constructions with thread-safe equivalents like CopyOnWriteArrayList and ConcurrentHashMap, which are safe to operate with in a concurrent manner and do not need to explicitly synchronize their operations.

---

#### 1.2 HATEOAS and the Discovery Endpoint

Level 3 the top level of the Richardson REST Maturity Model is the inclusion of hypermedia controls as defined by HATEOAS (Hypermedia as the Engine of Application State). This strategy inserts navigational links into API responses, so clients can dynamically find out what resources are available, instead of using hard-coded URLs or external documentation.

Under this implementation, the discovery endpoint (GET /api/v1) will give a map of the available resources, which will essentially advertise the API structure. This design has several benefits to client developers. First, clients do not have to build or memorize endpoint URLs but may follow response links. Secondly, a modification in server-side URLs does not violate clients that are based on hypermedia navigation. Thirdly, API is self-descriptive and explorable at run time, minimizing the chances of inconsistency between implementation and documentation.

Conversely, fixed documentation (e.g. PDF specifications) can get out of date as the API changes. HATEOAS is such that the API is the source of up-to-date information about navigation.

---

### Part 2 — Room Management

#### 2.1 Full Objects vs. IDs in List Responses

In this implementation, the endpoint GET /api/v1/rooms will send entire Room objects, including the id, name, capacity and sensorId associated with the room. This design option gives a compromise between efficiency and usability.

Sending back resource identifiers only would save network bandwidth as they would represent smaller initial payloads. Nonetheless, it would mean that the client would have to make other requests (GET /api/v1/rooms/ {id}) to obtain details about each room. This results in the famous N+1 request problem, with N new requests required to access N resources, with a high latency and server load.

On the other hand, sending full objects will grow the size of the payload of a single response at the cost of not having a series of round trips. In common use scenarios like providing a dashboard to the campus management to show room information, this solution is more effective and feasible.

---

#### 2.2 DELETE Idempotency

The idempotency principle, as described in the HTTP standards (RFC 9110), is followed in the DELETE operation used in this implementation. A given operation is idempotent when multiple executions of an operation result in the same end state of the server.
On a delete request issued on a room:

    •	First request (room exists, has no active sensors): Room has been removed successfully out ofMockDatabase.ROOMS, and a 200 OK reply will be sent.
    •	Further requests (room no longer exists): The system responds with a 404 Not Found message.

The server state is the same regardless of the response codes, i.e. the room is gone when all requests are made and therefore meets the idempotency requirement.

Also, the implementation imposes a safety limitation which does not allow deletion of rooms with running sensors. In this scenario, a RoomNotEmptyException is raised which leads to an HTTP 409 Conflict response. This guarantees referential integrity as well as eliminating orphaned data.

---

### Part 3 — Sensor Operations & Linking

#### 3.1 @Consumes and Media Type Enforcement

The @Consumes(MediaType.The annotation of APPLICATION_JSON) indicates that the POST /api/v1/sensors endpoint will only accept requests with the Content-Type of application/json. When a client sends data in an unsupported format, e.g., in text/plain or application/xml, the JAX-RS runtime will automatically send back the request in the content negotiation stage.

When this happens, the framework will send an HTTP 415 Unsupported Media Type response without the resource method being invoked. Such action will make sure that only valid and expected input formats will be processed, and a strict and reliable contract may exist between the client and the server.

Moreover, the message body reader of Jackson deserializes the JSON payloads into Java objects in a type-safe manner. In the present implementation, however, an exception handler implemented globally unintentionally takes precedence and sends out an HTTP 500 Internal Server Error rather than a 415 response as intended. This implies that exception handling should be refined to maintain standard HTTP semantics.

---

#### 3.2 Query Parameters vs. Path Segments for Filtering

This implementation uses filtering through query parameters (i.e., GET /api/v1/sensors?type=CO2), the desirable choice in RESTful design. A different design with path parameters (e.g., /api/v1/sensors/type/CO2) cannot be used.

Path parameters are supposed to be used in distinguishing resources or sub-resources. The URL /sensors/type/CO2 suggests that there is a specific resource, which is not the case here. Instead, filtering is a dynamic perception of a collection, instead of something distinct.

The query parameters are semantically appropriate to state optional filters and are scalable due to the ability to state multiple conditions (e.g.,?type=CO2&status=ACTIVE). They also can be combined with caching mechanisms, and they also make it clear that the outcome is a subset of a collection filtered, as opposed to a fixed resource.

---

### Part 4 — Deep Nesting with Sub-Resources

#### 4.1 The Sub-Resource Locator Pattern

Sub-Resource Locator pattern enhances maintainability and modularity by assigning the responsibility of nested resources to distinct classes. In this implementation, SensorResource forwards reading related operations to SensorReadingResource.

This technique follows the Single Responsibility Principle according to which a class is dedicated to a certain domain: SensorResource handles sensor operations, and SensorReadingResource handles sensor readings. Such a segregation eases the complexity and increases the readability of the code.
In the absence of such a pattern, one class would have to handle many endpoints, leading to a monolithic so-called God class that is hard to maintain and test. Context propagation is also supported by the locator pattern; e.g., the sensorId is authenticated on a single occasion and transmitted to the sub-resource, which does not involve repeated authentication.

In general, this design enhances scalability, testability, and readability; hence it is highly suitable to large and changing APIs.

---

### Part 5 — Error Handling, Exception Mapping & Logging

#### 5.1 HTTP 422 vs. HTTP 404 for Missing References

The use of HTTP 422 Unprocessable Entity is more semantically correct than 404 Not Found when a request is syntactically well formed but lacks logical validation. Here, a client makes a valid JSON request containing a roomId that is nonexistent.

Any 404 Not Found response would falsely imply that the endpoint is invalid. Conversely, 422 correctly means that the server is aware of the request but cannot handle the request because of a semantic error in the data.

This difference gives the client a better idea of what is wrong and not the endpoint itself.

---

#### 5.2 Security Risks of Exposing Stack Traces

The externalization of inner Java stack traces to outside customers is dangerous in terms of security. These traces can indicate:

    •	Technology specifics: Explicit libraries and versions, so the attackers can determine the known vulnerabilities.
    •	Internal file paths: Directory structures, deployment configurations, which can be used in further attacks.

To address these risks, the GlobalExceptionMapper sends out a generic 500 Internal Server Error response but internally logs detailed error data. This keeps the security intact with the developers retaining diagnostic ability.

---

#### 5.3 JAX-RS Filters for Cross-Cutting Concerns

Logging with JAX-RS filters is beneficial in that it concentrates cross-cutting concerns. The LoggingFilter, a ContainerRequestFilter and ContainerResponseFilter, logs all requests and responses (without altering individual resource classes).

Logging statements in every method would break the DRY (Don't Repeat Yourself) principle and would add overhead to maintenance. It can also be subject to inconsistencies, with developers not logging in to new endpoints.

In comparison, filters provide uniform and comprehensive application-wide logging. They also make subsequent improvements, like adding structured logging schemes or correlation identifiers, simpler, in that only a single point needs to be altered. This is in line with Aspect-Oriented Programming (AOP) principles and enhances the overall system maintainability.

---
