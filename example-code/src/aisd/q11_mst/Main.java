package aisd.q11_mst;

import java.util.*;
import java.util.stream.IntStream;

public class Main {
    record Edge(int to, int weight) {}

    public static void main(String[] args) {
        List<Edge>[] graph = new List[12];

        for (int i = 0; i < 12; i++) {
            graph[i] = new ArrayList<>();
        }

        addEdge(graph, 0, 1, 4);
        addEdge(graph, 0, 2, 2);

        addEdge(graph, 1, 3, 5);
        addEdge(graph, 1, 4, 10);

        addEdge(graph, 2, 1, 1);
        addEdge(graph, 2, 4, 3);
        addEdge(graph, 2, 5, 8);

        addEdge(graph, 3, 6, 3);

        addEdge(graph, 4, 3, 2);
        addEdge(graph, 4, 6, 7);
        addEdge(graph, 4, 7, 4);

        addEdge(graph, 5, 4, 1);
        addEdge(graph, 5, 7, 2);
        addEdge(graph, 5, 8, 6);

        addEdge(graph, 6, 9, 5);

        addEdge(graph, 7, 6, 1);
        addEdge(graph, 7, 9, 3);
        addEdge(graph, 7, 10, 6);

        addEdge(graph, 8, 7, 2);
        addEdge(graph, 8, 10, 4);

        addEdge(graph, 9, 11, 2);

        addEdge(graph, 10, 9, 1);
        addEdge(graph, 10, 11, 5);

        addEdge(graph, 11, 8, 4);

        // ==================== DEMO ====================

        // Prima demonstration
        System.out.println("Prima answer: " + primaMST(graph)); // 20

        // Kruskal demonstration
        System.out.println("Kruskal answer: " + kruskalMST(graph)); // 20
    }

    private static void addEdge(List<Edge>[] graph,
                                int u, int v, int w) {
        graph[u].add(new Edge(v, w));
        graph[v].add(new Edge(u, w));
    }

    private static int kruskalMST(List<Edge>[] graph) {
        record LoneEdge(int from, int to, int weight) {
            public LoneEdge(Edge edge, int from) {
                this(from, edge.to(), edge.weight);
            }
        }

        class DisjointSetUnion {
            private int[] parent;
            private int[] size;

            public DisjointSetUnion(int n) {
                parent = IntStream.range(0, n).toArray();

                size = new int[n];
                Arrays.fill(size, 1);
            }

            public boolean areSame(int a, int b) {
                return find(a) == find(b);
            }

            public void join(int a, int b) {
                int rootA = find(a);
                int rootB = find(b);

                if (rootA == rootB) {
                    return;
                }

                if (size[rootA] >= size[rootB]) {
                    parent[rootB] = rootA;
                    size[rootA] += size[rootB];
                } else {
                    parent[rootA] = rootB;
                    size[rootB] += size[rootA];
                }
            }

            private int find(int x) {
                if (parent[x] != x) {
                    parent[x] = find(parent[x]);
                }
                return parent[x];
            }
        }

        List<LoneEdge> edges = IntStream.range(0, graph.length)
                .boxed()
                .flatMap(from -> graph[from].stream()
                        .filter(edge -> from < edge.to())
                        .map(edge -> new LoneEdge(edge, from)))
                .sorted(Comparator.comparingInt(LoneEdge::weight))
                .toList();

        DisjointSetUnion dsu = new DisjointSetUnion(graph.length);

        int result = 0;
        int joinsLeft = graph.length - 1;

        for (LoneEdge e : edges) {
            if (!dsu.areSame(e.from, e.to)) {
                dsu.join(e.from, e.to);
                result += e.weight;

                joinsLeft--;
                if (joinsLeft <= 0) {
                    break;
                }
            }
        }

        if (joinsLeft > 0) {
            throw new IllegalArgumentException("Graph is disconnected");
        }

        return result;
    }

    private static int primaMST(List<Edge>[] graph) {
        PriorityQueue<Edge> queue = new PriorityQueue<>(Comparator.comparingInt(Edge::weight));
        boolean[] inMST = new boolean[graph.length];

        // Init: s = 0
        inMST[0] = true;
        queue.addAll(graph[0]);

        int result = 0;
        int joinsLeft = graph.length - 1;

        while (!queue.isEmpty() && joinsLeft > 0) {
            Edge e = queue.poll();

            if (!inMST[e.to]) {
                inMST[e.to] = true;
                result += e.weight;
                joinsLeft--;

                for (Edge edge : graph[e.to]) {
                    if (!inMST[edge.to]) queue.add(edge);
                }
            }
        }

        if (joinsLeft > 0) {
            throw new IllegalArgumentException("Graph is disconnected");
        }

        return result;
    }
}
