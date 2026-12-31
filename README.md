# IndexSort 3.0.0

IndexSort sorts signed Java `int[]` values into a **new array**, leaving the input untouched. It selects a strategy from the size, order and range of the data. Java 17 or later. No runtime dependencies. [MIT license](LICENSE).

## Install

**Release status** — local build. Maven Central publication is pending. Until publication, build from the repository root with JDK 17 and Maven 3.9.x to install the library into your local Maven repository.

```sh
mvn clean install
```

Add the dependency to the consuming project's POM.

```xml
<dependency>
  <groupId>io.github.divvision33</groupId>
  <artifactId>indexsort</artifactId>
  <version>3.0.0</version>
</dependency>
```

For Gradle Kotlin DSL, use `implementation("io.github.divvision33:indexsort:3.0.0")` and enable `mavenLocal()` while testing a local build.

## Use

```java
import io.github.divvision33.indexsort.IndexSort;
import java.util.Arrays;

public class Example {
    public static void main(String[] args) {
        int[] input = {42, -7, Integer.MAX_VALUE, 42, 0};
        int[] sorted = IndexSort.sort(input);
        System.out.println(Arrays.toString(sorted));
        // [-7, 0, 42, 42, 2147483647]
    }
}
```

Empty, singleton and already sorted arrays also return new arrays. Null throws `NullPointerException`. All signed int values are supported. There are no overloads for floating point, long or object arrays. Callers must avoid modifying the input during sorting.

For radix tuning, import `io.github.divvision33.indexsort.IndexSortAlgo` and call `new IndexSortAlgo(11).indexSort(input)`. The constructor accepts 4–16 bits per digit. Most callers can use `IndexSort.sort(input)` directly.

## How it works

IndexSort first decides whether it needs to sort at all. For larger inputs it checks the order and finds the minimum and maximum in one scan. The range is the number of possible integers between those bounds, including both endpoints.

```mermaid
flowchart TD
    A["Input array"] --> B{"128 values or fewer?"}
    B -->|Yes| C["Copy and use Arrays.sort"]
    B -->|No| D["Scan for order, minimum and maximum"]
    D --> E{"Already sorted?"}
    E -->|Yes| F["Copy the input"]
    E -->|No| G{"Range at most 4 times the length<br/>and at most 1,048,576?"}
    G -->|Yes| H["Count values and write them in order"]
    G -->|No| I{"At least 1,048,576 values?"}
    I -->|No| J["Sort by digit in one chunk"]
    I -->|Yes| K["Sort by digit in up to 8 parallel chunks"]
    C --> L["Return a sorted copy"]
    F --> L
    H --> L
    J --> L
    K --> L
```

**Counting sort.** Imagine 1,000 readings between −2 and 2. Only five counters are needed. Subtracting the minimum maps −2 to slot 0 and 2 to slot 4. If slot 0 contains 12, the output begins with twelve copies of −2. This also works for large numbers that are close together.

**Radix sort.** Widely spaced values can make a counter for every possible value impractical. IndexSort subtracts the minimum and groups the resulting keys by one digit at a time, starting with the least significant. The default eight-bit digit needs only 256 counters per chunk. A digit shared by every value requires no rearrangement.

For example, using decimal digits of the translated keys for readability, the ones pass puts 21 before 12 and 22. The tens pass moves 12 to the front while keeping 21 before 22. Preserving order within each digit makes the passes work together.

```text
Input       22  12  21
Ones        21  22  12
Tens        12  21  22
```

**Parallel sorting.** Each chunk counts its digits independently. The counts determine where each chunk writes its values in the output. Earlier chunks get the earlier positions for each digit, preserving order without workers writing to the same slot.

Default radix width is eight bits. For 17–24 significant bits and at least 8,192 items, the implementation balances those bits across three passes. These thresholds are heuristics. The implementation adapts to JVM parallelism, without probing the CPU cache. [Digit-width measurements](benchmark/widths.csv) compare 7, 8, 11 and 16 bits.

With fixed-width keys, bounded chunks and the counting threshold, time and extra space are O(n). Counting uses one output and at most 4 MiB of counters. Radix uses up to two n-element buffers beyond the input plus one histogram per chunk. At 100 million values the input and two buffers alone occupy about 1.12 GiB. Allow headroom for garbage collection.

