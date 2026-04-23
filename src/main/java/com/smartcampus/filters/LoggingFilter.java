package com.smartcampus.filters;

import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.container.ContainerResponseFilter;
import javax.ws.rs.ext.Provider;
import java.io.IOException;
import java.util.logging.Logger;

/*
 * Logging filter for monitoring incoming HTTP requests and outgoing HTTP
 * responses. This filter helps track API activity for debugging, auditing, and
 * system monitoring purposes.
 */
@Provider
public class LoggingFilter
        implements ContainerRequestFilter, ContainerResponseFilter {

    // Logger instance for writing request/response logs
    private static final Logger logger
            = Logger.getLogger(LoggingFilter.class.getName());

    /*
     * Executes before the request reaches the resource method. Logs request
     * method and requested URI.
     */
    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {

        logger.info("--- Incoming Request ---");
        logger.info("Method: " + requestContext.getMethod());
        logger.info("URI: " + requestContext.getUriInfo().getAbsolutePath());
    }

    /*
     * Executes after the resource method is processed. Logs response status
     * code.
     */
    @Override
    public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext) throws IOException {

        logger.info("--- Outgoing Response ---");
        logger.info("Status: " + responseContext.getStatus());
    }
}
