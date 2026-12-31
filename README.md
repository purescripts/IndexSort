<p align="center">
  <img src="assets/indexsort.png" width="112" alt="IndexSort icon">
</p>

<h1 align="center">IndexSort</h1>

<p align="center">
  <strong>High-performance adaptive sorting for Java, powered by value-based indexing.</strong><br>
  Sort a copy. Keep the original.
</p>

<p align="center">
  3.0.0 · Java 17+ · No runtime dependencies · <a href="LICENSE">MIT license</a><br>
  <a href="#install">Install</a> · <a href="#use">Examples</a> · <a href="BENCHMARKS.md">Benchmarks</a>
</p>

Use one API for primitive `int[]`, object arrays and any Java `List`. Sort values directly or select a key from each record. Equal keys keep their relative order.

```java
int[] sorted = IndexSort.sort(numbers);
List<String> names = IndexSort.sort(customerNames);
List<Event> timeline = IndexSort.sortBy(events, Event::timestamp);
```

- **Integers** — IndexSort chooses a strategy based on input size, order and range. It counts dense values directly and skips constant bytes on the radix path.
- **Strings** — Shared prefixes are scanned once per group. Character indexing preserves Java’s UTF-16 ordering, including emoji and combining marks.
- **Dates and timestamps** — Seven date types support numeric indexing, with nanosecond precision where available and Java’s tie-breaking rules for time zones.
- **Parallel processing** — Large integer and string sorts can split indexing work across CPU cores automatically.

On a 12-thread Mac running Java 17, sorting a copy of **100 million random integers** averaged **571 ms** with IndexSort and **1,681 ms** with `Arrays.parallelSort`. Performance and memory use vary by workload. [Compare timings, allocations and test conditions](BENCHMARKS.md).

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

### Lists and object arrays

Use `sort` for natural order, pass a comparator for a custom order, or use `sortBy` to select a field. The result of a list call is a new, mutable `ArrayList` even when the input is a `LinkedList`, `List.of(...)` or an unmodifiable view. Copies share the same element objects. Equal keys keep their input order.

```java
import io.github.divvision33.indexsort.IndexSort;
import java.time.LocalDate;
import java.util.*;

class ListExample {
    record Event(String name, LocalDate day) {}

    public static void main(String[] args) {
        var names = new ArrayList<>(List.of("Zoe", "Ada"));
        List<String> sorted = IndexSort.sort(names);

        var dates = new LinkedList<>(List.of(
            LocalDate.of(2026, 6, 15), LocalDate.of(2026, 1, 1)));
        List<LocalDate> chronological = IndexSort.sort(dates);
        List<LocalDate> newestFirst = IndexSort.sort(dates, Comparator.reverseOrder());

        var events = List.of(new Event("Launch", dates.getFirst()),
                             new Event("Planning", dates.getLast()));
        List<Event> byDate = IndexSort.sortBy(events, Event::day);
        String[] words = IndexSort.sort(new String[]{"pear", "apple"});
    }
}
```

Natural order requires non-null, mutually comparable values. For nullable strings, use `IndexSort.sort(names, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))`. The input container must be non-null. To sort long values use `List<Long>` or `Long[]`. Primitive `long[]` is unsupported.

### Date and timestamp sorting

Use `sort` for arrays or lists of dates and `sortBy` for records. Both return a new container and preserve the order of equal keys.

```java
record Reading(Instant time, String label) {}

Instant t = Instant.parse("2026-01-01T00:00:00Z");
Instant[] times = IndexSort.sort(new Instant[]{t.plusNanos(1), t});
List<Reading> readings = List.of(new Reading(t.plusNanos(1), "B"), new Reading(t, "A"));
List<Reading> byTime = IndexSort.sortBy(readings, Reading::time);
```

| Date type | Indexed fields in order of significance |
|---|---|
| LocalDate | Epoch day |
| YearMonth | Year × 12 plus zero-based month |
| java.util.Date | Epoch milliseconds |
| LocalDateTime | Epoch day, nanoseconds of day |
| Instant | Epoch second, nanoseconds within the second |
| OffsetDateTime and ZonedDateTime | Epoch second, nanoseconds, then Java natural ordering for tied instants |

IndexSort builds numeric keys for a single concrete date type. Stable byte passes sort the lower-priority field first, then the signed primary field. Constant bytes are skipped. Sorting positions keeps the original objects intact and avoids packing full-range timestamps into a single long. Extra storage is linear in the input size.

For offset and zoned values, use `IndexSort.sortBy(events, ZonedDateTime::toInstant)` on a list of zoned dates to preserve encounter order across representations of the same instant. Explicit comparators, mixed key classes and subclasses such as `java.sql.Timestamp` use Java comparison sorting. Use non-null values and deterministic key functions. The published integer and string benchmarks do not measure date performance.

### String sorting

Both `IndexSort.sort(String[])` and `IndexSort.sort(List<String>)` use character indexing for large, unsorted inputs. The order matches Java's `String.compareTo` exactly, including case, emoji and combining characters. Use a comparator for case-insensitive or locale-specific ordering. Custom string comparators and string keys passed to `sortBy` use Java's stable comparison sorts.

```java
List<String> labels = List.of("code", "cap", "car", "co", "cap");
List<String> sorted = IndexSort.sort(labels);
// [cap, cap, car, co, code]
```

The diagram illustrates the radix steps. The implementation uses Java's sort for small groups of 64 or fewer strings.

```text
code, cap, car, co, cap
         │ skip shared "c"
         ├─ a → cap, car, cap
         │      ├─ p → cap, cap
         │      └─ r → car
         └─ o → code, co
                ├─ end → co
                └─ d   → code
```

The sorter examines UTF-16 code units from left to right. It distributes strings by the high byte when that varies, then the low byte. A separate end bucket places a shorter prefix before any continuation, even a NUL character. Forward placement preserves ties. For groups of at least 65,536 strings, up to 12 chunks compare their keys with the same reference string. The shortest match gives the shared prefix. Each chunk counts both bytes of the next character in one scan. The counts determine a separate output range for each chunk within each bucket. Earlier chunks receive earlier positions, so equal strings keep their order even when tasks finish out of order.

Independent buckets can then sort in parallel. After 48 splits on any path, Java's stable sort bounds recursion. The algorithm shares one scratch array across groups and copies references only. Lists also use an intermediate string array.

[See string timings and reproduction instructions](BENCHMARKS.md#string-sorting).

## How integer indexing works

For integer radix tuning, import `io.github.divvision33.indexsort.IndexSortAlgo` and call `new IndexSortAlgo(11).indexSort(input)`. The constructor accepts 4–16 bits per digit. Most callers can use `IndexSort.sort(input)` directly.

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

## Integer performance benchmarks

The JMH suite measures the time to return a sorted copy across 11 implementations, including the JDK, fastutil, Eclipse Collections, HPPC and Colt. These examples come from one 12-thread Mac running Java 17. Input size, distribution and available memory can change the results.

<!-- summary -->

| Input | IndexSort | Arrays.parallelSort | fastutil parallel radix |
|---|---:|---:|---:|
| 1,000,000 sparse integers | 7.95 ms | 13.68 ms | 7.69 ms |
| 10,000,000 sparse integers | 39.01 ms | 120.92 ms | 88.09 ms |
| 100,000,000 random integers | 571.42 ms | 1,680.79 ms | 1,228.49 ms |

For 100 million random integers, IndexSort allocated about 763 MiB per sort and fastutil parallel radix allocated 385 MiB. Small timing differences may reflect measurement noise.

<!-- end summary -->

[Full results, memory allocation, methodology and reproduction instructions](BENCHMARKS.md)
