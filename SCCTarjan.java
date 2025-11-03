import java.util.*;

public class SCCTarjan {
    private Graph g;
    private Metrics m;

    public SCCTarjan(Graph g, Metrics m) {
        this.g = g;
        this.m = m;
    }

    public List<List<String>> run() {
        Map<String,Integer> disc = new HashMap<>();
        Map<String,Integer> low = new HashMap<>();
        Deque<String> st = new ArrayDeque<>();
        Set<String> onStack = new HashSet<>();
        List<List<String>> sccs = new ArrayList<>();
        int[] time = {0};

        for (String v : g.vertices)
            if (!disc.containsKey(v))
                dfs(v, time, disc, low, st, onStack, sccs);

        return sccs;
    }

    private void dfs(String u, int[] time, Map<String,Integer> disc, Map<String,Integer> low,
                     Deque<String> st, Set<String> onStack, List<List<String>> sccs) {
        disc.put(u, time[0]);
        low.put(u, time[0]);
        time[0]++;
        st.push(u);
        onStack.add(u);
        m.dfsVisit();

        for (Graph.Edge e : g.neighbors(u)) {
            m.edgeVisit();
            String v = e.to;
            if (!disc.containsKey(v)) {
                dfs(v, time, disc, low, st, onStack, sccs);
                low.put(u, Math.min(low.get(u), low.get(v)));
            } else if (onStack.contains(v)) {
                low.put(u, Math.min(low.get(u), disc.get(v)));
            }
        }

        if (Objects.equals(low.get(u), disc.get(u))) {
            List<String> comp = new ArrayList<>();
            String w;
            do {
                w = st.pop();
                onStack.remove(w);
                comp.add(w);
            } while (!w.equals(u));
            sccs.add(comp);
            m.sccFound();
        }
    }
}
