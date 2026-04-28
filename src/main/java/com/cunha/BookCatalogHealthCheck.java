package com.cunha;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Liveness;
import org.eclipse.microprofile.health.Readiness;

@Liveness
@Readiness
@ApplicationScoped
public class BookCatalogHealthCheck implements HealthCheck {

    @Inject
    BookService bookService;

    @Override
    public HealthCheckResponse call() {
        int count = bookService.findAll(null, null, null).size();
        return HealthCheckResponse.named("book-catalog")
                .status(count > 0)
                .withData("count", count)
                .build();
    }
}
