#!/usr/bin/env python3
import time
from pathlib import Path
from collections import defaultdict

def parse_input(filename):
    with open(filename) as f:
        return [line.rstrip('\n') for line in f if line.strip()]

def find_start(grid):
    for r, row in enumerate(grid):
        for c, ch in enumerate(row):
            if ch == 'S':
                return r, c
    return None

def solve_part1(grid):
    rows = len(grid)
    cols = len(grid[0]) if rows > 0 else 0
    start = find_start(grid)
    if not start:
        return 0

    # For Part 1, beams merge at same position - use set of positions
    beam_positions = {start[1]}
    splits = 0
    r = start[0]

    while r < rows - 1 and beam_positions:
        r += 1
        new_positions = set()

        for c in beam_positions:
            if c < 0 or c >= cols:
                continue
            if r < len(grid) and c < len(grid[r]) and grid[r][c] == '^':
                splits += 1  # One split for this beam
                if c - 1 >= 0:
                    new_positions.add(c - 1)
                if c + 1 < cols:
                    new_positions.add(c + 1)
            else:
                new_positions.add(c)

        beam_positions = new_positions

    return splits

def solve_part2(grid):
    rows = len(grid)
    cols = len(grid[0]) if rows > 0 else 0
    start = find_start(grid)
    if not start:
        return 0

    # Track timeline counts at each column position
    timeline_counts = defaultdict(int)
    timeline_counts[start[1]] = 1

    r = start[0]

    while r < rows - 1 and timeline_counts:
        r += 1
        new_counts = defaultdict(int)

        for c, count in timeline_counts.items():
            if c < 0 or c >= cols:
                continue
            if r < len(grid) and c < len(grid[r]) and grid[r][c] == '^':
                # Split: each timeline becomes 2
                if c - 1 >= 0:
                    new_counts[c - 1] += count
                if c + 1 < cols:
                    new_counts[c + 1] += count
            else:
                new_counts[c] += count

        timeline_counts = new_counts

    # Total timelines is the sum of all remaining
    return sum(timeline_counts.values())

def main():
    input_file = Path(__file__).parent.parent / "resources" / "day7-input.txt"
    grid = parse_input(input_file)

    start = time.perf_counter()
    p1 = solve_part1(grid)
    t1 = time.perf_counter() - start

    start = time.perf_counter()
    p2 = solve_part2(grid)
    t2 = time.perf_counter() - start

    print(f"Part 1: {p1} ({t1*1000:.2f}ms)")
    print(f"Part 2: {p2} ({t2*1000:.2f}ms)")

if __name__ == "__main__":
    main()
