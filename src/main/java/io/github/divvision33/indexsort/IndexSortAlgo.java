package io.github.divvision33.indexsort;

import java.util.Arrays;
import java.util.concurrent.ForkJoinPool;
import java.util.stream.IntStream;

/**
 * Adaptive integer index sort.
 * @author Michael Mariano
 */
public class IndexSortAlgo {
    // Tuning choices: avoid setup on small inputs and limit counters to 4 MiB.
    private static final int SMALL = 128;
    private static final int MAX_BUCKETS = 1 << 20;

    private final int preferredWidth;

    /** Use adaptive digit widths. */
    public IndexSortAlgo() {
        preferredWidth = 0;
    }

    /**
     * Override the digit width on the radix path only.
     * @param radixBits bits per digit, from 4 to 16 inclusive
     * @throws IllegalArgumentException if outside that range
     */
    public IndexSortAlgo(int radixBits) {
        if (radixBits < 4 || radixBits > 16)
            throw new IllegalArgumentException("Expected 4 to 16 bits per digit");
        preferredWidth = radixBits;
    }

    /**
     * Compatibility overload. The actual bounds are computed from the input.
     * @param arr input values
     * @param maxNumInArr ignored
     * @return sorted copy
     */
    public int[] indexSort(int[] arr, int maxNumInArr) {
        return indexSort(arr);
    }

    /**
     * Sort signed integers without changing the input.
     * @param input values in any order
     * @return sorted copy in ascending order
     * @throws NullPointerException for null input
     */
    public int[] indexSort(int[] input) {
        if (input.length <= SMALL) {
            int[] copy = input.clone();
            Arrays.sort(copy);
            return copy;
        }
        int min = input[0], max = input[0];
        int previous = min;
        boolean ordered = true;
        for (int x : input) {
            ordered &= previous <= x;
            previous = x;
            min = Math.min(min, x);
            max = Math.max(max, x);
        }
        long range = (long) max - min + 1;
        if (ordered) return input.clone();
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
        int bits = 64 - Long.numberOfLeadingZeros(range - 1);
        int width = bits <= 24 && bits > 16 && input.length >= 8192 ? (bits + 2) / 3 : 8;
        return radix(input, min, bits, preferredWidth == 0 ? width : preferredWidth);
    }

    // Contiguous chunks get disjoint output intervals in input order.
    static int[] radix(int[] input, int min, int bits, int width) {
        int workers = Math.min(8, ForkJoinPool.getCommonPoolParallelism() + 1);
        int chunks = input.length >= (1 << 20) ? workers : 1;
        int buckets = 1 << width;
        int mask = buckets - 1;
        int[] src = input, dst = new int[input.length], scratch = null;
        int[][] counts = new int[chunks][buckets];
        for (int shift = 0; shift < bits; shift += width) {
            final int[] from = src, to = dst;
            final int bit = shift;
            // Subtraction modulo 2^32 followed by unsigned shift handles signed extremes.
            chunks(chunks, c -> {
                int[] row = counts[c];
                Arrays.fill(row, 0);
                int end = boundary(c + 1, chunks, from.length);
                for (int i = boundary(c, chunks, from.length); i < end; i++)
                    row[((from[i] - min) >>> bit) & mask]++;
            });
            int start = 0, occupied = 0;
            for (int d = 0; d < buckets; d++) {
                int before = start;
                for (int[] row : counts) {
                    int size = row[d];
                    row[d] = start;
                    start += size;
                }
                if (start != before) occupied++;
            }
            if (occupied == 1) continue;
            chunks(chunks, c -> {
                int[] row = counts[c];
                int end = boundary(c + 1, chunks, from.length);
                for (int i = boundary(c, chunks, from.length); i < end; i++) {
                    int x = from[i];
                    to[row[((x - min) >>> bit) & mask]++] = x;
                }
            });
            src = dst;
            if (shift + width < bits) {
                if (scratch == null) scratch = new int[input.length];
                dst = scratch;
                scratch = src;
            }
        }
        return src == input ? input.clone() : src;
    }

    private static int boundary(int c, int chunks, int length) {
        return (int) ((long) c * length / chunks);
    }

    private static void chunks(int n, java.util.function.IntConsumer task) {
        if (n == 1) task.accept(0);
        else IntStream.range(0, n).parallel().forEach(task);
    }

    /**
     * Check for ascending order, allowing duplicates.
     * @param arr values to check
     * @return true if no adjacent values are out of order
     */
    public boolean isSorted(int[] arr) {
        for (int i = 1; i < arr.length; i++) {
            if (arr[i - 1] > arr[i]) return false;
        }
        return true;
    }

}
