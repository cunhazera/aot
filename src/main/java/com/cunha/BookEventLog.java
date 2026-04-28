package com.cunha;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class BookEventLog {

    @Inject
    ObjectMapper objectMapper;

    private final List<ObjectNode> events = new ArrayList<>();

    @PostConstruct
    void init() {
        append("SYSTEM_START", null, null);
    }

    public void append(String type, String bookId, Object data) {
        ObjectNode node = objectMapper.createObjectNode();
        node.put("type", type);
        node.put("ts", Instant.now().toString());
        if (bookId != null) node.put("bookId", bookId);
        if (data != null) node.set("data", objectMapper.valueToTree(data));
        synchronized (events) {
            events.add(node);
        }
    }

    public List<String> recent(int n) {
        synchronized (events) {
            int from = Math.max(0, events.size() - n);
            List<String> out = new ArrayList<>();
            for (int i = from; i < events.size(); i++)
                out.add(events.get(i).toString());
            return out;
        }
    }
}
