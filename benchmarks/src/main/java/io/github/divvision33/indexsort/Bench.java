package io.github.divvision33.indexsort;

import java.util.*;

public class Bench {
    static final String[] TYPES = {"random", "sparse", "dense", "duplicates", "nearly"};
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
            case "fixed8": return FixedRadix.sort(a);
            case "v3": return new IndexSortAlgo().indexSort(a);
            default: return Competitors.sort(method, a);
        }
    }
}
