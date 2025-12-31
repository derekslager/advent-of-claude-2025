#!/usr/bin/env python3
import time
from pathlib import Path

def parse_input(filename):
    with open(filename) as f:
        content = f.read()

    parts = content.strip().split('\n\n')
    ranges = []
    for line in parts[0].split('\n'):
        if '-' in line:
            a, b = line.split('-')
            ranges.append((int(a), int(b)))

    ids = []
    if len(parts) > 1:
        for line in parts[1].split('\n'):
            if line.strip():
                ids.append(int(line.strip()))

    return ranges, ids

def solve_part1(ranges, ids):
    count = 0
    for id_val in ids:
        for start, end in ranges:
            if start <= id_val <= end:
                count += 1
                break
    return count

def solve_part2(ranges):
    sorted_ranges = sorted(ranges)
    merged = []
    for start, end in sorted_ranges:
        if merged and start <= merged[-1][1] + 1:
            merged[-1] = (merged[-1][0], max(merged[-1][1], end))
        else:
            merged.append((start, end))

    total = sum(end - start + 1 for start, end in merged)
    return total

def main():
    input_file = Path(__file__).parent.parent / "resources" / "day5-input.txt"
    ranges, ids = parse_input(input_file)

    start = time.perf_counter()
    p1 = solve_part1(ranges, ids)
    t1 = time.perf_counter() - start

    start = time.perf_counter()
    p2 = solve_part2(ranges)
    t2 = time.perf_counter() - start

    print(f"Part 1: {p1} ({t1*1000:.2f}ms)")
    print(f"Part 2: {p2} ({t2*1000:.2f}ms)")

if __name__ == "__main__":
    main()
