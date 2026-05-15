package com.gabriaum.ratelimiter.filter;

import com.gabriaum.ratelimiter.service.RateLimitService;
import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

import java.io.IOException;

@Provider
@Priority(Priorities.AUTHENTICATION)
public class RateRequestFilter implements ContainerRequestFilter {
    @Inject
    RateLimitService service;

    @Override
    public void filter(ContainerRequestContext containerRequestContext) throws IOException {
        String userId = containerRequestContext.getHeaderString("X-API-Key");
        if (!service.isAllowed(userId))
            containerRequestContext.abortWith(
                    Response.status(429)
                            .entity("Too Many Requests"
                            ).build()
            );
    }
}