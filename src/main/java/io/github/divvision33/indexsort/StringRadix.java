package io.github.divvision33.indexsort;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ForkJoinTask;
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
        String first = a[lo];
        int end = first.length();
        for (int i = lo + 1; i < hi && end > pos; i++) {
            String s = a[i];
            end = Math.min(end, s.length());
            int j = pos;
            while (j < end && first.charAt(j) == s.charAt(j)) j++;
            end = j;
        }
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
        if (high == -1) return;
        int shift = mixed ? 8 : 0;
        int next = mixed ? end : end + 1;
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

    // Zero sorts before every character, including the NUL code unit.
    private static int digit(String s, int pos, int shift) {
        return pos == s.length() ? 0 : 1 + ((s.charAt(pos) >>> shift) & 255);
    }
}
