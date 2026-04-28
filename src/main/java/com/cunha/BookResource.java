package com.cunha;

import io.smallrye.common.annotation.RunOnVirtualThread;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.Map;

@Path("/books")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RunOnVirtualThread
public class BookResource {

    @Inject BookService bookService;
    @Inject BookSearchIndex searchIndex;
    @Inject BookAnalyticsEngine analyticsEngine;
    @Inject AuditService auditService;
    @Inject BookEventLog eventLog;

    @GET
    public List<Book> list(@QueryParam("author") String author,
                           @QueryParam("genre") String genre,
                           @QueryParam("year") Integer year) {
        return bookService.findAll(author, genre, year);
    }

    @GET
    @Path("/{id}")
    public Book get(@PathParam("id") Long id) {
        Book book = bookService.findById(id);
        auditService.record("READ", "api", Map.of("id", id));
        return book;
    }

    @POST
    public Response create(@Valid Book book) {
        Book created = bookService.create(book);
        auditService.record("CREATE", "api", Map.of("id", created.id, "title", created.title));
        eventLog.append("BOOK_CREATED", String.valueOf(created.id), created);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @PUT
    @Path("/{id}")
    public Book update(@PathParam("id") Long id, @Valid Book book) {
        Book updated = bookService.update(id, book);
        auditService.record("UPDATE", "api", Map.of("id", id));
        return updated;
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        bookService.delete(id);
        auditService.record("DELETE", "api", Map.of("id", id));
        return Response.noContent().build();
    }

    @GET
    @Path("/stats")
    public BookStats stats() {
        return bookService.stats();
    }

    @GET
    @Path("/search")
    public List<Book> search(@QueryParam("q") String query) {
        List<Long> ids = searchIndex.search(query);
        return ids.stream().map(bookService::findById).toList();
    }

    @GET
    @Path("/analytics")
    public Map<String, Object> analytics() {
        return analyticsEngine.summary();
    }

    @GET
    @Path("/audit")
    public List<String> audit(@QueryParam("n") @DefaultValue("20") int n) {
        return auditService.recent(n);
    }

    @GET
    @Path("/export")
    @Produces(MediaType.TEXT_PLAIN)
    public String export() {
        return bookService.exportAsJson(bookService.findAll(null, null, null));
    }

    @POST
    @Path("/import")
    @Consumes(MediaType.TEXT_PLAIN)
    public Response importBooks(String json) {
        List<Book> imported = bookService.importFromJson(json);
        return Response.status(Response.Status.CREATED).entity(imported).build();
    }
}
