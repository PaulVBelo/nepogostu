package aisd.q12_flow;

import java.util.*;

public class Main {
    public static void main(String[] args) {
        int[][] capacity = new int[6][6];

        capacity[0][1] = 16;
        capacity[0][2] = 13;

        capacity[1][2] = 10;
        capacity[1][3] = 12;

        capacity[2][1] = 4;
        capacity[2][4] = 14;

        capacity[3][2] = 9;
        capacity[3][5] = 20;

        capacity[4][3] = 7;
        capacity[4][5] = 4;

        int s = 0;
        int t = 5;

        System.out.println(edmondsKarp(capacity, s, t)); // 23
    }

    private static int edmondsKarp(int[][] capacity, int s, int t) {
        if (s == t) throw new IllegalArgumentException("Source equals sink");

        int[][] residual = Arrays.stream(capacity)
                .map(int[]::clone)
                .toArray(int[][]::new);
        int flow = 0;

        int[] parent = new int[capacity.length];

        // BFS
        while (bfs(residual, s, t, parent)) {
            int minC = Integer.MAX_VALUE;

            int cur = t;
            while (cur != s) {
                minC = Math.min(minC, residual[parent[cur]][cur]);
                cur = parent[cur];
            }

            cur = t;
            while (cur != s) {
                residual[parent[cur]][cur] -= minC;
                residual[cur][parent[cur]] += minC;

                cur = parent[cur];
            }

            flow += minC;
        }

        return flow;
    }

    private static boolean bfs(int[][] residual, int s, int t, int[] parent) {
        Arrays.fill(parent, -1);

        Queue<Integer> queue = new ArrayDeque<>();
        queue.add(s);
        parent[s] = s;

        while (!queue.isEmpty()) {
            int u = queue.poll();

            for (int v = 0; v < residual.length; v++) {
                if (parent[v] == -1 && residual[u][v] > 0) {
                    parent[v] = u;
                    if (v == t) return true;

                    queue.add(v);
                }
            }
        }

        return false;
    }
}
