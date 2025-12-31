#!/usr/bin/env python3
import time
from pathlib import Path

def parse_input(filename):
    with open(filename) as f:
        return [line.rstrip('\n') for line in f]

def count_neighbors(grid, row, col):
    count = 0
    rows, cols = len(grid), len(grid[0])
    for dr in [-1, 0, 1]:
        for dc in [-1, 0, 1]:
            if dr == 0 and dc == 0:
                continue
            nr, nc = row + dr, col + dc
            if 0 <= nr < rows and 0 <= nc < cols and grid[nr][nc] == '@':
                count += 1
    return count

def find_accessible(grid):
    accessible = set()
    rows, cols = len(grid), len(grid[0])
    for r in range(rows):
        for c in range(cols):
            if grid[r][c] == '@' and count_neighbors(grid, r, c) < 4:
                accessible.add((r, c))
    return accessible

def solve_part1(grid):
    return len(find_accessible(grid))

def solve_part2(grid):
    grid = [list(row) for row in grid]
    total = 0
    while True:
        accessible = find_accessible(grid)
        if not accessible:
            break
        total += len(accessible)
        for r, c in accessible:
            grid[r][c] = '.'
    return total

def main():
    input_file = Path(__file__).parent.parent / "resources" / "day4-input.txt"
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
