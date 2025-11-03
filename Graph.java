import java.util.*;

public class Graph {
    public Set<String> vertices = new LinkedHashSet<>();
    public Map<String, List<Edge>> adj = new HashMap<>();

    public static class Edge {
        public final String to;
        public final double weight;
        public Edge(String to, double weight) {
            this.to = to;
            this.weight = weight;
        }
    }

    public void addVertex(String v) {
        vertices.add(v);
        adj.putIfAbsent(v, new ArrayList<>());
    }

    public void addEdge(String from, String to, double w) {
        addVertex(from);
        addVertex(to);
        adj.get(from).add(new Edge(to, w));
    }

    public List<Edge> neighbors(String v) {
        return adj.getOrDefault(v, Collections.emptyList());
    }
}

