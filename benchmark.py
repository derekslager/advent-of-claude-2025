#!/usr/bin/env python3
"""Benchmark all Advent of Code solutions across all languages."""

import subprocess
import time
import re
import os
from pathlib import Path

import tiktoken

ROOT = Path(__file__).parent
DAYS = range(1, 13)
LANGUAGES = ['Python', 'JavaScript', 'Rust', 'C++', 'Clojure', 'Ruby']

def count_lines():
    """Count lines of code for each day in each language."""
    loc = {lang: {} for lang in LANGUAGES}

    # Python
    for day in DAYS:
        path = ROOT / 'python' / f'day{day}.py'
        if path.exists():
            loc['Python'][day] = sum(1 for _ in open(path))

    # JavaScript
    for day in DAYS:
        path = ROOT / 'javascript' / f'day{day}.js'
        if path.exists():
            loc['JavaScript'][day] = sum(1 for _ in open(path))

    # Rust
    for day in DAYS:
        path = ROOT / 'rust' / 'src' / f'day{day}.rs'
        if path.exists():
            loc['Rust'][day] = sum(1 for _ in open(path))

    # C++
    for day in DAYS:
        path = ROOT / 'cpp' / f'day{day}.cpp'
        if path.exists():
            loc['C++'][day] = sum(1 for _ in open(path))

    # Clojure
    for day in DAYS:
        path = ROOT / 'clojure' / 'src' / 'advent' / f'day{day}.clj'
        if path.exists():
            loc['Clojure'][day] = sum(1 for _ in open(path))

    # Ruby
    for day in DAYS:
        path = ROOT / 'ruby' / f'day{day}.rb'
        if path.exists():
            loc['Ruby'][day] = sum(1 for _ in open(path))

    return loc

def count_tokens():
    """Count tokens for each day in each language using OpenAI tokenizer."""
    enc = tiktoken.get_encoding("cl100k_base")  # GPT-4 tokenizer
    tokens = {lang: {} for lang in LANGUAGES}

    def count_file_tokens(path):
        if path.exists():
            return len(enc.encode(path.read_text()))
        return 0

    # Python
    for day in DAYS:
        path = ROOT / 'python' / f'day{day}.py'
        if path.exists():
            tokens['Python'][day] = count_file_tokens(path)

    # JavaScript
    for day in DAYS:
        path = ROOT / 'javascript' / f'day{day}.js'
        if path.exists():
            tokens['JavaScript'][day] = count_file_tokens(path)

    # Rust
    for day in DAYS:
        path = ROOT / 'rust' / 'src' / f'day{day}.rs'
        if path.exists():
            tokens['Rust'][day] = count_file_tokens(path)

    # C++
    for day in DAYS:
        path = ROOT / 'cpp' / f'day{day}.cpp'
        if path.exists():
            tokens['C++'][day] = count_file_tokens(path)

    # Clojure
    for day in DAYS:
        path = ROOT / 'clojure' / 'src' / 'advent' / f'day{day}.clj'
        if path.exists():
            tokens['Clojure'][day] = count_file_tokens(path)

    # Ruby
    for day in DAYS:
        path = ROOT / 'ruby' / f'day{day}.rb'
        if path.exists():
            tokens['Ruby'][day] = count_file_tokens(path)

    return tokens

