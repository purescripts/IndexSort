# IndexSort 3.0 measurements

Corretto 17.0.21 on an x86-64 Mac with 12 logical CPUs, 16 GiB RAM,
32 KiB L1 data cache and 256 KiB L2 cache. The main trial used a 4 GiB heap.

## Median elapsed milliseconds

Each method returns a fresh array. Times include copying or allocating output.
Input generation, reference sorting and exact result checking are outside the
timer. Bold marks the lowest measured time per row. A dash means skipped.
Small differences may be noise.

| Integers | Input | 3.0 | Previous | 2013 | Fixed radix | Arrays.sort | Arrays.parallelSort |
|---:|:---|---:|---:|---:|---:|---:|---:|
| 100 | random | 0.0021 | 0.0016 | — | **0.0014** | 0.0021 | 0.0022 |
| 100 | sparse | 0.0019 | 0.0018 | — | **0.0016** | 0.0019 | 0.0020 |
| 100 | dense | 0.0017 | **0.0007** | 0.0014 | 0.0017 | 0.0017 | 0.0018 |
| 100 | duplicates | 0.0013 | **0.0005** | 0.0011 | 0.0017 | 0.0013 | 0.0014 |
| 100 | nearly | 0.0011 | **0.0007** | 0.0014 | 0.0016 | 0.0011 | 0.0012 |
| 1,000 | random | 0.0577 | **0.0123** | — | 0.0124 | 0.0268 | 0.0260 |
| 1,000 | sparse | 0.0499 | 0.0107 | — | **0.0091** | 0.0246 | 0.0249 |
| 1,000 | dense | 0.0083 | **0.0080** | 0.0189 | 0.0096 | 0.0273 | 0.0279 |
| 1,000 | duplicates | 0.0021 | **0.0019** | 0.0077 | 0.0107 | 0.0039 | 0.0042 |
| 1,000 | nearly | **0.0041** | 0.0041 | 0.0122 | 0.0098 | 0.0056 | 0.0060 |
| 10,000 | random | 0.1167 | 0.0847 | — | **0.0713** | 0.4087 | 0.3591 |
| 10,000 | sparse | **0.0794** | 0.1064 | — | 0.0821 | 0.4340 | 0.2511 |
| 10,000 | dense | 0.0914 | **0.0852** | 0.2458 | 0.1067 | 0.4227 | 0.3516 |
| 10,000 | duplicates | 0.0308 | **0.0294** | 0.1349 | 0.1193 | 0.1112 | 0.1125 |
| 10,000 | nearly | **0.0637** | 0.0640 | 0.5123 | 0.1426 | 0.1281 | 0.1164 |
| 100,000 | random | 1.1760 | 1.1476 | — | **0.9812** | 5.2670 | 1.3980 |
| 100,000 | sparse | 1.0147 | 1.2000 | — | **0.8465** | 5.1197 | 1.3114 |
| 100,000 | dense | 0.6933 | **0.6724** | 2.7097 | 0.7977 | 5.1261 | 1.2109 |
| 100,000 | duplicates | 0.1752 | **0.1599** | 0.6934 | 0.9059 | 0.9784 | 0.6406 |
| 100,000 | nearly | **0.3742** | 0.3799 | 1.6801 | 1.1657 | 1.9105 | 0.6007 |
| 1,000,000 | random | 10.5625 | 9.9159 | — | **7.7579** | 62.7829 | 10.3503 |
| 1,000,000 | sparse | **7.8370** | 10.5282 | — | 8.8123 | 51.9217 | 9.0184 |
| 1,000,000 | dense | 2.8263 | **2.5029** | 37.7277 | 8.4499 | 59.0525 | 10.6556 |
| 1,000,000 | duplicates | 1.8925 | **1.7326** | 7.0770 | 9.3458 | 9.3353 | 3.0526 |
| 1,000,000 | nearly | **4.3255** | 4.6165 | 49.5057 | 18.6726 | 28.8608 | 4.7705 |
| 10,000,000 | random | **83.0773** | 113.6915 | — | 104.9665 | 782.1501 | 141.3746 |
| 10,000,000 | sparse | **64.1053** | 141.1664 | — | 114.1569 | 466.4548 | 117.0727 |
| 10,000,000 | dense | 37.0366 | **34.2333** | — | 116.5553 | 514.0263 | 124.7002 |
| 10,000,000 | duplicates | 34.2159 | **33.0528** | — | 131.7884 | 106.0674 | 60.9598 |
| 10,000,000 | nearly | **77.5918** | 261.3723 | — | 261.3460 | 301.7862 | 87.6521 |
| 100,000,000 | random | 840.4220 | 1035.9224 | — | **816.4835** | 8486.4756 | 1653.7448 |
| 100,000,000 | sparse | **336.6278** | 1165.4212 | — | 883.9435 | 4681.6125 | 890.9765 |
| 100,000,000 | dense | 240.2784 | **209.2493** | — | 861.6981 | 4838.6478 | 917.2469 |
| 100,000,000 | duplicates | 195.1543 | **183.0483** | — | 994.2143 | 1039.3870 | 395.2350 |
| 100,000,000 | nearly | **539.6926** | 2278.1548 | — | 2055.7821 | 3128.4131 | 662.1775 |

## Protocol and limitations

One warmed JVM, seeded data, shuffled method order, 15 trials per method
through 100,000 elements, three at one million and one each at 10 and 100
million. Each size and distribution reused the same input. Large results are
exploratory. JVM compilation, allocation, garbage collection and system load
can affect them. The harness checks each output against Arrays.sort.

Random uses signed 32-bit values. Sparse uses 32,768 possible multiples of
65,536. Dense draws from zero through min(n, 65,536) minus one. Duplicates
uses eight keys. Nearly sorted starts in ascending order and performs n/100
random swaps. The 2013 implementation from commit 085dfdc excludes signed
random and sparse inputs and is capped at one million elements to bound
object allocations. Its time includes finding the maximum. Fixed radix uses
four byte passes and collects all four histograms in one scan.

[Raw trials](benchmark/results.csv) · [Digit width trials](benchmark/widths.csv)
