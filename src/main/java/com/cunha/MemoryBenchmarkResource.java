package com.cunha;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.smallrye.common.annotation.RunOnVirtualThread;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.util.ArrayList;
import java.util.List;

@Path("/bench")
@Produces(MediaType.APPLICATION_JSON)
@RunOnVirtualThread
public class MemoryBenchmarkResource {

    // 4 bytes data — header dominates (worst case for standard headers)
    static class IntBox {
        int value;
        IntBox(int v) { this.value = v; }
    }

    // 8 bytes data — still heavily header-dominated
    static class Point {
        float x, y;
        Point(float x, float y) { this.x = x; this.y = y; }
    }

    // 12 bytes data — tree node, header is ~57% of total size without compact
    static class TreeNode {
        int value;
        TreeNode left, right;
        TreeNode(int v) { this.value = v; }
    }

    // 8 bytes data — event with timestamp and code, typical telemetry shape
    static class Event {
        long timestamp;
        Event(long ts) { this.timestamp = ts; }
    }

    // Static store — keeps objects alive across requests so GC can't collect them
    private static final List<Object> LIVE_OBJECTS = new ArrayList<>();

    @Inject
    ObjectMapper objectMapper;

    @GET
    @Path("/intbox")
    public ObjectNode intBoxes(@QueryParam("count") int count) {
        final int n = count <= 0 ? 1_000_000 : count;
        return measure("IntBox (4 bytes data)", n, () -> {
            List<IntBox> list = new ArrayList<>(n);
            for (int i = 0; i < n; i++) list.add(new IntBox(i));
            return list;
        });
    }

    @GET
    @Path("/points")
    public ObjectNode points(@QueryParam("count") int count) {
        final int n = count <= 0 ? 1_000_000 : count;
        return measure("Point (8 bytes data)", n, () -> {
            List<Point> list = new ArrayList<>(n);
            for (int i = 0; i < n; i++) list.add(new Point(i * 0.1f, i * 0.2f));
            return list;
        });
    }

    @GET
    @Path("/events")
    public ObjectNode events(@QueryParam("count") int count) {
        final int n = count <= 0 ? 1_000_000 : count;
        return measure("Event (8 bytes data)", n, () -> {
            List<Event> list = new ArrayList<>(n);
            for (int i = 0; i < n; i++) list.add(new Event(System.nanoTime() + i));
            return list;
        });
    }

    @GET
    @Path("/tree")
    public ObjectNode tree(@QueryParam("depth") int depth) {
        if (depth <= 0) depth = 22; // 2^22 - 1 = ~4M nodes
        Runtime rt = Runtime.getRuntime();
        rt.gc();
        long before = rt.totalMemory() - rt.freeMemory();

        TreeNode root = buildTree(depth);
        int nodeCount = (int) Math.pow(2, depth) - 1;

        long after = rt.totalMemory() - rt.freeMemory();
        long usedBytes = after - before;

        ObjectNode result = objectMapper.createObjectNode();
        result.put("type", "TreeNode (12 bytes data)");
        result.put("nodes", nodeCount);
        result.put("heapUsedMB", String.format("%.2f", usedBytes / 1024.0 / 1024.0));
        result.put("bytesPerNode", usedBytes / nodeCount);
        result.put("compactHeadersEnabled", isCompactHeadersEnabled());

        // keep root alive until measurement is done
        root.value = root.value;
        return result;
    }

    @GET
    @Path("/fill")
    public ObjectNode fill(@QueryParam("count") int count) {
        if (count <= 0) count = 500_000;
        LIVE_OBJECTS.clear();
        System.gc();

        final int n = count;
        for (int i = 0; i < n; i++) LIVE_OBJECTS.add(new Point(i * 0.1f, i * 0.2f));
        for (int i = 0; i < n; i++) LIVE_OBJECTS.add(new Event(System.nanoTime() + i));
        for (int i = 0; i < n; i++) LIVE_OBJECTS.add(new IntBox(i));

        ObjectNode result = objectMapper.createObjectNode();
        result.put("liveObjects", LIVE_OBJECTS.size());
        result.put("compactHeadersEnabled", isCompactHeadersEnabled());
        return result;
    }

    @GET
    @Path("/clear")
    public ObjectNode clear() {
        LIVE_OBJECTS.clear();
        System.gc();
        ObjectNode result = objectMapper.createObjectNode();
        result.put("cleared", true);
        return result;
    }

    @GET
    @Path("/memory")
    public ObjectNode heapStats() {
        MemoryMXBean mem = ManagementFactory.getMemoryMXBean();
        ObjectNode result = objectMapper.createObjectNode();
        result.put("heapUsedMB",      String.format("%.2f", mem.getHeapMemoryUsage().getUsed()      / 1024.0 / 1024.0));
        result.put("heapCommittedMB", String.format("%.2f", mem.getHeapMemoryUsage().getCommitted() / 1024.0 / 1024.0));
        result.put("heapMaxMB",       String.format("%.2f", mem.getHeapMemoryUsage().getMax()       / 1024.0 / 1024.0));
        result.put("compactHeadersEnabled", isCompactHeadersEnabled());
        return result;
    }

    private ObjectNode measure(String type, int count, java.util.function.Supplier<List<?>> allocator) {
        Runtime rt = Runtime.getRuntime();
        rt.gc();
        long before = rt.totalMemory() - rt.freeMemory();

        List<?> list = allocator.get();

        long after = rt.totalMemory() - rt.freeMemory();
        long usedBytes = after - before;

        ObjectNode result = objectMapper.createObjectNode();
        result.put("type", type);
        result.put("objects", count);
        result.put("heapUsedMB", String.format("%.2f", usedBytes / 1024.0 / 1024.0));
        result.put("bytesPerObject", usedBytes / count);
        result.put("compactHeadersEnabled", isCompactHeadersEnabled());

        list.clear();
        return result;
    }

    private TreeNode buildTree(int depth) {
        if (depth == 0) return null;
        TreeNode node = new TreeNode(depth);
        node.left  = buildTree(depth - 1);
        node.right = buildTree(depth - 1);
        return node;
    }

    private boolean isCompactHeadersEnabled() {
        return ManagementFactory.getRuntimeMXBean()
                .getInputArguments()
                .contains("-XX:+UseCompactObjectHeaders");
    }
}
