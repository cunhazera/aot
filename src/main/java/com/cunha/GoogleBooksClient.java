package com.cunha;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import java.util.Map;

@RegisterRestClient(configKey = "google-books")
@Path("/books/v1")
public interface GoogleBooksClient {

    @GET
    @Path("/volumes")
    @Produces(MediaType.APPLICATION_JSON)
    Map<String, Object> search(@QueryParam("q") String query);
}
