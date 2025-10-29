package com.assignment3.kruskal;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.*;

import java.io.File;
import java.util.*;

public class GenerateInput {
    private static final ObjectMapper M = new ObjectMapper();
    private static final Random R = new Random();

    public static void main(String[] args) throws Exception {
        int graphs=10, minN=5, maxN=9, minW=1, maxW=20;
        double density=0.35;
        String out="data/generated_input.json";
        for (int i=0;i<args.length;i++){
            switch(args[i]){
                case "--graphs": graphs = Integer.parseInt(args[++i]); break;
                case "--minN": minN = Integer.parseInt(args[++i]); break;
                case "--maxN": maxN = Integer.parseInt(args[++i]); break;
                case "--density": density = Double.parseDouble(args[++i]); break;
                case "--minW": minW = Integer.parseInt(args[++i]); break;
                case "--maxW": maxW = Integer.parseInt(args[++i]); break;
                case "--out": out = args[++i]; break;
            }
        }

        ArrayNode graphsArr = M.createArrayNode();
        for (int gid=1; gid<=graphs; gid++){
            int n = minN + R.nextInt(maxN - minN + 1);
            List<String> nodes = new ArrayList<>();
            for (int i=0;i<n;i++) nodes.add(String.valueOf((char)('A'+i)));

            // Make connected base: random tree
            boolean[][] used = new boolean[n][n];
            List<int[]> edges = new ArrayList<>();
            for (int i=1;i<n;i++){
                int p = R.nextInt(i);
                int w = minW + R.nextInt(maxW - minW + 1);
                used[i][p]=used[p][i]=true;
                edges.add(new int[]{i,p,w});
            }
            // Add extra edges by density
            for (int i=0;i<n;i++){
                for (int j=i+1;j<n;j++){
                    if (used[i][j]) continue;
                    if (R.nextDouble() < density){
                        int w = minW + R.nextInt(maxW - minW + 1);
                        used[i][j]=used[j][i]=true;
                        edges.add(new int[]{i,j,w});
                    }
                }
            }

            ObjectNode g = M.createObjectNode();
            g.put("id", gid);

            ArrayNode nodesJson = M.createArrayNode();
            nodes.forEach(nodesJson::add);
            g.set("nodes", nodesJson);

            ArrayNode edgesJson = M.createArrayNode();
            for (int[] e : edges){
                ObjectNode en = M.createObjectNode();
                en.put("from", nodes.get(e[0]));
                en.put("to", nodes.get(e[1]));
                en.put("weight", e[2]);
                edgesJson.add(en);
            }
            g.set("edges", edgesJson);
            graphsArr.add(g);
        }

        ObjectNode root = M.createObjectNode();
        root.set("graphs", graphsArr);
        M.writerWithDefaultPrettyPrinter().writeValue(new File(out), root);
        System.out.println("Generated: " + out);
    }
}
