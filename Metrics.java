public class Metrics {
    private long start, end;
    private int dfsVisits, edgeVisits, sccCount, kahnOps, relaxations;

    public void startTimer() { start = System.nanoTime(); }
    public void stopTimer() { end = System.nanoTime(); }
    public double elapsedMs() { return (end - start) / 1_000_000.0; }

    public void dfsVisit() { dfsVisits++; }
    public void edgeVisit() { edgeVisits++; }
    public void sccFound() { sccCount++; }
    public void kahnOp() { kahnOps++; }
    public void relax() { relaxations++; }

    public int getDfsVisits() { return dfsVisits; }
    public int getEdgeVisits() { return edgeVisits; }
    public int getSccCount() { return sccCount; }
    public int getKahnOps() { return kahnOps; }
    public int getRelaxations() { return relaxations; }
}