## Benchmarks

The suite covers 385 cases across 11 implementations, seven input sizes and five data distributions. On this machine, IndexSort averaged **571 ms** for 100 million random integers. Java parallel sort averaged 1,681 ms and fastutil parallel radix averaged 1,228 ms. IndexSort allocated about 763 MiB per operation on that input, roughly twice the fastutil figure.

At one million sparse values, fastutil parallel radix averaged 7.69 ms and IndexSort 7.95 ms. The small gap is inconclusive. At ten million sparse values IndexSort averaged 39.0 ms versus 88.1 ms for fastutil parallel radix. The 1,048,576-element parallel threshold falls between those sizes.

### Reading the tables

Each cell is JMH mean time for one sorted copy. Lower is better. Bold marks the smallest observed mean, without a statistical significance claim. Units change from milliseconds to microseconds for small inputs.

| Label | Implementation |
|---|---|
| IndexSort | 3.0.0 default settings |
| JDK / JDK ∥ | Java 17 Arrays.sort / Arrays.parallelSort |
| FU R / FU R ∥ | fastutil-core 8.5.18 IntArrays.radixSort / parallelRadixSort |
| FU Q / FU Q ∥ | fastutil-core 8.5.18 quickSort / parallelQuickSort |
| HPPC | HPPC 0.10.0 QuickSort with index comparator |
| Eclipse | Eclipse Collections 11.1.0 IntQuickSort with primitive comparator |
| Colt | Colt 1.2.0 Sorting.mergeSort |
| Fixed | Local four-pass radix baseline with a single histogram scan |

<!-- results -->

#### 100,000,000 integers · ms per sort

| Input | IndexSort | JDK | JDK ∥ | FU R | FU R ∥ | FU Q | FU Q ∥ | HPPC | Eclipse | Colt | Fixed |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| random | **571.4** | 8112 | 1681 | 2924 | 1228 | 11,683 | 2439 | 9882 | 11,974 | 10,466 | 1109 |
| sparse | **374.2** | 4941 | 1155 | 1815 | 1023 | 5500 | 1548 | 6016 | 6871 | 8195 | 1179 |
| dense | **227.1** | 4992 | 1050 | 1887 | 1242 | 5922 | 1596 | 6064 | 7464 | 8515 | 1037 |
| duplicates | **207.1** | 1015 | 459.6 | 968.8 | 950.6 | 1307 | 1032 | 1411 | 1988 | 5142 | 1137 |
| nearly | **582.9** | 3866 | 827.8 | 3531 | 1103 | 2968 | 836.6 | 1888 | 1570 | 3588 | 2483 |

#### 10,000,000 integers · ms per sort

| Input | IndexSort | JDK | JDK ∥ | FU R | FU R ∥ | FU Q | FU Q ∥ | HPPC | Eclipse | Colt | Fixed |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| random | **62.21** | 738.5 | 156 | 432.2 | 136 | 862.4 | 231.3 | 878.5 | 1017 | 922.6 | 93.04 |
| sparse | **39.01** | 482.2 | 120.9 | 138.9 | 88.09 | 568.2 | 166.4 | 533.4 | 770.8 | 760.1 | 102.9 |
| dense | **26.5** | 564.8 | 124.1 | 166.1 | 119.2 | 600.3 | 166.2 | 689.3 | 757.1 | 794.7 | 102.5 |
| duplicates | **23.34** | 91.33 | 43.49 | 93.34 | 97.4 | 124.3 | 119 | 139.8 | 196.5 | 469.2 | 110.8 |
| nearly | **55.37** | 316.1 | 79.54 | 352.6 | 121.8 | 269 | 80.34 | 167.3 | 138.9 | 274.6 | 219.5 |

#### 1,000,000 integers · ms per sort

