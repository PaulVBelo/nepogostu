package aisd.q17_trie;

import java.util.*;

public class Main {
    public static void main(String[] args) {
        // ==========================================================================
        System.out.println("=== Trie Example ===");

        Trie trie = new Trie();

        String[] words = {"he", "she", "his", "hers"};

        for (String word : words) {
            trie.insert(word);
        }

        System.out.println("Words: " + Arrays.toString(words));

        System.out.println("Contains he: " + trie.contains("he"));
        System.out.println("Contains her: " + trie.contains("her"));
        System.out.println("Contains hers: " + trie.contains("hers"));
        System.out.println("Contains hello: " + trie.contains("hello"));

        // ==========================================================================
        System.out.println("=== Aho-Corasick Example ===");

        trie.buildAutomaton();

        String text = "ahishers";

        System.out.println("Text: " + text);
        System.out.println("Patterns: " + Arrays.toString(words));

        List<Match> matches = trie.search(text);

        for (Match match : matches) {
            System.out.println(
                    "Pattern: " + match.pattern() +
                            ", position: " + match.start()
            );
        }

        // ==========================================================================
        System.out.println("=== Overlapping Occurrences Example ===");

        Trie overlapping = new Trie();

        overlapping.insert("a");
        overlapping.insert("aa");
        overlapping.insert("aaa");

        overlapping.buildAutomaton();

        String repeated = "aaaa";

        System.out.println("Text: " + repeated);
        System.out.println("Matches: " + overlapping.search(repeated));
        System.out.println("Expected number of matches: 9");
    }
}

record Match(int start, String pattern) {}

class Trie {
    private static final int ALPHABET_SIZE = 26;

    private final Node root = new Node();

    private static class Node {
        Map<Character, Node> children = new HashMap<>();

        Node[] to = new Node[ALPHABET_SIZE];

        boolean terminal = false;
        String word;

        Node link;
        Node comp;
    }

    // Insert a word into the trie
    public void insert(String word) {
        Node cur = root;

        for (char c : word.toCharArray()) {
            Node next = cur.children.get(c);

            if (next == null) {
                next = new Node();
                cur.children.put(c, next);
            }

            cur = next;
        }

        cur.terminal = true;
        cur.word = word;
    }

    // Check whether the trie contains the word
    public boolean contains(String word) {
        Node cur = root;

        for (char c : word.toCharArray()) {
            Node next = cur.children.get(c);

            if (next == null) {
                return false;
            }

            cur = next;
        }

        return cur.terminal;
    }

    // Build suffix links, compressed suffix links and automaton transitions using BFS
    public void buildAutomaton() {
        Queue<Node> queue = new ArrayDeque<>();
        queue.add(root);

        while (!queue.isEmpty()) {
            Node cur = queue.poll();

            for (int c = 0; c < ALPHABET_SIZE; c++) {
                cur.to[c] = cur.link != null ? cur.link.to[c] : root;
            }

            cur.comp = cur.link != null ? (cur.link.terminal ? cur.link : cur.link.comp) : null;

            for (Map.Entry<Character, Node> e : cur.children.entrySet()) {
                cur.to[e.getKey() - 'a'] = e.getValue();
                e.getValue().link = cur.link != null ? cur.link.to[e.getKey() - 'a'] : root;
                queue.add(e.getValue());
            }
        }
    }

    // Aho-Corasick pattern search
    public List<Match> search(String text) {
        List<Match> matches = new ArrayList<>();

        Node cur = root;

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);

            Node next = cur.to[c - 'a'];
            cur = next;

            while (next != null) {
                if (next.terminal) matches.add(new Match(i - next.word.length() + 1, next.word));
                next = next.comp;
            }
        }

        return matches;
    }
}