package io.github.divvision33.indexsort;

import it.unimi.dsi.fastutil.ints.IntArrays;
import java.util.Arrays;
import com.carrotsearch.hppc.sorting.QuickSort;
import org.eclipse.collections.impl.utility.primitive.IntQuickSort;

public final class Competitors {
    static int[] sort(String method, int[] input) {
        int[] copy = input.clone();
        switch (method) {
            case "fuRadix": IntArrays.radixSort(copy); break;
            case "fuParallelRadix": IntArrays.parallelRadixSort(copy); break;
            case "fuQuick": IntArrays.quickSort(copy); break;
            case "fuParallelQuick": IntArrays.parallelQuickSort(copy); break;
            case "hppc": QuickSort.sort(copy, (i, j) -> Integer.compare(copy[i], copy[j])); break;
            case "eclipse": IntQuickSort.sort(copy, 0, copy.length - 1, Integer::compare); break;
            case "coltMerge": cern.colt.Sorting.mergeSort(copy, 0, copy.length); break;
            default: throw new IllegalArgumentException(method);
        }
        return copy;
    }

    public static void main(String[] args) {
        for (int n : new int[] {1, 100, 10000, 1000000}) {
            for (String type : Bench.TYPES) {
                int[] a = Bench.data(n, type);
                int[] expected = a.clone();
                Arrays.sort(expected);
                for (String name : new String[]{"fuRadix","fuParallelRadix","fuQuick",
                        "fuParallelQuick","hppc","eclipse","coltMerge"}) {
                    if (!Arrays.equals(expected, sort(name, a)))
                        throw new AssertionError(name + " " + n + " " + type);
                }
            }
        }
        System.out.println("140 competitor checks passed");
    }
}
