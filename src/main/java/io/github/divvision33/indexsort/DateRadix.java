package io.github.divvision33.indexsort;

import java.time.*;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.function.Function;

/** Stable byte indexing of date keys. Only called on private random-access copies. */
final class DateRadix {
    private DateRadix() {}

    static <T, K extends Comparable<? super K>> void sort(
            List<T> values, Function<? super T, ? extends K> key) {
        int n = values.size();
        if (n < 2) return;
        K first = key.apply(values.get(0));
        Class<?> type = first.getClass();
        boolean zoned = type == ZonedDateTime.class;
        boolean offset = type == OffsetDateTime.class;
        boolean precise = zoned || offset || type == Instant.class || type == LocalDateTime.class;
        if (!precise && type != LocalDate.class && type != YearMonth.class && type != Date.class) {
            values.sort(Comparator.comparing(key));
            return;
        }

        long[] major = new long[n];
        long[] minor = precise ? new long[n] : null;
        boolean ordered = true;
        K previous = first;
        for (int i = 0; i < n; i++) {
            K k = i == 0 ? first : key.apply(values.get(i));
            // Subclasses such as java.sql.Timestamp may have different comparison rules.
            if (k.getClass() != type) {
                values.sort(Comparator.comparing(key));
                return;
            }
            if (ordered && i > 0 && previous.compareTo(k) > 0) ordered = false;
            previous = k;
            if (k instanceof LocalDate d) {
                major[i] = d.toEpochDay();
            } else if (k instanceof YearMonth m) {
                major[i] = 12L * m.getYear() + m.getMonthValue() - 1;
            } else if (k instanceof Date d) {
                major[i] = d.getTime();
            } else if (k instanceof LocalDateTime dt) {
                major[i] = dt.toLocalDate().toEpochDay();
                minor[i] = dt.toLocalTime().toNanoOfDay();
            } else if (k instanceof Instant instant) {
                major[i] = instant.getEpochSecond();
                minor[i] = instant.getNano();
            } else if (k instanceof OffsetDateTime dt) {
                major[i] = dt.toEpochSecond();
                minor[i] = dt.getNano();
            } else if (k instanceof ZonedDateTime dt) {
                major[i] = dt.toEpochSecond();
                minor[i] = dt.getNano();
            }
        }
        if (ordered) return;

        int[] order = new int[n];
        int[] scratch = new int[n];
        for (int i = 0; i < n; i++) order[i] = i;
        if (minor != null) {
            int[] sorted = radix(minor, order, scratch);
            if (sorted == scratch) {
                scratch = order;
                order = sorted;
            }
        }
        order = radix(major, order, scratch);
        List<T> snapshot = new java.util.ArrayList<>(values);
        for (int i = 0; i < n; i++) values.set(i, snapshot.get(order[i]));

        // Equal instants can compare differently by local time and zone ID.
        if (zoned || offset) {
            Comparator<T> natural = Comparator.comparing(key);
            for (int from = 0; from < n;) {
                int to = from + 1;
                while (to < n && major[order[from]] == major[order[to]]
                        && minor[order[from]] == minor[order[to]]) to++;
                if (to > from + 1) values.subList(from, to).sort(natural);
                from = to;
            }
        }
    }

    private static int[] radix(long[] keys, int[] order, int[] scratch) {
        long varying = 0;
        for (long k : keys) varying |= k ^ keys[0];
        int[] counts = new int[256];
        for (int shift = 0; shift < 64; shift += 8) {
            if (((varying >>> shift) & 255) == 0) continue;
            // The top byte of a signed long sorts negatives first.
            int sign = shift == 56 ? 128 : 0;
            Arrays.fill(counts, 0);
            for (long k : keys) counts[((int) (k >>> shift) & 255) ^ sign]++;
            int start = 0;
            for (int d = 0; d < counts.length; d++) {
                int size = counts[d];
                counts[d] = start;
                start += size;
            }
            for (int i : order) scratch[counts[((int) (keys[i] >>> shift) & 255) ^ sign]++] = i;
            int[] swap = order;
            order = scratch;
            scratch = swap;
        }
        return order;
    }
}