def run_python():
    """Run Python solutions and return timings."""
    os.chdir(ROOT / 'python')
    code = '''
import time
import day1, day2, day3, day4, day5, day6, day7, day8, day9, day10, day11, day12

results = []
for day_num, mod in enumerate([day1, day2, day3, day4, day5, day6, day7, day8, day9, day10, day11, day12], 1):
    input_file = f'../resources/day{day_num}-input.txt'
    if day_num == 5:
        ranges, ids = mod.parse_input(input_file)
        start = time.perf_counter()
        mod.solve_part1(ranges, ids)
        t1 = (time.perf_counter() - start) * 1000
        start = time.perf_counter()
        mod.solve_part2(ranges)
        t2 = (time.perf_counter() - start) * 1000
    elif day_num == 12:
        shapes, regions = mod.parse_input(input_file)
        start = time.perf_counter()
        mod.solve_part1(shapes, regions)
        t1 = (time.perf_counter() - start) * 1000
        t2 = 0  # Day 12 only has part 1
    else:
        inp = mod.parse_input(input_file)
        start = time.perf_counter()
        mod.solve_part1(inp)
        t1 = (time.perf_counter() - start) * 1000
        start = time.perf_counter()
        mod.solve_part2(inp)
        t2 = (time.perf_counter() - start) * 1000
    print(f'{day_num},{t1:.4f},{t2:.4f}')
'''
    result = subprocess.run(['python3', '-c', code], capture_output=True, text=True)
    timings = {}
    for line in result.stdout.strip().split('\n'):
        if line:
            day, t1, t2 = line.split(',')
            timings[int(day)] = (float(t1), float(t2))
    return timings

def run_javascript():
    """Run JavaScript solutions and return timings."""
    os.chdir(ROOT / 'javascript')
    code = '''
(async () => {
const mods = [1,2,3,4,5,6,7,8,9,10,11,12].map(d => require('./day' + d));
// Wait for day10 HiGHS solver to be ready
if (mods[9].highsPromise) await mods[9].highsPromise;
for (let i = 0; i < 12; i++) {
    const dayNum = i + 1;
    const mod = mods[i];
    const inputFile = '../resources/day' + dayNum + '-input.txt';
    let t1, t2;
    if (dayNum === 5) {
        const { ranges, ids } = mod.parseInput(inputFile);
        let start = performance.now();
        mod.solvePart1(ranges, ids);
        t1 = performance.now() - start;
        start = performance.now();
        mod.solvePart2(ranges);
        t2 = performance.now() - start;
    } else if (dayNum === 12) {
        const { shapes, regions } = mod.parseInput(inputFile);
        let start = performance.now();
        mod.solvePart1(shapes, regions);
        t1 = performance.now() - start;
        t2 = 0;  // Day 12 only has part 1
    } else {
        const input = mod.parseInput(inputFile);
        let start = performance.now();
        mod.solvePart1(input);
        t1 = performance.now() - start;
        start = performance.now();
        mod.solvePart2(input);
        t2 = performance.now() - start;
    }
    console.log(dayNum + ',' + t1.toFixed(4) + ',' + t2.toFixed(4));
}
})();
'''
    result = subprocess.run(['node', '-e', code], capture_output=True, text=True)
    timings = {}
    for line in result.stdout.strip().split('\n'):
        if line:
            day, t1, t2 = line.split(',')
            timings[int(day)] = (float(t1), float(t2))
    return timings

def run_rust():
    """Run Rust solutions and return timings."""
    os.chdir(ROOT / 'rust')
    subprocess.run(['cargo', 'build', '--release'], capture_output=True)
    result = subprocess.run(['./target/release/advent'], capture_output=True, text=True)

    timings = {}
    current_day = 0
    times = []

    for line in result.stdout.split('\n'):
        if 'Day' in line and '===' in line:
            if current_day and len(times) >= 1:
                # Day 12 only has 1 part
                if len(times) == 1:
                    times.append(0)
                timings[current_day] = tuple(times)
            match = re.search(r'Day (\d+)', line)
            if match:
                current_day = int(match.group(1))
                times = []
        elif 'Part' in line:
            # Extract time - handles both µs and ms
            match = re.search(r'\(([\d.]+)(µs|ms)\)', line)
            if match:
                val = float(match.group(1))
                unit = match.group(2)
                if unit == 'µs':
                    val /= 1000  # Convert to ms
                times.append(val)

    if current_day and len(times) >= 1:
        if len(times) == 1:
            times.append(0)
        timings[current_day] = tuple(times)

    return timings

def run_cpp():
    """Run C++ solutions and return timings."""
    os.chdir(ROOT / 'cpp')
    subprocess.run(['make', 'all'], capture_output=True)

    timings = {}
    for day in DAYS:
        result = subprocess.run([f'./day{day}'], capture_output=True, text=True)
        times = []
        for line in result.stdout.split('\n'):
            match = re.search(r'\(([\d.]+)ms\)', line)
            if match:
                times.append(float(match.group(1)))
        if len(times) >= 1:
            # Day 12 only has 1 part
            if len(times) == 1:
                times.append(0)
            timings[day] = tuple(times)

    return timings

