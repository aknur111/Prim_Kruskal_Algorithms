package com.assignment3.kruskal.algo;

import java.util.*;
import java.util.stream.Collectors;

public class Kruskal {
    public static class EdgeTriple { public final int u,v,w;
        public EdgeTriple(int u,int v,int w){this.u=u;this.v=v;this.w=w;} }
    public static class NamedEdge { public final String from,to; public final int weight;
        public NamedEdge(String f,String t,int w){from=f;to=t;weight=w;} }

    public static class Result {
        public final List<NamedEdge> mstEdges;
        public final int totalCost;
        public final double execTimeMs;
        public final long operationsTotal;
        public final Map<String, Long> debugOps;
        public Result(List<NamedEdge> e,int c,double ms,long tot,Map<String,Long> dbg){
            mstEdges=e; totalCost=c; execTimeMs=ms; operationsTotal=tot; debugOps=dbg;
        }
    }

    private static long approxSortComparisons(int m){
        if(m<=1) return 1;
        return Math.round(m*(Math.log(m)/Math.log(2.0)));
    }

    public static Result compute(List<String> nodes, List<EdgeTriple> edges){
        int n = nodes.size(), m = edges.size();
        long t0 = System.nanoTime();

        List<EdgeTriple> sorted = edges.stream()
                .sorted(Comparator.comparingInt(e -> e.w))
                .collect(Collectors.toList());

        DSU dsu = new DSU(n);
        List<EdgeTriple> chosen = new ArrayList<>();
        int totalCost = 0; long considered = 0;

        for (EdgeTriple e : sorted){
            considered++;
            if (dsu.union(e.u, e.v)){
                chosen.add(e); totalCost += e.w;
                if (chosen.size() == n-1) break;
            }
        }

        List<NamedEdge> named = chosen.stream()
                .map(e -> new NamedEdge(nodes.get(e.u), nodes.get(e.v), e.w))
                .collect(Collectors.toList());

        long approxSort = approxSortComparisons(m);
        long totalOps = approxSort + dsu.opsFind + dsu.opsUnion + considered;

        double msRaw = (System.nanoTime() - t0) / 1_000_000.0;
        double ms = Math.round(msRaw * 100.0) / 100.0;

        Map<String, Long> dbg = new LinkedHashMap<>();
        dbg.put("approx_sort_comparisons", approxSort);
        dbg.put("find_calls", (long) dsu.opsFind);
        dbg.put("union_calls", (long) dsu.opsUnion);
        dbg.put("edges_considered", considered);
        dbg.put("total", totalOps);

        return new Result(named, totalCost, ms, totalOps, dbg);
    }
}
