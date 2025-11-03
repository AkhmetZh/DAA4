import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

public class DatasetGenerator {

    static class Edge {
        int u, v;
        int w;
        Edge(int u, int v, int w) { this.u = u; this.v = v; this.w = w; }
    }

    public static void main(String[] args) throws IOException {
        Random rnd = new Random();

        generateCategory("small", 3, 6, 10, rnd);
        generateCategory("medium", 3, 10, 20, rnd);
        generateCategory("large", 3, 20, 50, rnd);

        System.out.println("✅ 9 datasets created in ./data/");
    }

    private static void generateCategory(String name, int count, int minN, int maxN, Random rnd) throws IOException {
        for (int i = 1; i <= count; i++) {
            int n = rnd.nextInt(maxN - minN + 1) + minN;
            List<Edge> edges = new ArrayList<>();

            // плотность: small → sparse, large → dense
            double density = name.equals("small") ? 0.3 : name.equals("medium") ? 0.5 : 0.8;
            int possibleEdges = n * (n - 1);
            int eCount = (int)(possibleEdges * density * 0.2); // 20% из возможных

            for (int j = 0; j < eCount; j++) {
                int u = rnd.nextInt(n);
                int v = rnd.nextInt(n);
                if (u == v) continue; // без самопетель
                int w = rnd.nextInt(9) + 1;
                edges.add(new Edge(u, v, w));
            }

            // Добавляем циклы специально для SCC
            if (n > 5) {
                int a = rnd.nextInt(n - 2);
                edges.add(new Edge(a, a + 1, rnd.nextInt(5) + 1));
                edges.add(new Edge(a + 1, a, rnd.nextInt(5) + 1));
            }

            int source = 0;
            String filename = "data/tasks_" + name + i + ".json";
            saveToJson(filename, n, edges, source);
        }
    }

    private static void saveToJson(String filename, int n, List<Edge> edges, int source) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"directed\": true,\n");
        sb.append("  \"n\": ").append(n).append(",\n");
        sb.append("  \"edges\": [\n");
        for (int i = 0; i < edges.size(); i++) {
            Edge e = edges.get(i);
            sb.append("    {\"u\": ").append(e.u)
                    .append(", \"v\": ").append(e.v)
                    .append(", \"w\": ").append(e.w).append("}");
            if (i < edges.size() - 1) sb.append(",");
            sb.append("\n");
        }
        sb.append("  ],\n");
        sb.append("  \"source\": ").append(source).append(",\n");
        sb.append("  \"weight_model\": \"edge\"\n");
        sb.append("}\n");

        try (FileWriter fw = new FileWriter(filename)) {
            fw.write(sb.toString());
        }
    }
}
