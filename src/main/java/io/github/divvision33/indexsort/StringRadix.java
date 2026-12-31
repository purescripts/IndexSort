package io.github.divvision33.indexsort;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.ForkJoinTask;
import java.util.stream.IntStream;
import java.util.concurrent.RecursiveAction;

/** Stable most-significant-digit sort in String.compareTo order. */
final class StringRadix {
    private static final int SMALL = 64;
    private static final int PARALLEL = 1 << 16;
    private static final int MAX_SPLITS = 48;

    private StringRadix() {}

    static void sort(String[] a) {
        if (a.length <= SMALL) {
            Arrays.sort(a);
            return;
        }
        int i = 1;
        while (i < a.length && a[i - 1].compareTo(a[i]) <= 0) i++;
        if (i < a.length) sort(a, new String[a.length], 0, a.length, 0, 0);
    }

    private static void sort(String[] a, String[] work, int lo, int hi, int pos, int splits) {
        // Bound stack usage even for a sequence of successively longer prefixes.
        if (hi - lo <= SMALL || splits >= MAX_SPLITS) {
            Arrays.sort(a, lo, hi);
            return;
        }
        int chunks = hi - lo < PARALLEL ? 1 :
                Math.min(Math.min(12, ForkJoinPool.getCommonPoolParallelism() + 1), (hi - lo) / 8192);
        Partition partition = chunks == 1
                ? distribute(a, work, lo, hi, pos)
                : distributeParallel(a, work, lo, hi, pos, chunks);
        if (partition == null) return;
        int[] offsets = partition.ends();
        int next = partition.next();
        System.arraycopy(work, lo, a, lo, hi - lo);

        // Offsets now point to bucket ends. Bucket zero contains finished strings.
        List<RecursiveAction> tasks = hi - lo >= PARALLEL ? new ArrayList<>() : null;
        for (int d = 1; d < offsets.length; d++) {
            int left = offsets[d - 1], right = offsets[d];
            if (right - left < 2) continue;
            if (tasks == null || right - left <= SMALL) {
                sort(a, work, left, right, next, splits + 1);
            } else {
                tasks.add(new RecursiveAction() {
                    protected void compute() {
                        sort(a, work, left, right, next, splits + 1);
                    }
                });
            }
        }
        if (tasks != null) ForkJoinTask.invokeAll(tasks);
    }

    private record Partition(int[] ends, int next) {}

    private static int prefixEnd(String[] a, int lo, int hi, String first, int pos) {
        int end = first.length();
        for (int i = lo; i < hi && end > pos; i++) {
            String s = a[i];
            end = Math.min(end, s.length());
            int j = pos;
            while (j < end && first.charAt(j) == s.charAt(j)) j++;
            end = j;
        }
        return end;
    }

    private static Partition distribute(String[] a, String[] work, int lo, int hi, int pos) {
        int end = prefixEnd(a, lo + 1, hi, a[lo], pos);
        // If every nonempty key has the same high byte, bucket the low byte directly.
        int high = -1;
        boolean mixed = false;
        for (int i = lo; i < hi; i++) {
            if (a[i].length() == end) continue;
            int h = a[i].charAt(end) >>> 8;
            if (high != -1 && high != h) {
                mixed = true;
                break;
            }
            high = h;
        }
        if (high == -1) return null;
        int shift = mixed ? 8 : 0;
        int[] offsets = new int[257];
        for (int i = lo; i < hi; i++) offsets[digit(a[i], end, shift)]++;
        int start = lo;
        for (int d = 0; d < offsets.length; d++) {
            int count = offsets[d];
            offsets[d] = start;
            start += count;
        }
        for (int i = lo; i < hi; i++) {
            String s = a[i];
            work[offsets[digit(s, end, shift)]++] = s;
        }
        return new Partition(offsets, mixed ? end : end + 1);
    }

    private static Partition distributeParallel(String[] a, String[] work, int lo, int hi,
                                                int pos, int chunks) {
        int[] bounds = new int[chunks + 1];
        for (int c = 0; c <= chunks; c++)
            bounds[c] = lo + (int) ((long) (hi - lo) * c / chunks);

        // Every chunk compares to the same key so the shortest match is global.
        String first = a[lo];
        int end = IntStream.range(0, chunks).parallel()
                .map(c -> prefixEnd(a, bounds[c], bounds[c + 1], first, pos))
                .min().orElseThrow();

        // Count both bytes in one scan. The high byte may be constant.
        int[][] high = new int[chunks][257];
        int[][] low = new int[chunks][257];
        IntStream.range(0, chunks).parallel().forEach(c -> {
            int[] h = high[c], l = low[c];
            for (int i = bounds[c]; i < bounds[c + 1]; i++) {
                String key = a[i];
                if (key.length() == end) {
                    h[0]++;
                    l[0]++;
                } else {
                    int unit = key.charAt(end);
                    h[1 + (unit >>> 8)]++;
                    l[1 + (unit & 255)]++;
                }
            }
        });
        int occupied = 0;
        for (int d = 1; d <= 256 && occupied < 2; d++) {
            for (int[] row : high) {
                if (row[d] != 0) {
                    occupied++;
                    break;
                }
            }
        }
        if (occupied == 0) return null;
        int shift = occupied > 1 ? 8 : 0;
        int[][] rows = shift == 8 ? high : low;
        // Digit first, then input chunk: equal keys retain their encounter order.
        int start = lo;
        for (int d = 0; d <= 256; d++) {
            for (int[] row : rows) {
                int count = row[d];
                row[d] = start;
                start += count;
            }
        }
        IntStream.range(0, chunks).parallel().forEach(c -> {
            int[] offsets = rows[c];
            for (int i = bounds[c]; i < bounds[c + 1]; i++) {
                String key = a[i];
                work[offsets[digit(key, end, shift)]++] = key;
            }
        });
        // Each last-chunk cursor is now the exclusive end of its entire bucket.
        return new Partition(rows[chunks - 1], shift == 8 ? end : end + 1);
    }

    // Zero sorts before every character, including the NUL code unit.
    private static int digit(String s, int pos, int shift) {
        return pos == s.length() ? 0 : 1 + ((s.charAt(pos) >>> shift) & 255);
    }
}
