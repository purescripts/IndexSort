package io.github.divvision33.indexsort;

import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.*;

@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@Fork(value = 1, jvmArgsAppend = "-Xmx4g")
@Warmup(iterations = 2, time = 100, timeUnit = TimeUnit.MILLISECONDS)
@Measurement(iterations = 3, time = 150, timeUnit = TimeUnit.MILLISECONDS)
public class SortBenchmark {
    @Param({"100","1000","10000","100000","1000000","10000000","100000000"})
    public int n;
    @Param({"random","sparse","dense","duplicates","nearly"})
    public String type;
    @Param({"v3","v2","fixed8","jdk","parallel"})
    public String method;
    private int[] input;

    @Setup public void setup() { input = Bench.data(n, type); }

    @Benchmark public int[] sort() {
        return method.equals("v3") ? IndexSort.sort(input) : Bench.run(method, input);
    }
}
