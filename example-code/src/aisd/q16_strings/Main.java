package aisd.q16_strings;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;

public class Main {
    public static void main(String[] args) {
        String text = "ABABABACABABACA";
        String pattern = "ABABA";

        // ==========================================================================
        System.out.println("=== Naive Search Example ===");

        System.out.println("Text: " + text);
        System.out.println("Pattern: " + pattern);

        System.out.println("Occurrences: " +
                Demo.naiveSearch(text, pattern));

        // ==========================================================================
        System.out.println("=== Rabin-Karp Example ===");

        System.out.println("Text: " + text);
        System.out.println("Pattern: " + pattern);

        System.out.println("Occurrences: " +
                Demo.rabinKarp(text, pattern));

        // ==========================================================================
        System.out.println("=== Prefix Function Example ===");

        String s = "ABABACA";

        System.out.println("String: " + s);
        System.out.println("Prefix function: " +
                Arrays.toString(Demo.prefixFunction(s)));

        // ==========================================================================
        System.out.println("=== Knuth-Morris-Pratt Example ===");

        System.out.println("Text: " + text);
        System.out.println("Pattern: " + pattern);

        System.out.println("Occurrences: " +
                Demo.kmp(text, pattern));

        // ==========================================================================
        System.out.println("=== Comparison ===");

        List<Integer> naive = Demo.naiveSearch(text, pattern);
        List<Integer> rk = Demo.rabinKarp(text, pattern);
        List<Integer> kmp = Demo.kmp(text, pattern);

        System.out.println("Naive: " + naive);
        System.out.println("Rabin-Karp: " + rk);
        System.out.println("KMP: " + kmp);

        System.out.println("Expected: [0, 2, 8]");
        System.out.println("Results match: " +
                (naive.equals(rk) && rk.equals(kmp)));
    }
}

class Demo {
    private static final long MODULO = 1_000_000_007;
    private static final Random RANDOM = new Random();

    // Naive substring search
    public static List<Integer> naiveSearch(String text, String pattern) {
        List<Integer> ans = new ArrayList<>();

        for (int i = 0; i < text.length() - pattern.length() + 1; i++) {
            boolean flag = true;
            for (int j = 0; j < pattern.length(); j++) {
                if (text.charAt(i + j) != pattern.charAt(j)) {
                    flag = false;
                    break;
                }
            }
            if (flag) ans.add(i);
        }

        return ans;
    }

    // Prefix function
    public static int[] prefixFunction(String s) {
        int[] pfunc = new int[s.length()];

        for (int i = 1; i < s.length(); i++) {
            int k = pfunc[i - 1];

            while (k > 0 && s.charAt(i) != s.charAt(k)) {
                k = pfunc[k - 1];
            }

            if (s.charAt(i) == s.charAt(k)) {
                k += 1;
            }

            pfunc[i] = k;
        }

        return pfunc;
    }

    // Knuth-Morris-Pratt substring search
    public static List<Integer> kmp(String text, String pattern) {
        List<Integer> ans = new ArrayList<>();

        int[] pfunc = prefixFunction(new StringBuilder().append(pattern).append("$").append(text).toString());

        return IntStream.range(pattern.length() + 1, text.length() + pattern.length() + 1)
                .filter(i -> (pfunc[i] == pattern.length()))
                .map(i -> i - 2 * pattern.length())
                .boxed().toList();
    }

    // Rabin-Karp substring search
    public static List<Integer> rabinKarp(String text, String pattern) {
        List<Integer> ans = new ArrayList<>();

        if (pattern.length() <= text.length()) {
            long x = RANDOM.nextLong(2, MODULO);
            long[] powers = powers(text.length(), x, MODULO);

            long[] textHashes = prefixHashes(text, powers, MODULO);
            long patternHash = prefixHashes(pattern, powers, MODULO)[pattern.length()];

            for (int i = pattern.length() - 1; i < text.length(); i++) {
                int l = i - pattern.length() + 1;
                if (
                        (textHashes[i + 1] - textHashes[l] + MODULO) % MODULO ==
                                (patternHash * powers[l]) % MODULO
                ) {
                    if (IntStream.range(0, pattern.length())
                            .allMatch(j -> (text.charAt(l + j) == pattern.charAt(j)))
                    ) {
                        ans.add(l);
                    }
                }
            }
        }

        return ans;
    }

    private static long[] powers(int n, long q, long mod) {
        long[] res = new long[n];

        res[0] = 1;

        for (int i = 1; i < n; i++) {
            res[i] = (res[i-1] * q) % mod;
        }

        return res;
    }

    private static long[] prefixHashes(String s, long[] powers, long mod) {
        long[] res = new long[s.length() + 1];

        for (int i = 1; i < s.length() + 1; i++) {
            res[i] = (res[i-1] + (s.charAt(i-1) * powers[i-1]) % mod) %mod;
        }

        return res;
    }
}