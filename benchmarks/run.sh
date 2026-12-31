#!/bin/sh
set -eu
cd "$(dirname "$0")"
run() {
  file=$1; shift; java -cp "${JMH_CP:-target/benchmarks.jar}" org.openjdk.jmh.Main SortBenchmark -foe true -prof gc -rf json -rff "$file.json" "$@"
}
run matrix -p n=100,1000,10000,100000,1000000,10000000
run original -p method=original -p n=100,1000,10000,100000,1000000 -p type=dense,duplicates,nearly
run large -p n=100000000 -wi 1
run libraries -p method=fuRadix,fuParallelRadix,fuQuick,fuParallelQuick,hppc,eclipse,coltMerge -p n=100,1000,10000,100000,1000000
run radix10m -p method=fuRadix,fuParallelRadix -p n=10000000
run radix100m -p method=fuRadix,fuParallelRadix -p n=100000000 -wi 1
run comparison10m -p method=fuQuick,fuParallelQuick,hppc,eclipse,coltMerge -p n=10000000
run comparison100m -p method=fuQuick,fuParallelQuick,hppc,eclipse,coltMerge -p n=100000000 -wi 1