def run_clojure():
    """Run Clojure solutions and return timings."""
    os.chdir(ROOT / 'clojure')
    result = subprocess.run(['clojure', '-M:run'], capture_output=True, text=True, timeout=300)

    timings = {}
    current_day = 0
    times = []

    for line in result.stdout.split('\n'):
        if 'Day' in line and '===' in line:
            if current_day and len(times) >= 1:
                # Day 12 only has 1 part
                if len(times) == 1:
                    times.append(0)
                timings[current_day] = tuple(times)
            match = re.search(r'Day (\d+)', line)
            if match:
                current_day = int(match.group(1))
                times = []
        elif 'Part' in line:
            match = re.search(r'\(([\d.]+)ms\)', line)
            if match:
                times.append(float(match.group(1)))

    if current_day and len(times) >= 1:
        if len(times) == 1:
            times.append(0)
        timings[current_day] = tuple(times)

    return timings

def run_ruby():
    """Run Ruby solutions and return timings."""
    os.chdir(ROOT / 'ruby')
    code = '''
require_relative 'day1'
require_relative 'day2'
require_relative 'day3'
require_relative 'day4'
require_relative 'day5'
require_relative 'day6'
require_relative 'day7'
require_relative 'day8'
require_relative 'day9'
require_relative 'day10'
require_relative 'day11'
require_relative 'day12'

mods = [Day1, Day2, Day3, Day4, Day5, Day6, Day7, Day8, Day9, Day10, Day11, Day12]
(1..12).each do |day_num|
  mod = mods[day_num - 1]
  input_file = "../resources/day#{day_num}-input.txt"

  if day_num == 5
    input = mod.parse_input(input_file)
    start = Process.clock_gettime(Process::CLOCK_MONOTONIC)
    mod.solve_part1(input[:ranges], input[:ids])
    t1 = (Process.clock_gettime(Process::CLOCK_MONOTONIC) - start) * 1000
    start = Process.clock_gettime(Process::CLOCK_MONOTONIC)
    mod.solve_part2(input[:ranges])
    t2 = (Process.clock_gettime(Process::CLOCK_MONOTONIC) - start) * 1000
  elsif day_num == 12
    input = mod.parse_input(input_file)
    start = Process.clock_gettime(Process::CLOCK_MONOTONIC)
    mod.solve_part1(input)
    t1 = (Process.clock_gettime(Process::CLOCK_MONOTONIC) - start) * 1000
    t2 = 0  # Day 12 only has part 1
  else
    input = mod.parse_input(input_file)
    start = Process.clock_gettime(Process::CLOCK_MONOTONIC)
    mod.solve_part1(input)
    t1 = (Process.clock_gettime(Process::CLOCK_MONOTONIC) - start) * 1000
    start = Process.clock_gettime(Process::CLOCK_MONOTONIC)
    mod.solve_part2(input)
    t2 = (Process.clock_gettime(Process::CLOCK_MONOTONIC) - start) * 1000
  end
  puts "#{day_num},#{t1.round(4)},#{t2.round(4)}"
end
'''
    result = subprocess.run(['ruby', '-e', code], capture_output=True, text=True, timeout=300)
    timings = {}
    for line in result.stdout.strip().split('\n'):
        if line:
            day, t1, t2 = line.split(',')
            timings[int(day)] = (float(t1), float(t2))
    return timings

def format_time(ms):
    """Format time in milliseconds nicely."""
    if ms < 0.01:
        return f"{ms*1000:.1f}µs"
    elif ms < 1:
        return f"{ms:.2f}ms"
    elif ms < 1000:
        return f"{ms:.1f}ms"
    else:
        return f"{ms/1000:.2f}s"

