"""Generate the README benchmark tables and CSV from the seven JMH JSON files."""
from pathlib import Path
import csv
import json
import os

os.chdir(Path(__file__).resolve().parent)
methods = ['v3', 'jdk', 'parallel', 'fuRadix', 'fuParallelRadix', 'fuQuick',
           'fuParallelQuick', 'hppc', 'eclipse', 'coltMerge', 'fixed8']
labels = ['IndexSort', 'JDK', 'JDK ∥', 'FU R', 'FU R ∥', 'FU Q', 'FU Q ∥',
          'HPPC', 'Eclipse', 'Colt', 'Fixed']
types = ['random', 'sparse', 'dense', 'duplicates', 'nearly']
data = {}
for file in ['matrix', 'large', 'libraries', 'radix10m', 'radix100m', 'comparison10m', 'comparison100m']:
    for entry in json.loads(Path(file + '.json').read_text()):
        params = entry['params']
        key = (int(params['n']), params['type'], params['method'])
        metric = entry['primaryMetric']
        alloc = entry['secondaryMetrics']['gc.alloc.rate.norm']
        assert metric['scoreUnit'] == 'ms/op' and alloc['scoreUnit'] == 'B/op'
        assert key not in data and len(metric['rawData'][0]) == 3
        data[key] = [metric['score'], metric['scoreError'], alloc['score'], *metric['rawData'][0]]
assert set(data) == {(10**e, t, m) for e in range(2, 9) for t in types for m in methods}
with open('summary.csv', 'w', newline='') as out:
    writer = csv.writer(out, lineterminator='\n')
    writer.writerow(['n','distribution','method','mean_ms','jmh_error_ms','allocated_bytes_per_op',
                     'iteration_1_ms','iteration_2_ms','iteration_3_ms'])
    for key in sorted(data):
        writer.writerow([*key, *data[key]])

lines = []
for exponent in range(8, 1, -1):
    n = 10 ** exponent
    selected = [i for i, m in enumerate(methods) if any((n, t, m) in data for t in types)]
    unit, scale = ('µs', 1000) if n <= 10000 else ('ms', 1)
    lines += [f'#### {n:,} integers · {unit} per sort', '',
              '| Input | ' + ' | '.join(labels[i] for i in selected) + ' |',
              '|---|' + '---:|' * len(selected)]
    for t in types:
        values = [data.get((n,t,methods[i]), [None])[0] for i in selected]
        best = min(x for x in values if x is not None)
        row = []
        for x in values:
            if x is None:
                row.append('—')
            else:
                text = f'{x * scale:.4g}' if x * scale < 10000 else f'{x * scale:,.0f}'
                row.append('**' + text + '**' if x == best else text)
        lines.append('| ' + t + ' | ' + ' | '.join(row) + ' |')
    lines.append('')
lines += ['#### Approximate Java allocation per sort at 100 million integers (MiB)', '',
          '| Input | IndexSort | JDK | JDK ∥ | FU R | FU R ∥ |', '|---|---:|---:|---:|---:|---:|']
for t in types:
    lines.append('| ' + t + ' | ' + ' | '.join(f'{data[100000000,t,m][2]/2**20:.1f}' for m in methods[:5]) + ' |')
readme = Path('../README.md')
before, after = readme.read_text().split('<!-- results -->')
after = after.split('<!-- end results -->')[1]
readme.write_text(before + '<!-- results -->\n\n' + '\n'.join(lines) + '\n\n<!-- end results -->' + after)