| Input | IndexSort | JDK | JDK ∥ | FU R | FU R ∥ | FU Q | FU Q ∥ | HPPC | Eclipse | Colt | Fixed |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| random | 10.35 | 65.78 | 14.34 | 26.76 | 10.5 | 86.28 | 20.54 | 75.6 | 90.78 | 84.75 | **7.811** |
| sparse | 7.947 | 52.92 | 13.68 | 12.52 | **7.685** | 61.34 | 17.12 | 62.69 | 68.35 | 78.7 | 8.519 |
| dense | **3.21** | 58.89 | 15.61 | 14.5 | 10.65 | 71.55 | 17.4 | 64.91 | 85.58 | 78.79 | 8.837 |
| duplicates | **2.003** | 9.594 | 3.918 | 9.24 | 10.84 | 13.88 | 13.11 | 13.49 | 17.88 | 45.24 | 9.795 |
| nearly | **5.073** | 29.62 | 7.637 | 37.72 | 13.57 | 24.81 | 7.386 | 14.96 | 9.849 | 25.53 | 21.24 |

#### 100,000 integers · ms per sort

| Input | IndexSort | JDK | JDK ∥ | FU R | FU R ∥ | FU Q | FU Q ∥ | HPPC | Eclipse | Colt | Fixed |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| random | 1.047 | 5.381 | 1.89 | 4.412 | 4.551 | 7.144 | 2.127 | 6.949 | 7.286 | 6.622 | **0.7918** |
| sparse | **0.8183** | 5.401 | 1.663 | 4.203 | 4.597 | 7.278 | 2.128 | 7.012 | 7.542 | 6.747 | 0.8791 |
| dense | **0.7477** | 5.488 | 1.705 | 4.555 | 4.649 | 7.001 | 2.196 | 6.487 | 7.141 | 6.739 | 0.887 |
| duplicates | **0.1884** | 1.104 | 0.5221 | 0.9743 | 1.104 | 1.266 | 1.106 | 1.349 | 1.935 | 3.912 | 1.014 |
| nearly | **0.4362** | 2.333 | 0.8116 | 3.616 | 2.696 | 2.253 | 0.8741 | 1.362 | 0.8716 | 1.892 | 1.212 |

#### 10,000 integers · µs per sort

| Input | IndexSort | JDK | JDK ∥ | FU R | FU R ∥ | FU Q | FU Q ∥ | HPPC | Eclipse | Colt | Fixed |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| random | 105 | 410.7 | 288.6 | 270 | 369.6 | 564.9 | 454.6 | 530.4 | 614.8 | 553.6 | **77.95** |
| sparse | **84.26** | 441.7 | 197.4 | 319.1 | 420.6 | 589.9 | 406.9 | 541.1 | 618.7 | 543.6 | 86.53 |
| dense | **74.32** | 493.2 | 293.9 | 437.9 | 544.2 | 624.9 | 471.9 | 550.7 | 641.6 | 551.3 | 88.85 |
| duplicates | **17.14** | 130.9 | 120.3 | 92.8 | 210.3 | 156 | 121.2 | 154.1 | 226.1 | 354.6 | 104.1 |
| nearly | **43.04** | 123.1 | 90.89 | 322.3 | 435.2 | 182.1 | 114.1 | 121.8 | 65.03 | 159 | 113.1 |

#### 1,000 integers · µs per sort

| Input | IndexSort | JDK | JDK ∥ | FU R | FU R ∥ | FU Q | FU Q ∥ | HPPC | Eclipse | Colt | Fixed |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| random | 12.18 | 15.74 | 15.85 | 34.62 | 39.8 | 34.38 | 39.78 | 29.69 | 32.14 | 26.64 | **9.228** |
| sparse | **9.256** | 20.26 | 20.35 | 35.92 | 42.11 | 40.95 | 35.82 | 20.1 | 27.65 | 29.63 | 9.731 |
| dense | **4.058** | 19.09 | 18.62 | 32.32 | 32.16 | 37.26 | 31.16 | 18.46 | 35 | 26.8 | 9.278 |
| duplicates | **1.688** | 3.546 | 3.414 | 7.395 | 7.599 | 6.947 | 9.256 | 5.879 | 8.518 | 15.71 | 10.18 |
| nearly | **4.161** | 4.608 | 4.981 | 11.67 | 10.98 | 11.87 | 11.6 | 10.33 | 5.181 | 10.56 | 9.676 |

