"""Generate the README summary, benchmark tables and CSV from the seven JMH JSON files."""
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
    lines += [f'### {n:,} integers · {unit} per sort', '',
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
lines += ['### Approximate Java allocation per sort at 100 million integers (MiB)', '',
          '| Input | IndexSort | JDK | JDK ∥ | FU R | FU R ∥ |', '|---|---:|---:|---:|---:|---:|']
for t in types:
    lines.append('| ' + t + ' | ' + ' | '.join(f'{data[100000000,t,m][2]/2**20:.1f}' for m in methods[:5]) + ' |')
def update_section(filename, section, rows):
    document = Path('..') / filename
    start, end = f'<!-- {section} -->', f'<!-- end {section} -->'
    before, rest = document.read_text().split(start)
    _, after = rest.split(end)
    document.write_text(before + start + '\n\n' + '\n'.join(rows) + '\n\n' + end + after)


summary = [
    '| Input | IndexSort | Arrays.parallelSort | fastutil parallel radix |',
    '|---|---:|---:|---:|',
]
for n, distribution in [(1000000, 'sparse'), (10000000, 'sparse'), (100000000, 'random')]:
    times = [data[n, distribution, m][0] for m in ('v3', 'parallel', 'fuParallelRadix')]
    summary.append(f'| {n:,} {distribution} integers | ' +
                   ' | '.join(f'{ms:,.2f} ms' for ms in times) + ' |')
allocated = [data[100000000, 'random', m][2] / 2**20 for m in ('v3', 'fuParallelRadix')]
summary.extend(['', f'For 100 million random integers, IndexSort allocated about {allocated[0]:.0f} MiB '
                f'per sort and fastutil parallel radix allocated {allocated[1]:.0f} MiB. '
                'Small timing differences may reflect measurement noise.'])

update_section('BENCHMARKS.md', 'results', lines)
update_section('README.md', 'summary', summary)

# String data is collected separately so the integer suite can run independently.
string_rows = {}
for entry in json.loads(Path('strings.json').read_text()):
    param = entry['params']
    name = entry['benchmark'].split('.')[-1]
    key = int(param['n']), param['type'], name
    metric = entry['primaryMetric']
    assert metric['scoreUnit'] == 'ms/op' and len(metric['rawData'][0]) == 5
    assert key not in string_rows
    string_rows[key] = metric['score']
string_methods = ['index', 'jdk', 'parallel', 'indexList', 'jdkList']
string_types = ['ascii', 'prefix', 'unicode', 'duplicates', 'ordered']
assert len(string_rows) == 50
rows = ['| Strings | Dataset | IndexSort array | Arrays.sort | Arrays.parallelSort | IndexSort list | List.sort |',
        '|---:|---|---:|---:|---:|---:|---:|']
for size in [10000, 250000]:
    for kind in string_types:
        values = [string_rows[size, kind, name] for name in string_methods]
        rows.append(f'| {size:,} | {kind} | ' + ' | '.join(f'{v:.3f}' for v in values) + ' |')
update_section('BENCHMARKS.md', 'strings', rows)
