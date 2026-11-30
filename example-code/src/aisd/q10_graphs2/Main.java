package aisd.q10_graphs2;

import java.util.*;

public class Main {
    static final int INFTY = Integer.MAX_VALUE;

    record Edge(int to, int weight) {}

    public static void main(String[] args) {
        List<Edge>[] weightedGraph = new List[12];

        for (int i = 0; i < 12; i++) {
            weightedGraph[i] = new ArrayList<>();
        }

        weightedGraph[0].add(new Edge(1, 4));
        weightedGraph[0].add(new Edge(2, 2));

        weightedGraph[1].add(new Edge(3, 5));
        weightedGraph[1].add(new Edge(4, 10));

        weightedGraph[2].add(new Edge(1, 1));
        weightedGraph[2].add(new Edge(4, 3));
        weightedGraph[2].add(new Edge(5, 8));

        weightedGraph[3].add(new Edge(6, 3));

        weightedGraph[4].add(new Edge(3, 2));
        weightedGraph[4].add(new Edge(6, 7));
        weightedGraph[4].add(new Edge(7, 4));

        weightedGraph[5].add(new Edge(4, 1));
        weightedGraph[5].add(new Edge(7, 2));
        weightedGraph[5].add(new Edge(8, 6));

        weightedGraph[6].add(new Edge(9, 5));

        weightedGraph[7].add(new Edge(6, 1));
        weightedGraph[7].add(new Edge(9, 3));
        weightedGraph[7].add(new Edge(10, 6));

        weightedGraph[8].add(new Edge(7, 2));
        weightedGraph[8].add(new Edge(10, 4));

        weightedGraph[9].add(new Edge(11, 2));

        weightedGraph[10].add(new Edge(9, 1));
        weightedGraph[10].add(new Edge(11, 5));

        weightedGraph[11].add(new Edge(8, 4));

        // dijkstra
        System.out.println(Arrays.toString(dijkstra(weightedGraph, 0)));

        // fordBellman
        System.out.println(Arrays.toString(fordBellman(weightedGraph, 0)));
    }

    public static int[] dijkstra(List<Edge>[] graph, int s) {
        record Node(int vertex, int distance) {}

        int[] d = new int[graph.length];

        Arrays.fill(d, INFTY);
        d[s] = 0;

        PriorityQueue<Node> queue = new PriorityQueue<>(
                Comparator.comparingInt(Node::distance)
        );
        queue.add(new Node(s, 0));

        while (!queue.isEmpty()) {
            Node node = queue.poll();
            int v = node.vertex();

            if (node.distance() != d[v]) {
                continue;
            }

            for (Edge edge : graph[v]) {
                int u = edge.to();
                int w = edge.weight();

                if (d[v] + w < d[u]) {
                    d[u] = d[v] + w;
                    queue.add(new Node(u, d[v] + w));
                }
            }
        }

        return d;
    }

    public static int[] fordBellman(List<Edge>[] graph, int s) {
        int[][] dp = new int[graph.length][graph.length];

        for (int[] row : dp) {
            Arrays.fill(row, INFTY);
        }

        dp[s][0] = 0;

        for (int k = 1; k < dp[0].length; k++) {
            for (int u = 0; u < graph.length; u++) {
                for (Edge e : graph[u]) {
                    int v = e.to;
                    int w = e.weight;

                    if (dp[u][k - 1] != INFTY) {
                        dp[v][k] = Math.min(dp[v][k], dp[u][k - 1] + w);
                    }
                }
            }
        }

        return Arrays.stream(dp)
                .mapToInt(row -> Arrays.stream(row).min().orElse(INFTY))
                .toArray();
    }
}
