package io.github.divvision33.indexsort;

import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StringRadixTest {
    private static void check(String[] input) {
        String[] before = input.clone();
        String[] expected = input.clone();
        Arrays.sort(expected);
        String[] actual = IndexSort.sort(input);
        assertNotSame(input, actual);
        List<String> list = new LinkedList<>(Arrays.asList(input));
        List<String> sorted = IndexSort.sort(Collections.unmodifiableList(list));
        assertEquals(Arrays.asList(before), list);
        assertEquals(input.length, sorted.size());
        for (int i = 0; i < expected.length; i++) {
            assertSame(before[i], input[i]);
            assertSame(expected[i], actual[i]);
            assertSame(expected[i], sorted.get(i));
        }
        sorted.clear();
    }

    @Test void matchesUtf16OrderAndPreservesTies() {
        Random r = new Random(771);
        String[] keys = {"", "\0", "\0a", "Z", "a", "a\0", "a\0a", "á", "á", "😀",
                         "😀a", "中", "\uD800", "\uDC00", "\uFFFF", "\u00FF", "\u0100"};
        for (int n : new int[]{0, 1, 64, 65, 512, 65535, 65536, 100003}) {
            String[] a = new String[n];
            Arrays.setAll(a, i -> new String(keys[r.nextInt(keys.length)]));
            check(a);
            Arrays.sort(a);
            check(a);
        }
    }

    @Test void arbitraryCodeUnitsAndLongSharedPrefixes() {
        Random r = new Random(456);
        for (int run = 0; run < 80; run++) {
            int alphabet = 1 << (1 + r.nextInt(16));
            String[] a = new String[65 + r.nextInt(1000)];
            String prefix = "z".repeat(run);
            for (int i = 0; i < a.length; i++) {
                StringBuilder s = new StringBuilder(prefix);
                for (int j = r.nextInt(15); j > 0; j--) s.append((char) r.nextInt(alphabet));
                a[i] = s.toString();
            }
            check(a);
        }
        String[] a = new String[512];
        Arrays.setAll(a, i -> "x".repeat(a.length - i));
        check(a);
        String prefix = "abc".repeat(10000);
        Arrays.setAll(a, i -> prefix + (a.length - i));
        check(a);
    }

    @Test void parallelPrefixAndRareBuckets() {
        String prefix = "customer/".repeat(8);
        String[] keys = new String[100003];
        Arrays.setAll(keys, i -> prefix + (i % 37));
        // One chunk changes the common prefix, another changes the high byte.
        keys[51234] = prefix;
        keys[91111] = prefix + "\u0100";
        keys[31] = prefix + "\0";
        check(keys);

        // Exercise large, nonzero-offset subranges and stable placement across chunks.
        Arrays.setAll(keys, i -> i % 7 == 0 ? "a" : "z" + prefix + (i % 257));
        check(keys);
    }

    @Test void customOrderingStaysSeparate() {
        List<String> values = new ArrayList<>(Collections.nCopies(500, "b"));
        values.add("A");
        assertEquals("b", IndexSort.sort(values, Comparator.reverseOrder()).get(0));
        assertEquals("A", IndexSort.sort(values).get(0));
    }
}
