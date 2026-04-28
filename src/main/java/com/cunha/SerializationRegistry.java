package com.cunha;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.SerializationFeature;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

@ApplicationScoped
public class SerializationRegistry {

    private final Map<String, ObjectMapper> mappers = new LinkedHashMap<>();

    @PostConstruct
    void init() {
        mappers.put("default", new ObjectMapper()
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false));

        mappers.put("pretty", new ObjectMapper()
                .enable(SerializationFeature.INDENT_OUTPUT)
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false));

        mappers.put("snake", new ObjectMapper()
                .setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false));

        mappers.put("non-null", new ObjectMapper()
                .setSerializationInclusion(JsonInclude.Include.NON_NULL)
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false));

        mappers.put("compact", new ObjectMapper()
                .disable(SerializationFeature.INDENT_OUTPUT)
                .setSerializationInclusion(JsonInclude.Include.NON_NULL)
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false));

        mappers.put("api", new ObjectMapper()
                .setPropertyNamingStrategy(PropertyNamingStrategies.LOWER_CAMEL_CASE)
                .setSerializationInclusion(JsonInclude.Include.NON_EMPTY)
                .enable(SerializationFeature.INDENT_OUTPUT)
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
                .configure(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY, true));

        // Force each mapper to resolve its full type registry by serializing a real object
        Book sample = new Book();
        sample.id = 0L;
        sample.title = "warmup";
        sample.author = "warmup";
        sample.year = 2000;
        sample.price = BigDecimal.ZERO;
        sample.rating = 0.0;

        mappers.forEach((name, mapper) -> {
            try {
                String serialized = mapper.writeValueAsString(sample);
                mapper.readValue(serialized, Book.class);
            } catch (Exception ignored) {}
        });
    }

    public ObjectMapper get(String name) {
        return mappers.getOrDefault(name, mappers.get("default"));
    }

    public Map<String, ObjectMapper> all() {
        return mappers;
    }
}
