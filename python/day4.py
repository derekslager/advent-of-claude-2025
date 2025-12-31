#!/usr/bin/env python3
import time
from pathlib import Path

def parse_input(filename):
    with open(filename) as f:
        return [line.rstrip('\n') for line in f]

DIRECTIONS = [(-1, -1), (-1, 0), (-1, 1), (0, -1), (0, 1), (1, -1), (1, 0), (1, 1)]

def count_neighbors(grid, row, col, rows, cols):
    count = 0
    for dr, dc in DIRECTIONS:
        nr, nc = row + dr, col + dc
        if 0 <= nr < rows and 0 <= nc < cols and grid[nr][nc] == '@':
            count += 1
    return count

def find_accessible(grid):
    accessible = set()
    rows, cols = len(grid), len(grid[0])
    for r in range(rows):
        for c in range(cols):
            if grid[r][c] == '@' and count_neighbors(grid, r, c, rows, cols) < 4:
                accessible.add((r, c))
    return accessible

def solve_part1(grid):
    return len(find_accessible(grid))

def solve_part2(grid):
    grid = [list(row) for row in grid]
    rows, cols = len(grid), len(grid[0])

    # Build initial neighbor counts for all '@' cells
    neighbor_counts = {}
    for r in range(rows):
        for c in range(cols):
            if grid[r][c] == '@':
                neighbor_counts[(r, c)] = count_neighbors(grid, r, c, rows, cols)

    total = 0
    while True:
        # Find all accessible cells (neighbors < 4)
        accessible = [pos for pos, cnt in neighbor_counts.items() if cnt < 4]
        if not accessible:
            break

        total += len(accessible)

        # Remove accessible cells and update neighbor counts
        for r, c in accessible:
            grid[r][c] = '.'
            del neighbor_counts[(r, c)]
            # Decrement neighbor count for all remaining neighbors
            for dr, dc in DIRECTIONS:
                nr, nc = r + dr, c + dc
                if (nr, nc) in neighbor_counts:
                    neighbor_counts[(nr, nc)] -= 1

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