def main():
    print("Benchmarking Advent of Code 2025 Solutions")
    print("=" * 60)
    print()

    # Count lines of code and tokens
    print("Counting lines of code and tokens...")
    loc = count_lines()
    tokens = count_tokens()

    # Run all solutions
    print("Running Python...")
    timings = {'Python': run_python()}

    print("Running JavaScript...")
    timings['JavaScript'] = run_javascript()

    print("Running Rust...")
    timings['Rust'] = run_rust()

    print("Running C++...")
    timings['C++'] = run_cpp()

    print("Running Clojure...")
    timings['Clojure'] = run_clojure()

    print("Running Ruby...")
    timings['Ruby'] = run_ruby()

    print()
    print("=" * 60)
    print()

    # Print LOC table
    print("## Lines of Code")
    print()
    header = "| Day |" + "|".join(f" {lang:^10} " for lang in LANGUAGES) + "|"
    sep = "|-----|" + "|".join("-" * 12 for _ in LANGUAGES) + "|"
    print(header)
    print(sep)

    for day in DAYS:
        row = f"| {day}   |"
        for lang in LANGUAGES:
            val = loc[lang].get(day, '-')
            row += f" {val:^10} |"
        print(row)

    # Totals
    row = "| **Total** |"
    for lang in LANGUAGES:
        total = sum(loc[lang].values())
        row += f" **{total}** |"
    print(row)
    print()

    # Print tokens table
    print("## Tokens (cl100k_base)")
    print()
    header = "| Day |" + "|".join(f" {lang:^10} " for lang in LANGUAGES) + "|"
    sep = "|-----|" + "|".join("-" * 12 for _ in LANGUAGES) + "|"
    print(header)
    print(sep)

    for day in DAYS:
        row = f"| {day}   |"
        for lang in LANGUAGES:
            val = tokens[lang].get(day, '-')
            row += f" {val:^10} |"
        print(row)

    # Totals
    row = "| **Total** |"
    for lang in LANGUAGES:
        total = sum(tokens[lang].values())
        row += f" **{total}** |"
    print(row)
    print()

    # Print runtime table
    print("## Runtimes")
    print()
    header = "| Day | Part |" + "|".join(f" {lang:^10} " for lang in LANGUAGES) + "|"
    sep = "|-----|------|" + "|".join("-" * 12 for _ in LANGUAGES) + "|"
    print(header)
    print(sep)

    for day in DAYS:
        for part in [1, 2]:
            # Day 12 only has part 1
            if day == 12 and part == 2:
                continue
            row = f"| {day}   | {part}    |"
            for lang in LANGUAGES:
                if day in timings[lang]:
                    t = timings[lang][day][part - 1]
                    row += f" {format_time(t):^10} |"
                else:
                    row += f" {'-':^10} |"
            print(row)
    print()

    # Summary
    print("## Summary")
    print()
    header = "| Metric |" + "|".join(f" {lang:^10} " for lang in LANGUAGES) + "|"
    sep = "|--------|" + "|".join("-" * 12 for _ in LANGUAGES) + "|"
    print(header)
    print(sep)

    # Total LOC
    row = "| Total LOC |"
    min_loc = min(sum(loc[lang].values()) for lang in LANGUAGES)
    for lang in LANGUAGES:
        total = sum(loc[lang].values())
        if total == min_loc:
            row += f" **{total}** |"
        else:
            row += f" {total:^10} |"
    print(row)

    # Total Tokens
    row = "| Total Tokens |"
    min_tokens = min(sum(tokens[lang].values()) for lang in LANGUAGES)
    for lang in LANGUAGES:
        total = sum(tokens[lang].values())
        if total == min_tokens:
            row += f" **{total}** |"
        else:
            row += f" {total:^10} |"
    print(row)

    # Total runtime
    row = "| Total Time |"
    totals = {}
    for lang in LANGUAGES:
        totals[lang] = sum(t1 + t2 for t1, t2 in timings[lang].values())
    min_time = min(totals.values())
    for lang in LANGUAGES:
        t = totals[lang]
        formatted = format_time(t)
        if t == min_time:
            row += f" **{formatted}** |"
        else:
            row += f" {formatted:^10} |"
    print(row)
    print()

if __name__ == '__main__':
    main()
