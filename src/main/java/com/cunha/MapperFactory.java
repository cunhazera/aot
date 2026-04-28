package com.cunha;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.SerializationFeature;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class MapperFactory {

    private final List<ObjectMapper> pool = new ArrayList<>();

    @PostConstruct
    void init() {
        for (int i = 0; i < 40; i++) {
            ObjectMapper m = new ObjectMapper();
            if (i % 2 == 0) m.enable(SerializationFeature.INDENT_OUTPUT);
            if (i % 3 == 0) m.setSerializationInclusion(JsonInclude.Include.NON_NULL);
            if (i % 5 == 0) m.setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE);
            if (i % 7 == 0) m.configure(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY, true);
            if (i % 4 == 0) m.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
            if (i % 6 == 0) m.setSerializationInclusion(JsonInclude.Include.NON_EMPTY);

            try {
                // force the mapper to load its full type resolution and serializer cache
                String json = m.writeValueAsString(Map.of("index", i, "label", "warmup-" + i));
                m.readValue(json, Map.class);
            } catch (Exception ignored) {}

            pool.add(m);
        }
    }

    public ObjectMapper get(int index) {
        return pool.get(index % pool.size());
    }
}
