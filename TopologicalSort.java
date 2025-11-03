import java.util.*;

public class TopologicalSort {
    public static List<String> kahn(Map<String, List<String>> dag, Metrics m) {
        Map<String,Integer> indeg = new HashMap<>();
        for (String v : dag.keySet()) indeg.put(v, 0);
        for (List<String> outs : dag.values())
            for (String v : outs)
                indeg.put(v, indeg.getOrDefault(v,0)+1);

        Queue<String> q = new ArrayDeque<>();
        for (String v : indeg.keySet())
            if (indeg.get(v)==0) q.add(v);

        List<String> order = new ArrayList<>();
        while (!q.isEmpty()) {
            String u = q.poll();
            order.add(u);
            m.kahnOp();
            for (String v : dag.getOrDefault(u, Collections.emptyList())) {
                indeg.put(v, indeg.get(v)-1);
                if (indeg.get(v)==0) q.add(v);
            }
        }
        return order;
    }
}
