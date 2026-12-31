package io.github.divvision33.indexsort;

/** Entry point for adaptive signed integer sorting. */
public final class IndexSort {
    private static final IndexSortAlgo DEFAULT = new IndexSortAlgo();

    private IndexSort() {}

    /**
     * Returns a new array containing the input values in ascending order.
     * @param input signed integers, never modified
     * @return sorted copy, including duplicates
     * @throws NullPointerException if input is null
     */
    public static int[] sort(int[] input) {
        return DEFAULT.indexSort(input);
    }
}
