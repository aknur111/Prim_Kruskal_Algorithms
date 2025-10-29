package com.assignment3.prim.algo;

import java.util.*;

public class Prim {
    public static class EdgeTriple {
        public final int u, v, w;
        public EdgeTriple(int u, int v, int w) {
            this.u = u;
            this.v = v;
            this.w = w;
        }
    }

    public static class NamedEdge {
        public final String from, to;
        public final int weight;
        public NamedEdge(String f, String t, int w) {
            from = f;
            to = t;
            weight = w;
        }
    }

    public static class Result {
        public final List<NamedEdge> mstEdges;
        public final int totalCost;
        public final double execTimeMs;
        public final long operationsTotal;
        public final Map<String, Long> debugOps;

        public Result(List<NamedEdge> e, int c, double ms, long tot, Map<String, Long> dbg) {
            mstEdges = e;
            totalCost = c;
            execTimeMs = ms;
            operationsTotal = tot;
            debugOps = dbg;
        }
    }

    public static Result compute(List<String> nodes, List<EdgeTriple> edges) {
        int n = nodes.size();
        long t0 = System.nanoTime();

        List<List<EdgeTriple>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            adj.add(new ArrayList<>());
        }
        for (EdgeTriple e : edges) {
            adj.get(e.u).add(new EdgeTriple(e.u, e.v, e.w));
            adj.get(e.v).add(new EdgeTriple(e.v, e.u, e.w));
        }

        PriorityQueue<EdgeTriple> pq = new PriorityQueue<>(Comparator.comparingInt(e -> e.w));
        boolean[] inMST = new boolean[n];
        List<EdgeTriple> chosen = new ArrayList<>();
        int totalCost = 0;

        long pqOps = 0;
        long edgeConsidered = 0;

        inMST[0] = true;
        for (EdgeTriple e : adj.get(0)) {
            pq.add(e);
            pqOps++;
        }

        while (!pq.isEmpty() && chosen.size() < n - 1) {
            EdgeTriple e = pq.poll();
            pqOps++;
            edgeConsidered++;

            if (inMST[e.v]) {
                continue;
            }

            inMST[e.v] = true;
            chosen.add(e);
            totalCost += e.w;

            for (EdgeTriple next : adj.get(e.v)) {
                if (!inMST[next.v]) {
                    pq.add(next);
                    pqOps++;
                }
            }
        }

        List<NamedEdge> named = new ArrayList<>();
        for (EdgeTriple e : chosen) {
            if (e.u < e.v) {
                named.add(new NamedEdge(nodes.get(e.u), nodes.get(e.v), e.w));
            } else {
                named.add(new NamedEdge(nodes.get(e.v), nodes.get(e.u), e.w));
            }
        }
        named.sort(Comparator.comparing((NamedEdge ne) -> ne.from).thenComparing(ne -> ne.to));

        long totalOps = pqOps + edgeConsidered;

        double msRaw = (System.nanoTime() - t0) / 1_000_000.0;
        double ms = Math.round(msRaw * 100.0) / 100.0;

        Map<String, Long> dbg = new LinkedHashMap<>();
        dbg.put("priority_queue_operations", pqOps);
        dbg.put("edges_considered", edgeConsidered);
        dbg.put("total", totalOps);

        return new Result(named, totalCost, ms, totalOps, dbg);
    }
}

