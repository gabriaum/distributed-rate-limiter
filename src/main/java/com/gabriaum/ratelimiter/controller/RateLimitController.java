package com.gabriaum.ratelimiter.controller;

import com.gabriaum.ratelimiter.RateLimit;
import com.gabriaum.ratelimiter.service.RateLimitService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/resource")
public class RateLimitController {
    @Inject
    RateLimitService service;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response onResource(@HeaderParam("X-API-Key") String apiKey) {
        RateLimit rateLimit = service.getRateLimit(apiKey);
        if (rateLimit == null)
            return Response.status(Response.Status.NOT_FOUND).build();

        return Response.ok(rateLimit).build();
    }

    @GET
    @Path("/limited")
    public Response onLimitedResource(@HeaderParam("X-API-Key") String apiKey) {
        return service.isAllowed(apiKey) ?
                Response.ok().build() :
                Response.status(429).build();
    }
}