package com.assignment3.prim;

import com.assignment3.prim.algo.Prim;
import com.assignment3.prim.algo.Prim.EdgeTriple;
import com.assignment3.prim.io.IOUtils;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.*;

import java.util.*;

public class RunPrim {
    private static void usage() {
        System.err.println("Usage: --input path --output path");
    }

    public static void main(String[] args) throws Exception {
        String in = null, out = null;
        for (int i = 0; i < args.length; i++) {
            if ("--input".equals(args[i]) && i + 1 < args.length) in = args[++i];
            else if ("--output".equals(args[i]) && i + 1 < args.length) out = args[++i];
        }
        if (in == null || out == null) {
            usage();
            System.exit(1);
        }

        JsonNode root = IOUtils.readInput(in);
        JsonNode graphs = root.get("graphs");
        if (graphs == null || !graphs.isArray())
            throw new IllegalArgumentException("Invalid input: expected array 'graphs'");

        ArrayNode results = JsonNodeFactory.instance.arrayNode();

        for (JsonNode g : graphs) {
            int id = g.get("id").asInt();
            var nodes = IOUtils.readNodes(g.get("nodes"));
            var edgesRaw = IOUtils.readEdges(g.get("edges"));
            var idx = IOUtils.indexOf(nodes);

            List<EdgeTriple> triples = new ArrayList<>();
            for (var e : edgesRaw) {
                int u = idx.get((String) e.get("from"));
                int v = idx.get((String) e.get("to"));
                int w = (Integer) e.get("weight");
                triples.add(new EdgeTriple(u, v, w));
            }

            var res = Prim.compute(nodes, triples);

            ObjectNode one = JsonNodeFactory.instance.objectNode();
            one.put("graph_id", id);

            ObjectNode stats = JsonNodeFactory.instance.objectNode();
            stats.put("vertices", nodes.size());
            stats.put("edges", triples.size());
            one.set("input_stats", stats);

            ObjectNode p = JsonNodeFactory.instance.objectNode();
            ArrayNode mst = JsonNodeFactory.instance.arrayNode();
            for (var ne : res.mstEdges) {
                ObjectNode e = JsonNodeFactory.instance.objectNode();
                e.put("from", ne.from);
                e.put("to", ne.to);
                e.put("weight", ne.weight);
                mst.add(e);
            }
            p.set("mst_edges", mst);
            p.put("total_cost", res.totalCost);
            p.put("operations_count", res.operationsTotal);
            p.put("execution_time_ms", res.execTimeMs);

            one.set("prim", p);

            ObjectNode dbg = JsonNodeFactory.instance.objectNode();
            for (var en : res.debugOps.entrySet()) dbg.put(en.getKey(), en.getValue());
            one.set("debug_ops", dbg);

            results.add(one);
        }

        IOUtils.writeOutput(out, results);
        System.out.println("Saved: " + out);
    }
}