#### 100 integers · µs per sort

| Input | IndexSort | JDK | JDK ∥ | FU R | FU R ∥ | FU Q | FU Q ∥ | HPPC | Eclipse | Colt | Fixed |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| random | 1.072 | 1.082 | 1.123 | 1.707 | 1.774 | 1.718 | 1.671 | 1.099 | 1.097 | **0.9543** | 1.42 |
| sparse | **0.8504** | 0.9364 | 0.9478 | 1.514 | 1.501 | 1.425 | 1.44 | 1.218 | 0.9727 | 0.9147 | 1.639 |
| dense | 1.021 | 1.044 | 1.014 | 1.311 | 1.273 | 1.292 | 1.26 | **0.9333** | 1.057 | 0.9646 | 1.649 |
| duplicates | 0.6128 | 0.6136 | 0.6077 | 0.71 | 0.7414 | 0.6869 | 0.7169 | **0.449** | 0.6979 | 0.8554 | 2.099 |
| nearly | 0.2343 | **0.2339** | 0.241 | 0.7598 | 0.8211 | 0.781 | 0.8074 | 0.5332 | 0.4233 | 0.4524 | 1.938 |

#### Approximate Java allocation per sort at 100 million integers (MiB)

| Input | IndexSort | JDK | JDK ∥ | FU R | FU R ∥ |
|---|---:|---:|---:|---:|---:|
| random | 763.0 | 381.5 | 768.5 | 381.5 | 384.6 |
| sparse | 763.0 | 381.5 | 767.6 | 381.5 | 384.7 |
| dense | 381.7 | 381.5 | 768.2 | 381.5 | 381.5 |
| duplicates | 381.5 | 381.5 | 767.1 | 381.5 | 381.5 |
| nearly | 763.0 | 387.7 | 783.2 | 381.5 | 381.6 |

<!-- end results -->

### Method and limitations

* JMH 1.37, Corretto 17.0.21, x86-64 macOS, 12 logical CPUs, 16 GiB RAM. One caller thread, default common pool settings, 4 GiB maximum heap. Parallel algorithms may use additional workers.
* Each combination has one JVM fork, two 100 ms warmup iterations (one at 100 million) and three 150 ms measurement iterations. Long operations run to completion. The GC profiler reports allocated bytes per operation, which differ from peak live memory. The measured operation includes output allocation and cloning for in-place competitors. Generation is outside the timer.
* One seeded array per size and distribution, reused across iterations. Random uses signed 32-bit values. Sparse uses 32,768 nonnegative multiples of 65,536. Dense samples uniformly from zero to min(n, 65,536) exclusive. Duplicates uses eight keys. Nearly starts ascending with floor(n/100) random swaps.
* These are short, single-machine measurements. JIT compilation, other build activity, GC and data reuse can affect rankings. The three measurements share one fork. Use the [iteration times, JMH errors and allocation data](benchmarks/summary.csv) to assess variability. Repeat on your target systems before making performance claims.

## Build, test and reproduce

```sh
mvn clean install
mvn -f benchmarks/pom.xml clean package
java -cp benchmarks/target/benchmarks.jar io.github.divvision33.indexsort.Competitors
sh benchmarks/run.sh
python3 benchmarks/report.py
```

The main build runs JUnit checks against Arrays.sort, including signed extremes, duplicates, randomized arrays, parallel chunk boundaries, all supported digit widths, argument validation and input preservation. The competitor check compares seven adapters with Arrays.sort across 140 cases. The separate benchmark project depends on the locally installed library. Its dependencies are excluded from the release. The CI workflow builds and checks both projects on Linux, Windows and macOS with JDKs 17 and 21.

The suite needs a POSIX shell, several GB of free memory and several minutes. The report generator uses Python 3.8+ and replaces the generated tables in this README. Running the full suite replaces the seven JSON files in benchmarks. For one longer comparison use the following command.

```sh
java -jar benchmarks/target/benchmarks.jar SortBenchmark -p n=1000000 -p type=random -p method=v3,jdk,parallel,fuRadix,fuParallelRadix -f 3 -wi 5 -w 1s -i 10 -r 1s -prof gc
```
