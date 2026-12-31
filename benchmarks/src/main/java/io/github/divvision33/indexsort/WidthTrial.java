package io.github.divvision33.indexsort;

import java.util.*;

public class WidthTrial {
    public static void main(String[] args) {
        System.out.println("n,bits,width,median_ns");
        for (int n : new int[] {65536, 1000000, 4000000}) {
            for (int bits : new int[] {21, 32}) {
                Random r = new Random(123);
                int[] a = new int[n];
                for (int i = 0; i < n; i++) a[i] = r.nextInt() >>> (32 - bits);
                int[] expected = a.clone();
                Arrays.sort(expected);
                int[] widths = {7, 8, 11, 16};
                long[][] times = new long[widths.length][7];
                for (int round = -4; round < 7; round++) {
                    for (int j = 0; j < widths.length; j++) {
                        int k = (j + round + 4) % widths.length;
                        long start = System.nanoTime();
                        int[] result = IndexSortAlgo.radix(a, bits == 32 ? Integer.MIN_VALUE : 0, bits, widths[k]);
                        long ns = System.nanoTime() - start;
                        if (!Arrays.equals(expected, result)) throw new AssertionError();
                        if (round >= 0) times[k][round] = ns;
                    }
                }
                for (int i = 0; i < widths.length; i++) {
                    Arrays.sort(times[i]);
                    System.out.println(n + "," + bits + "," + widths[i] + "," + times[i][3]);
                }
            }
        }
    }
}
