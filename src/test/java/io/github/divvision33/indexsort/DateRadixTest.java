package io.github.divvision33.indexsort;

import java.time.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DateRadixTest {
    record Entry<T>(T date, int sequence) {}

    @SafeVarargs
    private static <T extends Comparable<? super T>> void check(T... input) {
        T[] before = input.clone();
        T[] expected = input.clone();
        Arrays.sort(expected);
        T[] actual = IndexSort.sort(input);
        List<T> list = Collections.unmodifiableList(new LinkedList<>(Arrays.asList(input)));
        List<T> sorted = IndexSort.sort(list);
        assertNotSame(input, actual);
        assertEquals(Arrays.asList(before), list);
        List<Entry<T>> records = new ArrayList<>();
        for (int i = 0; i < input.length; i++) {
            assertSame(before[i], input[i]);
            assertSame(expected[i], actual[i]);
            assertSame(expected[i], sorted.get(i));
            records.add(new Entry<>(input[i], i));
        }
        List<Entry<T>> reference = new ArrayList<>(records);
        reference.sort(Comparator.comparing(Entry::date));
        assertEquals(reference, IndexSort.sortBy(records, Entry::date));
        @SuppressWarnings("unchecked")
        Entry<T>[] entries = records.toArray(Entry[]::new);
        assertEquals(reference, Arrays.asList(IndexSort.sortBy(entries, Entry::date)));
        assertEquals(records, Arrays.asList(entries));
    }

    @Test void datesAcrossEpoch() {
        check(LocalDate.MAX, LocalDate.of(2024, 2, 29), LocalDate.MIN, LocalDate.ofEpochDay(-1),
              LocalDate.ofEpochDay(0), LocalDate.of(2024, 2, 29));
        check(YearMonth.of(0, 1), YearMonth.of(-999999999, 1), YearMonth.of(999999999, 12),
              YearMonth.of(-1, 12), YearMonth.of(0, 1));
        check(new Date(Long.MAX_VALUE), new Date(0), new Date(Long.MIN_VALUE),
              new Date(-1), new Date(0), new Date(1));
    }

    @Test void fullPrecision() {
        LocalDateTime t = LocalDateTime.of(1969, 12, 31, 23, 59, 59, 999999999);
        check(t, t.plusNanos(1), t.minusNanos(1), LocalDateTime.MAX, LocalDateTime.MIN, t);
        check(Instant.MAX, Instant.MIN, Instant.EPOCH, Instant.EPOCH.minusNanos(1),
              Instant.EPOCH.plusNanos(1), Instant.EPOCH);
        Random r = new Random(12);
        Instant[] values = new Instant[30000];
        Arrays.setAll(values, i -> Instant.ofEpochSecond(r.nextInt(500) - 250, r.nextInt(1000000000)));
        check(values);
    }

    @Test void equalInstantTieBreaksAndDstOverlap() {
        Instant t = Instant.parse("2024-11-03T05:30:00Z");
        ZoneId ny = ZoneId.of("America/New_York");
        check(t.atZone(ZoneId.of("UTC")), t.atZone(ny).withLaterOffsetAtOverlap(),
              t.atZone(ZoneId.of("Etc/UTC")), t.atZone(ny), t.minusNanos(1).atZone(ny),
              t.atZone(ZoneId.of("UTC")));
        check(t.atOffset(ZoneOffset.MAX), t.atOffset(ZoneOffset.MIN),
              t.atOffset(ZoneOffset.UTC), t.minusNanos(1).atOffset(ZoneOffset.MAX));
    }

    @Test void subclassesAndExplicitComparators() {
        check(java.sql.Timestamp.from(Instant.EPOCH.plusNanos(5)),
              java.sql.Timestamp.from(Instant.EPOCH.plusNanos(1)));
        List<Instant> values = List.of(Instant.MIN, Instant.MAX);
        assertEquals(List.of(Instant.MAX, Instant.MIN), IndexSort.sort(values, Comparator.reverseOrder()));
    }
}
