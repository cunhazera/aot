package com.cunha;

import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import org.eclipse.microprofile.rest.client.inject.RestClient;

@ApplicationScoped
public class AppStartup {

    @Inject SerializationRegistry serializationRegistry;
    @Inject BookSearchIndex bookSearchIndex;
    @Inject BookAnalyticsEngine bookAnalyticsEngine;
    @Inject BookEventLog bookEventLog;
    @Inject AuditService auditService;
    @Inject MapperFactory mapperFactory;

    @Inject @RestClient OpenLibraryClient openLibraryClient;
    @Inject @RestClient GoogleBooksClient googleBooksClient;
    @Inject @RestClient IsbnDbClient isbnDbClient;
    @Inject @RestClient WorldCatClient worldCatClient;
    @Inject @RestClient GoodreadsClient goodreadsClient;

    void onStart(@Observes StartupEvent event) {
        auditService.record("APP_STARTED", "system", null);
        bookEventLog.append("APP_READY", null, serializationRegistry.all().keySet());
    }
}
