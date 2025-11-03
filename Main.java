import java.io.*;
import java.util.*;
import java.util.regex.*;

public class Main {
    public static void main(String[] args) throws Exception {
        String[] files = {
                "data/tasks_small1.json", "data/tasks_small2.json", "data/tasks_small3.json",
                "data/tasks_medium1.json", "data/tasks_medium2.json", "data/tasks_medium3.json",
                "data/tasks_large1.json", "data/tasks_large2.json", "data/tasks_large3.json"
        };

        new File("output").mkdirs();
        FileWriter fw = new FileWriter("output/results.txt", false); // перезаписываем
        fw.write("=== Smart City Scheduling Results ===\n\n");

        for (String file : files) {
            System.out.println("\n-- Processing " + file + " --");
            fw.write("-- " + file + " --\n");

            Graph g = loadGraphFromJson(file);
            Metrics m = new Metrics();
            m.startTimer();

            SCCTarjan scc = new SCCTarjan(g, m);
            var comps = scc.run();
            fw.write("SCC count: " + comps.size() + "\n");

            Map<String, List<String>> dag = new HashMap<>();
            for (int i = 0; i < comps.size(); i++) dag.put("C" + i, new ArrayList<>());
            for (int i = 0; i < comps.size(); i++) {
                for (String u : comps.get(i)) {
                    for (Graph.Edge e : g.neighbors(u)) {
                        int j = findComponent(e.to, comps);
                        if (i != j && !dag.get("C" + i).contains("C" + j))
                            dag.get("C" + i).add("C" + j);
                    }
                }
            }

            var order = TopologicalSort.kahn(dag, m);
            fw.write("Topo order: " + order + "\n");

            Graph dagWeighted = new Graph();
            for (String u : dag.keySet()) {
                for (String v : dag.get(u)) {
                    dagWeighted.addEdge(u, v, 1);
                }
            }

            if (!order.isEmpty()) {
                String src = order.get(0);
                DAGShortestPaths dsp = new DAGShortestPaths(dagWeighted.adj, m);
                var dist = dsp.shortest(src);
                var longDist = dsp.longest(src);
                fw.write("Shortest from " + src + ": " + dist + "\n");
                fw.write("Longest from " + src + ": " + longDist + "\n");
            }

            m.stopTimer();
            fw.write(String.format(
                    "DFS=%d, Edges=%d, SCC=%d, KahnOps=%d, Relax=%d, Time=%.3fms\n\n",
                    m.getDfsVisits(), m.getEdgeVisits(), m.getSccCount(),
                    m.getKahnOps(), m.getRelaxations(), m.elapsedMs()
            ));

            System.out.println("Done: " + file);
        }

        fw.close();
        System.out.println("\n+ All results saved to output/results.txt");
    }

    static int findComponent(String v, List<List<String>> comps) {
        for (int i = 0; i < comps.size(); i++)
            if (comps.get(i).contains(v)) return i;
        return -1;
    }

    static Graph loadGraphFromJson(String path) throws IOException {
        Graph g = new Graph();
        String text = new String(java.nio.file.Files.readAllBytes(java.nio.file.Path.of(path)));

        Matcher matcher = Pattern.compile("\\{\"u\":\\s*(\\d+),\\s*\"v\":\\s*(\\d+),\\s*\"w\":\\s*(\\d+)\\}")
                .matcher(text);

        while (matcher.find()) {
            String u = matcher.group(1);
            String v = matcher.group(2);
            double w = Double.parseDouble(matcher.group(3));
            g.addEdge(u, v, w);
        }

        return g;
    }
}
