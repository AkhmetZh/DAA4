import java.util.*;

public class DAGShortestPaths {
    private Map<String, List<Graph.Edge>> adj;
    private Metrics m;

    public DAGShortestPaths(Map<String, List<Graph.Edge>> adj, Metrics m) {
        this.adj = adj;
        this.m = m;
    }

    public Map<String, Double> shortest(String src) {
        List<String> order = topo();
        Map<String, Double> dist = new HashMap<>();
        for (String v : adj.keySet()) dist.put(v, Double.POSITIVE_INFINITY);
        dist.put(src, 0.0);

        for (String u : order) {
            if (dist.get(u) == Double.POSITIVE_INFINITY) continue;
            for (Graph.Edge e : adj.getOrDefault(u, List.of())) {
                m.relax();
                double nd = dist.get(u) + e.weight;
                if (nd < dist.get(e.to)) dist.put(e.to, nd);
            }
        }
        return dist;
    }

    public Map<String, Double> longest(String src) {
        List<String> order = topo();
        Map<String, Double> dist = new HashMap<>();
        for (String v : adj.keySet()) dist.put(v, Double.NEGATIVE_INFINITY);
        dist.put(src, 0.0);

        for (String u : order) {
            if (dist.get(u) == Double.NEGATIVE_INFINITY) continue;
            for (Graph.Edge e : adj.getOrDefault(u, List.of())) {
                m.relax();
                double nd = dist.get(u) + e.weight;
                if (nd > dist.get(e.to)) dist.put(e.to, nd);
            }
        }
        return dist;
    }

    private List<String> topo() {
        Map<String,Integer> indeg = new HashMap<>();
        for (String v : adj.keySet()) indeg.put(v, 0);
        for (var list : adj.values())
            for (Graph.Edge e : list)
                indeg.put(e.to, indeg.getOrDefault(e.to,0)+1);

        Queue<String> q = new ArrayDeque<>();
        for (var en : indeg.entrySet()) if (en.getValue()==0) q.add(en.getKey());

        List<String> order = new ArrayList<>();
        while(!q.isEmpty()) {
            String u = q.poll();
            order.add(u);
            for (Graph.Edge e : adj.getOrDefault(u, List.of())) {
                indeg.put(e.to, indeg.get(e.to)-1);
                if (indeg.get(e.to)==0) q.add(e.to);
            }
        }
        return order;
    }
}
