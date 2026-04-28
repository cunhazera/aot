package com.cunha;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import java.util.Map;

@RegisterRestClient(configKey = "isbn-db")
@Path("/book")
public interface IsbnDbClient {

    @GET
    @Path("/{isbn}")
    @Produces(MediaType.APPLICATION_JSON)
    Map<String, Object> getBook(@PathParam("isbn") String isbn,
                                @HeaderParam("Authorization") String apiKey);
}
