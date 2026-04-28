package com.cunha;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class AuditService {

    private static final int MAX = 500;

    @Inject
    ObjectMapper objectMapper;

    private final Deque<ObjectNode> log = new ArrayDeque<>();

    @PostConstruct
    void init() {
        record("AUDIT_INIT", "system", null);
    }

    public void record(String action, String actor, Object subject) {
        ObjectNode entry = objectMapper.createObjectNode();
        entry.put("action", action);
        entry.put("actor", actor);
        entry.put("ts", Instant.now().toString());
        if (subject != null) {
            try { entry.set("subject", objectMapper.valueToTree(subject)); }
            catch (Exception ignored) {}
        }
        synchronized (log) {
            log.addLast(entry);
            if (log.size() > MAX) log.removeFirst();
        }
    }

    public List<String> recent(int n) {
        synchronized (log) {
            return log.stream()
                    .skip(Math.max(0, log.size() - n))
                    .map(ObjectNode::toString)
                    .collect(Collectors.toList());
        }
    }
}
