package com.cunha;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import java.util.Map;

@RegisterRestClient(configKey = "world-cat")
@Path("/webservices/catalog")
public interface WorldCatClient {

    @GET
    @Path("/content/{oclcNumber}")
    @Produces(MediaType.APPLICATION_JSON)
    Map<String, Object> getRecord(@PathParam("oclcNumber") String oclcNumber);
}
