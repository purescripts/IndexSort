# IndexSort performance benchmarks

[Back to the README](README.md) · [Download the measurements](benchmarks/summary.csv) · [Reproduce the results](#build-test-and-reproduce)

[String sorting](#string-sorting) has a separate set of 50 measurements.

## Integer sorting

The integer suite covers 385 cases across 11 implementations, seven array sizes and five input distributions. Each case measures the time to produce a sorted copy, including the cost of copying for in-place sorts.

## Reading the tables

Timing cells show JMH means. Lower is better. Bold marks the smallest observed mean, without a statistical significance claim. Units change from milliseconds to microseconds for small inputs.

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

## Results

<!-- results -->

### 100,000,000 integers · ms per sort

| Input | IndexSort | JDK | JDK ∥ | FU R | FU R ∥ | FU Q | FU Q ∥ | HPPC | Eclipse | Colt | Fixed |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| random | **571.4** | 8112 | 1681 | 2924 | 1228 | 11,683 | 2439 | 9882 | 11,974 | 10,466 | 1109 |
| sparse | **374.2** | 4941 | 1155 | 1815 | 1023 | 5500 | 1548 | 6016 | 6871 | 8195 | 1179 |
| dense | **227.1** | 4992 | 1050 | 1887 | 1242 | 5922 | 1596 | 6064 | 7464 | 8515 | 1037 |
| duplicates | **207.1** | 1015 | 459.6 | 968.8 | 950.6 | 1307 | 1032 | 1411 | 1988 | 5142 | 1137 |
| nearly | **582.9** | 3866 | 827.8 | 3531 | 1103 | 2968 | 836.6 | 1888 | 1570 | 3588 | 2483 |

### 10,000,000 integers · ms per sort

| Input | IndexSort | JDK | JDK ∥ | FU R | FU R ∥ | FU Q | FU Q ∥ | HPPC | Eclipse | Colt | Fixed |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| random | **62.21** | 738.5 | 156 | 432.2 | 136 | 862.4 | 231.3 | 878.5 | 1017 | 922.6 | 93.04 |
| sparse | **39.01** | 482.2 | 120.9 | 138.9 | 88.09 | 568.2 | 166.4 | 533.4 | 770.8 | 760.1 | 102.9 |
| dense | **26.5** | 564.8 | 124.1 | 166.1 | 119.2 | 600.3 | 166.2 | 689.3 | 757.1 | 794.7 | 102.5 |
| duplicates | **23.34** | 91.33 | 43.49 | 93.34 | 97.4 | 124.3 | 119 | 139.8 | 196.5 | 469.2 | 110.8 |
| nearly | **55.37** | 316.1 | 79.54 | 352.6 | 121.8 | 269 | 80.34 | 167.3 | 138.9 | 274.6 | 219.5 |

### 1,000,000 integers · ms per sort

| Input | IndexSort | JDK | JDK ∥ | FU R | FU R ∥ | FU Q | FU Q ∥ | HPPC | Eclipse | Colt | Fixed |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| random | 10.35 | 65.78 | 14.34 | 26.76 | 10.5 | 86.28 | 20.54 | 75.6 | 90.78 | 84.75 | **7.811** |
| sparse | 7.947 | 52.92 | 13.68 | 12.52 | **7.685** | 61.34 | 17.12 | 62.69 | 68.35 | 78.7 | 8.519 |
| dense | **3.21** | 58.89 | 15.61 | 14.5 | 10.65 | 71.55 | 17.4 | 64.91 | 85.58 | 78.79 | 8.837 |
| duplicates | **2.003** | 9.594 | 3.918 | 9.24 | 10.84 | 13.88 | 13.11 | 13.49 | 17.88 | 45.24 | 9.795 |
| nearly | **5.073** | 29.62 | 7.637 | 37.72 | 13.57 | 24.81 | 7.386 | 14.96 | 9.849 | 25.53 | 21.24 |

### 100,000 integers · ms per sort

| Input | IndexSort | JDK | JDK ∥ | FU R | FU R ∥ | FU Q | FU Q ∥ | HPPC | Eclipse | Colt | Fixed |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| random | 1.047 | 5.381 | 1.89 | 4.412 | 4.551 | 7.144 | 2.127 | 6.949 | 7.286 | 6.622 | **0.7918** |
| sparse | **0.8183** | 5.401 | 1.663 | 4.203 | 4.597 | 7.278 | 2.128 | 7.012 | 7.542 | 6.747 | 0.8791 |
| dense | **0.7477** | 5.488 | 1.705 | 4.555 | 4.649 | 7.001 | 2.196 | 6.487 | 7.141 | 6.739 | 0.887 |
| duplicates | **0.1884** | 1.104 | 0.5221 | 0.9743 | 1.104 | 1.266 | 1.106 | 1.349 | 1.935 | 3.912 | 1.014 |
| nearly | **0.4362** | 2.333 | 0.8116 | 3.616 | 2.696 | 2.253 | 0.8741 | 1.362 | 0.8716 | 1.892 | 1.212 |

### 10,000 integers · µs per sort

| Input | IndexSort | JDK | JDK ∥ | FU R | FU R ∥ | FU Q | FU Q ∥ | HPPC | Eclipse | Colt | Fixed |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| random | 105 | 410.7 | 288.6 | 270 | 369.6 | 564.9 | 454.6 | 530.4 | 614.8 | 553.6 | **77.95** |
| sparse | **84.26** | 441.7 | 197.4 | 319.1 | 420.6 | 589.9 | 406.9 | 541.1 | 618.7 | 543.6 | 86.53 |
| dense | **74.32** | 493.2 | 293.9 | 437.9 | 544.2 | 624.9 | 471.9 | 550.7 | 641.6 | 551.3 | 88.85 |
| duplicates | **17.14** | 130.9 | 120.3 | 92.8 | 210.3 | 156 | 121.2 | 154.1 | 226.1 | 354.6 | 104.1 |
| nearly | **43.04** | 123.1 | 90.89 | 322.3 | 435.2 | 182.1 | 114.1 | 121.8 | 65.03 | 159 | 113.1 |

### 1,000 integers · µs per sort

| Input | IndexSort | JDK | JDK ∥ | FU R | FU R ∥ | FU Q | FU Q ∥ | HPPC | Eclipse | Colt | Fixed |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| random | 12.18 | 15.74 | 15.85 | 34.62 | 39.8 | 34.38 | 39.78 | 29.69 | 32.14 | 26.64 | **9.228** |
| sparse | **9.256** | 20.26 | 20.35 | 35.92 | 42.11 | 40.95 | 35.82 | 20.1 | 27.65 | 29.63 | 9.731 |
| dense | **4.058** | 19.09 | 18.62 | 32.32 | 32.16 | 37.26 | 31.16 | 18.46 | 35 | 26.8 | 9.278 |
| duplicates | **1.688** | 3.546 | 3.414 | 7.395 | 7.599 | 6.947 | 9.256 | 5.879 | 8.518 | 15.71 | 10.18 |
| nearly | **4.161** | 4.608 | 4.981 | 11.67 | 10.98 | 11.87 | 11.6 | 10.33 | 5.181 | 10.56 | 9.676 |

### 100 integers · µs per sort

| Input | IndexSort | JDK | JDK ∥ | FU R | FU R ∥ | FU Q | FU Q ∥ | HPPC | Eclipse | Colt | Fixed |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| random | 1.072 | 1.082 | 1.123 | 1.707 | 1.774 | 1.718 | 1.671 | 1.099 | 1.097 | **0.9543** | 1.42 |
| sparse | **0.8504** | 0.9364 | 0.9478 | 1.514 | 1.501 | 1.425 | 1.44 | 1.218 | 0.9727 | 0.9147 | 1.639 |
| dense | 1.021 | 1.044 | 1.014 | 1.311 | 1.273 | 1.292 | 1.26 | **0.9333** | 1.057 | 0.9646 | 1.649 |
| duplicates | 0.6128 | 0.6136 | 0.6077 | 0.71 | 0.7414 | 0.6869 | 0.7169 | **0.449** | 0.6979 | 0.8554 | 2.099 |
| nearly | 0.2343 | **0.2339** | 0.241 | 0.7598 | 0.8211 | 0.781 | 0.8074 | 0.5332 | 0.4233 | 0.4524 | 1.938 |

### Approximate Java allocation per sort at 100 million integers (MiB)

| Input | IndexSort | JDK | JDK ∥ | FU R | FU R ∥ |
|---|---:|---:|---:|---:|---:|
| random | 763.0 | 381.5 | 768.5 | 381.5 | 384.6 |
| sparse | 763.0 | 381.5 | 767.6 | 381.5 | 384.7 |
| dense | 381.7 | 381.5 | 768.2 | 381.5 | 381.5 |
| duplicates | 381.5 | 381.5 | 767.1 | 381.5 | 381.5 |
| nearly | 763.0 | 387.7 | 783.2 | 381.5 | 381.6 |

<!-- end results -->

## Method and limitations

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

The main build runs JUnit checks against Arrays.sort, including signed extremes, duplicates, randomized arrays, parallel chunk boundaries, all supported digit widths, argument validation and input preservation. The adapter check compares seven adapters with Arrays.sort across 140 cases. The separate benchmark project depends on the locally installed library. Its dependencies are excluded from the release. The CI workflow builds and checks both projects on Linux, Windows and macOS with JDKs 17 and 21.

The suite needs a POSIX shell, several GB of free memory and several minutes. The report generator reads the checked-in strings.json alongside the integer results. It uses Python 3.8+ and replaces the generated tables in this file and the summary in README.md. Running the full suite replaces the seven JSON files in benchmarks. For one longer comparison use the following command.

```sh
java -jar benchmarks/target/benchmarks.jar SortBenchmark -p n=1000000 -p type=random -p method=v3,jdk,parallel,fuRadix,fuParallelRadix -f 3 -wi 5 -w 1s -i 10 -r 1s -prof gc
```

## String sorting

Mean milliseconds per sorted copy, including allocation. Compare the first three methods for arrays and the last two for ArrayList inputs. Each setup checks both IndexSort results against Arrays.sort before timing.

<!-- strings -->

| Strings | Dataset | IndexSort array | Arrays.sort | Arrays.parallelSort | IndexSort list | List.sort |
|---:|---|---:|---:|---:|---:|---:|
| 10,000 | ascii | 0.494 | 1.949 | 0.887 | 0.525 | 1.951 |
| 10,000 | prefix | 1.151 | 2.954 | 1.278 | 1.133 | 2.805 |
| 10,000 | unicode | 0.913 | 2.112 | 0.971 | 1.018 | 2.157 |
| 10,000 | duplicates | 0.296 | 1.209 | 0.578 | 0.338 | 1.143 |
| 10,000 | ordered | 0.095 | 0.115 | 0.095 | 0.128 | 0.116 |
| 250,000 | ascii | 13.681 | 85.536 | 18.734 | 17.333 | 83.785 |
| 250,000 | prefix | 24.218 | 132.360 | 31.446 | 27.071 | 126.253 |
| 250,000 | unicode | 13.164 | 88.605 | 21.676 | 17.343 | 90.946 |
| 250,000 | duplicates | 3.973 | 30.477 | 12.804 | 6.352 | 29.387 |
| 250,000 | ordered | 2.990 | 8.893 | 2.955 | 5.702 | 9.518 |

<!-- end strings -->

Random identifiers use unsigned base-36 longs. Prefix inputs share a 72-character path before the identifier. Unicode inputs add one of eight prefixes, including emoji and combining marks. Duplicates draw from those eight strings alone. Ordered inputs are presorted identifiers. The random seed is 42.

JMH 1.37 used one fork per case, one caller thread, a 2 GiB heap, three 200 ms warmups and five 250 ms measurement iterations on the same Mac as the integer tests. These are workload examples. Differences between short runs can reflect JVM and system noise. The [raw JSON](benchmarks/strings.json) includes iteration timings and GC allocation measurements.

After building the library and benchmark JAR, run from the repository root.

```sh
java -jar benchmarks/target/benchmarks.jar StringBenchmark -foe true -prof gc -rf json -rff benchmarks/strings.json
python3 benchmarks/report.py
```

### Repeat measurements on large string arrays

A separate run compared shared prefixes and mixed Unicode on 250,000 strings across three fresh JVM forks per case. Each fork used four warmups and six timed iterations. Values below are JMH means and reported 99.9% error margins in milliseconds per sorted copy. The comparison covers these two datasets on one machine. Already sorted arrays were effectively tied in the broader run above.

| Input | IndexSort | Arrays.parallelSort |
|---|---:|---:|
| 72-character shared prefix | 23.39 ± 0.59 | 30.53 ± 0.66 |
| Mixed Unicode | 13.85 ± 0.88 | 22.00 ± 3.13 |

[Raw measurements](benchmarks/strings-repeat.json)

```sh
java -jar benchmarks/target/benchmarks.jar 'StringBenchmark.(index|parallel)$' -p n=250000 -p type=prefix,unicode -f 3 -wi 4 -i 6 -foe true -prof gc -rf json -rff benchmarks/strings-repeat.json
```
