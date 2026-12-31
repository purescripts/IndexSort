package io.github.divvision33.indexsort;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/** Sorted copies of arrays and lists. */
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

    /**
     * Returns a stable, mutable copy in natural order.
     * @param <T> comparable element type
     * @param input list with mutually comparable, non-null elements
     * @return a new array-backed list
     */
    public static <T extends Comparable<? super T>> List<T> sort(List<? extends T> input) {
        ArrayList<T> copy = new ArrayList<>(input);
        if (!copy.isEmpty() && copy.get(0) instanceof String) {
            String[] strings = copy.toArray(String[]::new);
            StringRadix.sort(strings);
            // All returned elements came from this same list.
            for (int i = 0; i < strings.length; i++) {
                @SuppressWarnings("unchecked") T value = (T) strings[i];
                copy.set(i, value);
            }
        } else {
            DateRadix.sort(copy, Function.identity());
        }
        return copy;
    }

    /**
     * Returns a stable, mutable copy in the specified order.
     * @param <T> element type
     * @param input list to copy
     * @param order comparator that defines ordering and null handling
     * @return a new array-backed list
     */
    public static <T> List<T> sort(List<? extends T> input, Comparator<? super T> order) {
        List<T> copy = new ArrayList<>(input);
        copy.sort(Objects.requireNonNull(order));
        return copy;
    }

    /**
     * Sorts a list by a naturally ordered key, preserving ties.
     * @param <T> element type
     * @param <K> comparable key type
     * @param input list to copy
     * @param key function returning a non-null sort key
     * @return a new mutable list
     */
    public static <T, K extends Comparable<? super K>> List<T> sortBy(
            List<? extends T> input, Function<? super T, ? extends K> key) {
        List<T> copy = new ArrayList<>(input);
        DateRadix.sort(copy, Objects.requireNonNull(key));
        return copy;
    }

    /**
     * Returns a stable copy of an object array in natural order.
     * @param <T> comparable element type
     * @param input array with mutually comparable, non-null elements
     * @return a new sorted array
     */
    public static <T extends Comparable<? super T>> T[] sort(T[] input) {
        T[] copy = input.clone();
        if (copy instanceof String[] strings) StringRadix.sort(strings);
        else DateRadix.sort(Arrays.asList(copy), Function.identity());
        return copy;
    }

    /**
     * Sorts an array by a naturally ordered key, preserving ties.
     * @param <T> element type
     * @param <K> comparable key type
     * @param input array to copy
     * @param key function returning a non-null sort key
     * @return a new sorted array
     */
    public static <T, K extends Comparable<? super K>> T[] sortBy(
            T[] input, Function<? super T, ? extends K> key) {
        T[] copy = input.clone();
        DateRadix.sort(Arrays.asList(copy), Objects.requireNonNull(key));
        return copy;
    }
}
