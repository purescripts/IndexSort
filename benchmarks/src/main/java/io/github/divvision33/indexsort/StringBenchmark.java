package io.github.divvision33.indexsort;

import java.util.*;
import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.*;

@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@Fork(value = 1, jvmArgsAppend = "-Xmx2g")
@Warmup(iterations = 3, time = 200, timeUnit = TimeUnit.MILLISECONDS)
@Measurement(iterations = 5, time = 250, timeUnit = TimeUnit.MILLISECONDS)
public class StringBenchmark {
    @Param({"10000","250000"}) public int n;
    @Param({"ascii","prefix","unicode","duplicates","ordered"}) public String type;
    private String[] input;
    private List<String> list;

    @Setup public void setup() {
        Random random = new Random(42);
        input = new String[n];
        String[] words = {"", "山", "ab", "a", "😀", "έ", "é", "é"};
        for (int i = 0; i < n; i++) {
            String id = Long.toUnsignedString(random.nextLong(), 36);
            input[i] = switch (type) {
                case "ascii", "ordered" -> id;
                case "prefix" -> "customer/".repeat(8) + id;
                case "unicode" -> words[random.nextInt(words.length)] + id;
                case "duplicates" -> words[random.nextInt(words.length)];
                default -> throw new IllegalArgumentException();
            };
        }
        if (type.equals("ordered")) Arrays.sort(input);
        list = new ArrayList<>(Arrays.asList(input));
        String[] expected = jdk();
        if (!Arrays.equals(expected, index()) || !Arrays.asList(expected).equals(indexList()))
            throw new AssertionError(type);
    }

    @Benchmark public String[] index() { return IndexSort.sort(input); }
    @Benchmark public List<String> indexList() { return IndexSort.sort(list); }
    @Benchmark public List<String> jdkList() {
        List<String> copy = new ArrayList<>(list);
        copy.sort(null);
        return copy;
    }
    @Benchmark public String[] jdk() {
        String[] copy = input.clone();
        Arrays.sort(copy);
        return copy;
    }
    @Benchmark public String[] parallel() {
        String[] copy = input.clone();
        Arrays.parallelSort(copy);
        return copy;
    }
}
