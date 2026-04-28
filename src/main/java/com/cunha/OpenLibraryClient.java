package com.cunha;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import java.util.Map;

@RegisterRestClient(configKey = "open-library")
@Path("/api")
public interface OpenLibraryClient {

    @GET
    @Path("/books/{isbn}.json")
    @Produces(MediaType.APPLICATION_JSON)
    Map<String, Object> getByIsbn(@PathParam("isbn") String isbn);
}
