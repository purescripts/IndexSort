package io.github.divvision33.indexsort;

import java.util.Arrays;
import java.util.Random;

/**
 * Adaptive integer index sort.
 * @author Michael Mariano
 */
public class AdaptiveV2 {
    // Tuning choices: avoid setup on small inputs and limit counters to 4 MiB.
    private static final int SMALL = 32;
    private static final int MAX_BUCKETS = 1 << 20;

    /** Compatibility overload. The actual bounds are computed from the input. */
    public int[] indexSort(int[] arr, int maxNumInArr) {
        return indexSort(arr);
    }

    /** Returns a sorted copy of any signed int array. */
    public int[] indexSort(int[] input) {
        if (input.length <= SMALL) {
            int[] copy = input.clone();
            Arrays.sort(copy);
            return copy;
        }
        int min = input[0], max = input[0];
        for (int x : input) {
            min = Math.min(min, x);
            max = Math.max(max, x);
        }
        long range = (long) max - min + 1;
        if (range == 1) return input.clone();
        if (range <= MAX_BUCKETS && range <= 4L * input.length) {
            int[] counts = new int[(int) range];
            for (int x : input) counts[x - min]++;
            int[] result = new int[input.length];
            int pos = 0;
            for (int i = 0; i < counts.length; i++) {
                Arrays.fill(result, pos, pos + counts[i], min + i);
                pos += counts[i];
            }
            return result;
        }
        return radixSort(input.clone(), min, range - 1);
    }

    private static int[] radixSort(int[] a, int min, long span) {
        int[] next = new int[256];
        int[] b = new int[a.length];
        for (int shift = 0; (span >>> shift) != 0; shift += 8) {
            Arrays.fill(next, 0);
            for (int x : a) next[digit(x, min, shift)]++;
            int start = 0;
            for (int j = 0; j < next.length; j++) {
                int count = next[j];
                next[j] = start;
                start += count;
            }
            // Forward placement preserves the order from earlier passes.
            for (int x : a) b[next[digit(x, min, shift)]++] = x;
            int[] swap = a;
            a = b;
            b = swap;
        }
        return a;
    }

    private static int digit(int x, int min, int shift) {
        return (int) (((long) x - min) >>> shift) & 255;
    }

    public boolean isSorted(int[] arr) {
        for (int i = 1; i < arr.length; i++) {
            if (arr[i - 1] > arr[i]) return false;
        }
        return true;
    }

    public static void main(String[] args) {
        Random random = new Random(42);
        int[] input = new int[100000];
        for (int i = 0; i < input.length; i++) input[i] = random.nextInt();
        long start = System.nanoTime();
        int[] result = new AdaptiveV2().indexSort(input);
        System.out.println("IndexSort (including copy), ns: " + (System.nanoTime() - start));
        start = System.nanoTime();
        int[] expected = input.clone();
        Arrays.sort(expected);
        System.out.println("Arrays.sort (including copy), ns: " + (System.nanoTime() - start));
        if (!Arrays.equals(expected, result)) throw new AssertionError("Sort mismatch");
        System.out.println("Results match");
    }
}
