package io.github.divvision33.indexsort;

import java.util.*;

public class Bench {
    static final String[] TYPES = {"random", "sparse", "dense", "duplicates", "nearly"};
    static final String[] METHODS = {"jdk", "parallel", "original", "v2", "fixed8", "v3"};
    static int[] data(int n, String type) {
        Random r = new Random(42 + n);
        int[] a = new int[n];
        for (int i = 0; i < n; i++) {
            switch (type) {
                case "random": a[i] = r.nextInt(); break;
                case "sparse": a[i] = r.nextInt(32768) << 16; break;
                case "dense": a[i] = r.nextInt(Math.min(n, 65536)); break;
                case "duplicates": a[i] = r.nextInt(8); break;
                case "nearly": a[i] = i; break;
                default: throw new IllegalArgumentException();
            }
        }
        if (type.equals("nearly")) for (int i = 0; i < n/100; i++) {
            int j = r.nextInt(n), k = r.nextInt(n);
            int t = a[j]; a[j] = a[k]; a[k] = t;
        }
        return a;
    }
    static int[] run(String method, int[] a) {
        switch (method) {
            case "jdk": a = a.clone(); Arrays.sort(a); return a;
            case "parallel": a = a.clone(); Arrays.parallelSort(a); return a;
            case "original":
                int max = 0;
                for (int x : a) max = Math.max(max, x);
                return new Original2013().indexSort(a, max);
            case "v2": return new AdaptiveV2().indexSort(a);
            case "fixed8": return FixedRadix.sort(a);
            case "v3": return new IndexSortAlgo().indexSort(a);
            default: return Competitors.sort(method, a);
        }
    }
    static void trial(int n, String type, int repeats, boolean print) {
        int[] a = data(n, type);
        int[] expected = a.clone();
        Arrays.sort(expected);
        List<String> methods = new ArrayList<>(Arrays.asList(METHODS));
        if (n > 1000000 || type.equals("random") || type.equals("sparse")) methods.remove("original");
        for (int round = 0; round < repeats; round++) {
            Collections.shuffle(methods, new Random(n + round));
            for (String method : methods) {
                long start = System.nanoTime();
                int[] result = run(method, a);
                long ns = System.nanoTime() - start;
                if (!Arrays.equals(result, expected)) throw new AssertionError(method + type);
                if (print) System.out.println(n + "," + type + "," + method + "," + round + "," + ns);
            }
        }
    }
    public static void main(String[] args) {
        System.out.println("n,type,method,round,ns");
        for (int i = 0; i < 6; i++)
            for (String type : TYPES) trial(10000, type, 2, false);
        trial(1100000, "random", 3, false);
        for (String arg : args) {
            int n = Integer.parseInt(arg);
            for (String type : TYPES) trial(n, type, n >= 10000000 ? 1 : n >= 1000000 ? 3 : 15, true);
        }
    }
}
