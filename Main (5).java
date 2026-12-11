import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.PriorityQueue;
import java.util.StringTokenizer;

public class Main {

    static class Edge {
        int to, time, oxy, colIdx;

        Edge(int to, int time, int oxy, int colIdx) {
            this.to = to;
            this.time = time;
            this.oxy = oxy;
            this.colIdx = colIdx;
        }
    }

    static class State implements Comparable<State> {
        int node, oxy, mask, time;

        State(int node, int oxy, int mask, int time) {
            this.node = node;
            this.oxy = oxy;
            this.mask = mask;
            this.time = time;
        }

        @Override
        public int compareTo(State other) {
            return Integer.compare(this.time, other.time);
        }
    }

    static BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
    static StringTokenizer st;

    static String next() throws Exception {
        while (st == null || !st.hasMoreTokens()) {
            String line = br.readLine();
            if (line == null) {
                return null;
            }
            st = new StringTokenizer(line);
        }
        return st.nextToken();
    }

    static int nextInt() throws Exception {
        return Integer.parseInt(next());
    }

    public static void main(String[] args) throws Exception {
        String first = next();
        if (first == null) {
            return;
        }
        int N = Integer.parseInt(first);
        int M = nextInt();
        int B = nextInt();
        int K = nextInt();

        int[][] rawEdges = new int[M][4];
        for (int i = 0; i < M; i++) {
            rawEdges[i][0] = nextInt();
            rawEdges[i][1] = nextInt();
            rawEdges[i][2] = nextInt();
            rawEdges[i][3] = nextInt();
        }

        int[] workerIdx = new int[N + 1];
        Arrays.fill(workerIdx, -1);
        for (int i = 0; i < K; i++) {
            int w = nextInt();
            workerIdx[w] = i;
        }

        int R = nextInt();
        boolean[] isRefill = new boolean[N + 1];
        for (int i = 0; i < R; i++) {
            int r = nextInt();
            isRefill[r] = true;
        }

        int C = nextInt();
        int[][] colIdxMap = new int[N + 1][N + 1];
        for (int i = 0; i <= N; i++) {
            Arrays.fill(colIdxMap[i], -1);
        }
        for (int i = 0; i < C; i++) {
            int u = nextInt();
            int v = nextInt();
            colIdxMap[u][v] = i;
            colIdxMap[v][u] = i;
        }

        int S = nextInt();
        int D = nextInt();

        List<List<Edge>> adj = new ArrayList<>();
        for (int i = 0; i <= N; i++) {
            adj.add(new ArrayList<>());
        }
        for (int i = 0; i < M; i++) {
            int u = rawEdges[i][0];
            int v = rawEdges[i][1];
            int t = rawEdges[i][2];
            int oxy = rawEdges[i][3];
            int cIdx = colIdxMap[u][v];
            adj.get(u).add(new Edge(v, t, oxy, cIdx));
            adj.get(v).add(new Edge(u, t, oxy, cIdx));
        }

        int totalMasks = 1 << (K + C);
        int[][][] dist = new int[N + 1][B + 1][totalMasks];
        for (int i = 0; i <= N; i++) {
            for (int o = 0; o <= B; o++) {
                Arrays.fill(dist[i][o], Integer.MAX_VALUE);
            }
        }

        int initWMask = 0;
        if (workerIdx[S] != -1) {
            initWMask |= (1 << workerIdx[S]);
        }
        int initMask = initWMask << C;
        int targetWMask = (1 << K) - 1;
        int colMaskFilter = (1 << C) - 1;

        PriorityQueue<State> pq = new PriorityQueue<>();
        dist[S][B][initMask] = 0;
        pq.offer(new State(S, B, initMask, 0));

        while (!pq.isEmpty()) {
            State curr = pq.poll();

            if (curr.time > dist[curr.node][curr.oxy][curr.mask]) {
                continue;
            }

            int wMask = curr.mask >> C;
            int cMask = curr.mask & colMaskFilter;

            if (curr.node == D && wMask == targetWMask) {
                System.out.print(curr.time);
                return;
            }

            for (Edge e : adj.get(curr.node)) {
                if (curr.oxy < e.oxy) {
                    continue;
                }
                if (e.colIdx != -1 && (cMask & (1 << e.colIdx)) != 0) {
                    continue;
                }

                int nextOxy = isRefill[e.to] ? B : (curr.oxy - e.oxy);
                int nextWMask = wMask;
                if (workerIdx[e.to] != -1) {
                    nextWMask |= (1 << workerIdx[e.to]);
                }
                int nextCMask = cMask;
                if (e.colIdx != -1) {
                    nextCMask |= (1 << e.colIdx);
                }

                int nextMask = (nextWMask << C) | nextCMask;
                int nextTime = curr.time + e.time;

                if (nextTime < dist[e.to][nextOxy][nextMask]) {
                    dist[e.to][nextOxy][nextMask] = nextTime;
                    pq.offer(new State(e.to, nextOxy, nextMask, nextTime));
                }
            }
        }

        System.out.print(-1);
    }
}
