package aisd.q9_graphs1;

import java.util.*;

public class Main {
    public static void main(String[] args) {
        // Directional Graph for demonstration
        List<Integer>[] graph = new List[8];

        for (int i = 0; i < 8; i++) {
            graph[i] = new ArrayList<>();
        }

        graph[0].add(1);
        graph[0].add(2);

        graph[1].add(3);
        graph[1].add(4);

        graph[2].add(4);
        graph[2].add(5);

        graph[3].add(6);

        graph[4].add(6);
        graph[4].add(7);

        graph[5].add(7);

        graph[6].add(2);

        graph[7].add(0);

        // DFS
        System.out.println("=== DFS ===\n");
        dfs(graph, 1);

        // BFS
        System.out.println("\n\n=== BFS ===\n");
        bfs(graph, 1);


        // DAG for topsort demo
        List<Integer>[] dag = new List[6];

        for (int i = 0; i < 6; i++) {
            dag[i] = new ArrayList<>();
        }

        dag[0].add(1);
        dag[0].add(2);

        dag[1].add(3);

        dag[2].add(4);

        dag[3].add(4);
        dag[3].add(5);

        System.out.println("\n\nTopsort: " + Arrays.toString(topsort(dag)));
    }

    private static void log(String event, int vertex,
                            ArrayDeque<Integer> deque) {
        System.out.printf("%-12s vertex %d | %s%n",
                event, vertex, deque);
    }

    public static void dfs(List<Integer>[] graph, int vertex) {
        boolean[] discovered = new boolean[graph.length];
        int[] nextNeighbour = new int[graph.length];
        ArrayDeque<Integer> stack = new ArrayDeque<>();

        discovered[vertex] = true;
        stack.push(vertex);
        log("Discovered", vertex, stack);
        log("Visited", vertex, stack);

        while (!stack.isEmpty()) {
            int v = stack.peek();

            if (nextNeighbour[v] < graph[v].size()) {
                int u = graph[v].get(nextNeighbour[v]++);

                if (!discovered[u]) {
                    discovered[u] = true;
                    stack.push(u);
                    log("Discovered", u, stack);
                    log("Visited", u, stack);
                }
            } else {
                stack.pop();
                log("Exited", v, stack);
            }
        }
    }

    public static void bfs(List<Integer>[] graph, int vertex) {
        boolean[] discovered = new boolean[graph.length];
        ArrayDeque<Integer> queue = new ArrayDeque<>();

        discovered[vertex] = true;
        queue.addLast(vertex);
        log("Discovered", vertex, queue);

        while (!queue.isEmpty()) {
            int v = queue.removeFirst();
            log("Visited", v, queue);

            for (int u : graph[v]) {
                if (!discovered[u]) {
                    discovered[u] = true;
                    queue.addLast(u);
                    log("Discovered", u, queue);
                }
            }

            log("Exited", v, queue);
        }
    }

    public static int[] topsort(List<Integer>[] graph) {
        List<Integer> exitOrder = new ArrayList<>();
        boolean[] visited = new boolean[graph.length];

        // Acyclic check
        if (!isAcyclic(graph)) {
            throw new IllegalArgumentException("Graph contains a cycle");
        }

        // DFS
        for (int i = 0; i < graph.length; i++) {
            if (!visited[i]) {
                helperDFS(graph, i, visited, exitOrder);
            }
        }

        // Reversed exit order
        Collections.reverse(exitOrder);

        return exitOrder.stream()
                .mapToInt(Integer::intValue)
                .toArray();
    }

    private static void helperDFS(List<Integer>[] graph, int vertex, boolean[] visited, List<Integer> exited) {
        visited[vertex] = true;

        for (int neighbour : graph[vertex]) {
            if (!visited[neighbour]) {
                helperDFS(graph, neighbour, visited, exited);
            }
        }

        exited.add(vertex);
    }

    private static boolean isAcyclic(List<Integer>[] graph) {
        boolean[] visited = new boolean[graph.length];
        boolean[] inStack = new boolean[graph.length];

        for (int i = 0; i < graph.length; i++) {
            if (!visited[i]) {
                if (!helperAcyclic(graph, i, visited, inStack)) {
                    return false;
                }
            }
        }

        return true;
    }

    private static boolean helperAcyclic(
            List<Integer>[] graph,
            int vertex,
            boolean[] visited,
            boolean[] inStack) {

        visited[vertex] = true;
        inStack[vertex] = true;

        for (int neighbour : graph[vertex]) {
            if (!visited[neighbour]) {
                if (!helperAcyclic(graph, neighbour, visited, inStack)) {
                    return false;
                }
            } else if (inStack[neighbour]) {
                return false;
            }
        }

        inStack[vertex] = false;

        return true;
    }
}
