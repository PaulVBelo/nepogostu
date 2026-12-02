package aisd.q13_segtree;

import java.util.Arrays;

public class Main {
    public static void main(String[] args) {
        // ==========================================================================
        System.out.println("=== Segment Tree Example ===");

        int[] values = {1, 2, 3, 4, 5, 6, 7, 8};
        SegmentTree tree = new SegmentTree(values);

        System.out.println("Initial data: " + Arrays.toString(values));

        // ==========================================================================
        System.out.println("=== Range Query Example ===");

        System.out.println("query(0, 7): " + tree.query(0, 7));
        System.out.println("query(2, 5): " + tree.query(2, 5));
        System.out.println("query(3, 3): " + tree.query(3, 3));

        // ==========================================================================
        System.out.println("=== Range Update Example ===");

        tree.update(2, 5, 10);
        // [1, 2, 13, 14, 15, 16, 7, 8]

        System.out.println("After update(2, 5, 10):");
        System.out.println("query(0, 7): " + tree.query(0, 7));
        System.out.println("query(2, 5): " + tree.query(2, 5));

        // ==========================================================================
        System.out.println("=== Overlapping Updates Example ===");

        tree.update(4, 7, -3);
        // [1, 2, 13, 14, 12, 13, 4, 5]

        System.out.println("After update(4, 7, -3):");
        System.out.println("query(0, 7): " + tree.query(0, 7));
        System.out.println("query(4, 7): " + tree.query(4, 7));
        System.out.println("query(3, 3): " + tree.query(3, 3));
    }
}

class SegmentTree {
    private final int size;
    private final int N;

    private final long[] tree;
    private final long[] lazy;

    SegmentTree(int[] initialData) {
        this.size = initialData.length;

        this.N = (size <= 1) ? 1 : Integer.highestOneBit(size - 1) << 1;

        this.tree = new long[2 * N - 1];
        this.lazy = new long[2 * N - 1];

        for (int i = 0; i < size; i++) {
            tree[N - 1 + i] = initialData[i];
        }

        for (int i = N - 2; i >= 0; i--) {
            tree[i] = tree[2 * i + 1] + tree[2 * i + 2];
        }
    }

    private void push(int nodeIndex) {
        lazy[2 * nodeIndex + 1] += lazy[nodeIndex];
        lazy[2 * nodeIndex + 2] += lazy[nodeIndex];
        lazy[nodeIndex] = 0;
    }


    private void apply(
            int nodeIndex,
            int nodeLeft,
            int nodeRight,
            int updateLeft,
            int updateRight,
            long delta
    ) {
        if (nodeLeft > updateRight || nodeRight < updateLeft) return;

        if (nodeLeft >= updateLeft && nodeRight <= updateRight) {
            lazy[nodeIndex] += delta;
            return;
        }

        int leftIndex = 2 * nodeIndex + 1;
        int rightIndex = 2 * nodeIndex + 2;

        int middle = (nodeLeft + nodeRight) / 2;

        push(nodeIndex);
        apply(leftIndex, nodeLeft, middle, updateLeft, updateRight, delta);
        apply(rightIndex, middle + 1, nodeRight, updateLeft, updateRight, delta);

        tree[nodeIndex] = tree[leftIndex] + lazy[leftIndex] * (middle - nodeLeft + 1) +
                tree[rightIndex] + lazy[rightIndex] * (nodeRight - middle);
    }

    public void update(int updateLeft, int updateRight, long delta) {
        apply(0, 0, N-1, updateLeft, updateRight, delta);
    }

    long subquery(
            int nodeIndex,
            int nodeLeft,
            int nodeRight,
            int queryLeft,
            int queryRight
    ) {
        if (nodeLeft > queryRight || nodeRight < queryLeft) return 0;

        int segmentLength = nodeRight - nodeLeft + 1;

        if (nodeLeft >= queryLeft && nodeRight <= queryRight) {
            return tree[nodeIndex] + lazy[nodeIndex] * segmentLength;
        }

        push(nodeIndex);

        int leftIndex = 2 * nodeIndex + 1;
        int rightIndex = 2 * nodeIndex + 2;

        int middle = (nodeLeft + nodeRight) / 2;

        int childLength = segmentLength / 2;

        long leftAns = subquery(leftIndex, nodeLeft, middle, queryLeft, queryRight);
        long rightAns = subquery(rightIndex, middle + 1, nodeRight, queryLeft, queryRight);
        tree[nodeIndex] = tree[leftIndex] + lazy[leftIndex] * childLength + tree[rightIndex] + lazy[rightIndex] * childLength;

        return leftAns + rightAns;
    }

    public long query(int queryLeft, int queryRight) {
        if (queryLeft > queryRight) throw new IllegalArgumentException("Incorrect query bounds");
        if (queryLeft < 0) throw new ArrayIndexOutOfBoundsException("OoB: " + queryRight + "<0");
        if (queryRight >= size) throw new ArrayIndexOutOfBoundsException("OoB: " + queryRight + ">" + size);

        return subquery(0, 0, N - 1, queryLeft, queryRight);
    }
}