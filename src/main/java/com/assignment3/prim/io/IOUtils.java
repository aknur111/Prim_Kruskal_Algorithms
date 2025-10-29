package com.assignment3.prim.io;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.*;
import java.io.File;
import java.io.IOException;
import java.util.*;

public class IOUtils {
    private static final ObjectMapper M = new ObjectMapper();

    public static JsonNode readInput(String path) throws IOException {
        return M.readTree(new File(path));
    }

    public static void writeOutput(String path, ArrayNode results) throws IOException {
        ObjectNode root = M.createObjectNode();
        root.set("results", results);
        M.writerWithDefaultPrettyPrinter().writeValue(new File(path), root);
    }

    public static List<String> readNodes(JsonNode arr) {
        List<String> out = new ArrayList<>();
        for (JsonNode n : arr) out.add(n.asText());
        return out;
    }

    public static List<Map<String, Object>> readEdges(JsonNode arr) {
        List<Map<String, Object>> out = new ArrayList<>();
        for (JsonNode e : arr) {
            Map<String, Object> m = new HashMap<>();
            m.put("from", e.get("from").asText());
            m.put("to", e.get("to").asText());
            m.put("weight", e.get("weight").asInt());
            out.add(m);
        }
        return out;
    }

    public static Map<String, Integer> indexOf(List<String> nodes) {
        Map<String, Integer> idx = new HashMap<>();
        for (int i = 0; i < nodes.size(); i++) idx.put(nodes.get(i), i);
        return idx;
    }
}

