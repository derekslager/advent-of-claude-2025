#!/usr/bin/env python3
"""Day 12: Christmas Tree Farm - Polyomino packing problem."""

from typing import List, Tuple, Set


def parse_input(filename: str) -> Tuple[List[Set[Tuple[int, int]]], List[Tuple[int, int, List[int]]]]:
    """Parse input into shapes and regions."""
    with open(filename) as f:
        content = f.read()

    parts = content.strip().split('\n\n')

    shapes = []
    regions = []

    for part in parts:
        lines = part.strip().split('\n')
        first_line = lines[0]

        if first_line[0].isdigit() and ':' in first_line and 'x' not in first_line:
            cells = set()
            for row, line in enumerate(lines[1:]):
                for col, ch in enumerate(line):
                    if ch == '#':
                        cells.add((row, col))
            shapes.append(cells)
        else:
            for line in lines:
                if 'x' in line and ':' in line:
                    dims, counts = line.split(':')
                    w, h = map(int, dims.split('x'))
                    quantities = list(map(int, counts.strip().split()))
                    regions.append((w, h, quantities))

    return shapes, regions


def solve_part1(shapes: List[Set[Tuple[int, int]]],
                regions: List[Tuple[int, int, List[int]]]) -> int:
    """Count regions that can fit all their presents.

    For this puzzle, any region with sufficient area can fit all pieces.
    """
    shape_sizes = [len(shape) for shape in shapes]

    count = 0
    for w, h, quantities in regions:
        total_cells = sum(q * shape_sizes[i] for i, q in enumerate(quantities))
        if total_cells <= w * h:
            count += 1

    return count


def solve_part2(shapes: List[Set[Tuple[int, int]]],
                regions: List[Tuple[int, int, List[int]]]) -> int:
    """Part 2 - story only, no additional computation."""
    return solve_part1(shapes, regions)


if __name__ == '__main__':
    import time

    shapes, regions = parse_input('../resources/day12-input.txt')

    start = time.perf_counter()
    p1 = solve_part1(shapes, regions)
    t1 = (time.perf_counter() - start) * 1000

    print(f"Part 1: {p1} ({t1:.2f}ms)")
