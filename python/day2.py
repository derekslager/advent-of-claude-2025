#!/usr/bin/env python3
import time
from pathlib import Path

def parse_input(filename):
    with open(filename) as f:
        content = f.read().strip()
    ranges = []
    for part in content.split(','):
        if '-' in part:
            start, end = part.split('-')
            ranges.append((int(start), int(end)))
    return ranges

def is_repeated_twice(n):
    s = str(n)
    if len(s) % 2 != 0:
        return False
    half = len(s) // 2
    return s[:half] == s[half:]

def is_repeated_pattern(n):
    s = str(n)
    length = len(s)
    for pattern_len in range(1, length // 2 + 1):
        if length % pattern_len == 0:
            pattern = s[:pattern_len]
            if pattern * (length // pattern_len) == s:
                return True
    return False

def solve_part1(ranges):
    total = 0
    for start, end in ranges:
        for n in range(start, end + 1):
            if is_repeated_twice(n):
                total += n
    return total

def solve_part2(ranges):
    total = 0
    for start, end in ranges:
        for n in range(start, end + 1):
            if is_repeated_pattern(n):
                total += n
    return total

def main():
    input_file = Path(__file__).parent.parent / "resources" / "day2-input.txt"
    ranges = parse_input(input_file)

    start = time.perf_counter()
    p1 = solve_part1(ranges)
    t1 = time.perf_counter() - start

    start = time.perf_counter()
    p2 = solve_part2(ranges)
    t2 = time.perf_counter() - start

    print(f"Part 1: {p1} ({t1*1000:.2f}ms)")
    print(f"Part 2: {p2} ({t2*1000:.2f}ms)")

if __name__ == "__main__":
    main()
