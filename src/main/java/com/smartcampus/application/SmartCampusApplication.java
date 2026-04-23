package com.smartcampus.application;

import javax.ws.rs.ApplicationPath;
import javax.ws.rs.core.Application;

/*
 * Main JAX-RS application configuration class for the Smart Campus REST API.
 * Defines the base URI path for all REST endpoints.
 */
@ApplicationPath("/api/v1")
public class SmartCampusApplication extends Application {

}
