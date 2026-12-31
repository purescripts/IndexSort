package io.github.divvision33.indexsort;

import java.util.Arrays;
import java.util.Random;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class IndexSortTest {
    private static final IndexSortAlgo SORT = new IndexSortAlgo();
    private static int cases;

    private static void check(int[] input) {
        int[] original = input.clone();
        int[] expected = input.clone();
        Arrays.sort(expected);
        int max = expected.length == 0 ? 0 : expected[expected.length - 1];
        for (int[] result : new int[][] {IndexSort.sort(input), SORT.indexSort(input, max)}) {
            if (result == input || !Arrays.equals(input, original)
                    || !Arrays.equals(expected, result) || !SORT.isSorted(result)) {
                throw new AssertionError("Failed case " + cases);
            }
        }
        cases++;
    }

    @Test
    void validateArguments() {
        assertThrows(NullPointerException.class, () -> IndexSort.sort((int[]) null));
        assertThrows(IllegalArgumentException.class, () -> new IndexSortAlgo(3));
        assertThrows(IllegalArgumentException.class, () -> new IndexSortAlgo(17));
        assertFalse(SORT.isSorted(new int[]{2, 1}));
    }

    @Test
    void verifySorts() {
        Random r = new Random(42);
        check(new int[0]);
        check(new int[] {Integer.MAX_VALUE});
        check(new int[1000000]);
        for (int span : new int[] {1027, 1028, 255, 256, 65535, 65536, 16777215, 16777216}) {
            int[] a = new int[257];
            for (int i = 0; i < a.length; i++) a[i] = Integer.MAX_VALUE - r.nextInt(span);
            a[0] = Integer.MAX_VALUE;
            a[1] = Integer.MAX_VALUE - span;
            check(a);
        }
        for (int k = 0; k < 5000; k++) {
            int[] a = new int[k % 513];
            for (int i = 0; i < a.length; i++) {
                a[i] = k % 2 == 0 ? r.nextInt() : Integer.MIN_VALUE + r.nextInt(21);
            }
            if (a.length > 2 && k % 3 == 0) {
                a[0] = Integer.MIN_VALUE;
                a[1] = Integer.MAX_VALUE;
            }
            check(a);
        }
        for (int n : new int[] {8192, 1048575, 1048576, 1048579}) {
            int[] a = new int[n];
            for (int i = 0; i < n; i++) a[i] = r.nextInt();
            check(a);
            for (int i = 0; i < n; i++) a[i] = r.nextInt(32768) << 16;
            check(a);
            for (int i = 0; i < n; i++) a[i] = r.nextInt(1 << 21);
            check(a);
            Arrays.sort(a);
            check(a);
        }
        int[] signed = new int[1048579];
        for (int i = 0; i < signed.length; i++) signed[i] = r.nextInt();
        int[] expected = signed.clone();
        Arrays.sort(expected);
        for (int width = 4; width <= 16; width++) {
            if (!Arrays.equals(expected, new IndexSortAlgo(width).indexSort(signed)))
                throw new AssertionError("Width " + width);
        }
        System.out.println(cases + " cases passed for both overloads");
    }
}
