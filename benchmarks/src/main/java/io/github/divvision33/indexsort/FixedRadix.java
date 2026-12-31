package io.github.divvision33.indexsort;


class FixedRadix {
    static int[] sort(int[] input) {
        int[] a = input, b = new int[a.length], temp = new int[a.length];
        int[] counts = new int[1024];
        for (int x : a) {
            counts[x & 255]++;
            counts[256 + ((x >>> 8) & 255)]++;
            counts[512 + ((x >>> 16) & 255)]++;
            counts[768 + ((x >>> 24) ^ 128)]++;
        }
        for (int shift = 0; shift < 32; shift += 8) {
            int base = shift * 32, offset = 0;
            for (int i = base; i < base + 256; i++) {
                int n = counts[i];
                counts[i] = offset;
                offset += n;
            }
            int mask = shift == 24 ? 128 : 0;
            for (int x : a) b[counts[base + (((x >>> shift) & 255) ^ mask)]++] = x;
            a = b;
            b = temp;
            temp = a;
        }
        return a;
    }
}
