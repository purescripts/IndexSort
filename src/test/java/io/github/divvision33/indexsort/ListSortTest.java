package io.github.divvision33.indexsort;

import java.time.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ListSortTest {
    record Event(String name, Instant time) {}

    @Test void supportsListImplementations() {
        List<Integer> values = List.of(2, -1, 2, 0);
        for (List<Integer> input : List.of(values, new ArrayList<>(values), new LinkedList<>(values),
                Arrays.asList(2, -1, 2, 0), Collections.unmodifiableList(values))) {
            List<Integer> sorted = IndexSort.sort(input);
            assertEquals(List.of(-1, 0, 2, 2), sorted);
            sorted.clear();
            assertEquals(List.of(2, -1, 2, 0), input);
        }
        assertTrue(IndexSort.sort(List.<String>of()).isEmpty());
        assertEquals(List.of("a", "z"), IndexSort.sort(List.of("z", "a")));
        assertEquals(List.of(1L, Long.MAX_VALUE), IndexSort.sort(List.of(Long.MAX_VALUE, 1L)));
    }

    @Test void datesAndStableKeys() {
        var day = LocalDate.of(2024, 2, 29);
        assertEquals(List.of(day, day.plusDays(1)), IndexSort.sort(List.of(day.plusDays(1), day)));
        var first = new Event("first", Instant.EPOCH);
        var second = new Event("second", Instant.EPOCH);
        var later = new Event("late", Instant.EPOCH.plusNanos(1));
        Event[] events = {later, first, second};
        assertEquals(List.of(first, second, later), IndexSort.sortBy(Arrays.asList(events), Event::time));
        assertArrayEquals(new Event[]{first, second, later}, IndexSort.sortBy(events, Event::time));
        assertSame(later, events[0]);
        String[] names = {"z", "a"};
        assertArrayEquals(new String[]{"a", "z"}, IndexSort.sort(names));
        assertEquals("z", names[0]);
    }

    @Test void customOrderAndNulls() {
        List<String> names = Arrays.asList(null, "Z", "a");
        assertEquals(Arrays.asList("a", "Z", null),
                IndexSort.sort(names, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)));
        assertThrows(NullPointerException.class, () -> IndexSort.sort((List<String>) null));
    }
}
