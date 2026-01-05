#!/usr/bin/env python3
import time
from pathlib import Path

def parse_input(filename):
    points = []
    with open(filename) as f:
        for line in f:
            line = line.strip()
            if line:
                x, y = map(int, line.split(','))
                points.append((x, y))
    return points

def solve_part1(points):
    max_area = 0
    n = len(points)
    for i in range(n):
        x1, y1 = points[i]
        for j in range(i + 1, n):
            x2, y2 = points[j]
            area = (abs(x2 - x1) + 1) * (abs(y2 - y1) + 1)
            if area > max_area:
                max_area = area
    return max_area

def solve_part2(points):
    n = len(points)

    # Pre-compute vertical and horizontal segments
    vertical_segments = []
    horizontal_segments = []
    # Use integer key for faster hash lookup: (x << 20) | y
    boundary_keys = set()

    for i in range(n):
        x1, y1 = points[i]
        x2, y2 = points[(i + 1) % n]

        if x1 == x2:  # Vertical
            y_min, y_max = (y1, y2) if y1 < y2 else (y2, y1)
            vertical_segments.append((x1, y_min, y_max))
            for y in range(y_min, y_max + 1):
                boundary_keys.add((x1 << 20) | y)
        else:  # Horizontal
            x_min, x_max = (x1, x2) if x1 < x2 else (x2, x1)
            horizontal_segments.append((y1, x_min, x_max))
            for x in range(x_min, x_max + 1):
                boundary_keys.add((x << 20) | y1)

    vertical_segments.sort()
    horizontal_segments.sort()

    def point_inside(px, py):
        crossings = 0
        for x, y_min, y_max in vertical_segments:
            if x <= px:
                continue
            if y_min < py < y_max:
                crossings += 1
        return crossings & 1

    max_area = 0
    for i in range(n):
        x1, y1 = points[i]
        for j in range(i + 1, n):
            x2, y2 = points[j]
            x_min = x1 if x1 < x2 else x2
            x_max = x2 if x1 < x2 else x1
            y_min = y1 if y1 < y2 else y2
            y_max = y2 if y1 < y2 else y1

            # Check corners - use integer key for O(1) lookup
            key1 = (x_min << 20) | y_min
            if key1 not in boundary_keys and not point_inside(x_min, y_min):
                continue
            key2 = (x_max << 20) | y_min
            if key2 not in boundary_keys and not point_inside(x_max, y_min):
                continue
            key3 = (x_min << 20) | y_max
            if key3 not in boundary_keys and not point_inside(x_min, y_max):
                continue
            key4 = (x_max << 20) | y_max
            if key4 not in boundary_keys and not point_inside(x_max, y_max):
                continue

            # Check vertical segments don't cross through rectangle
            valid = True
            for x, seg_y_min, seg_y_max in vertical_segments:
                if x <= x_min:
                    continue
                if x >= x_max:
                    break
                if (seg_y_min < y_min < seg_y_max) or (seg_y_min < y_max < seg_y_max):
                    valid = False
                    break
                if y_min < seg_y_min and seg_y_max < y_max:
                    valid = False
                    break
            if not valid:
                continue

            # Check horizontal segments don't cross through rectangle
            for y, seg_x_min, seg_x_max in horizontal_segments:
                if y <= y_min:
                    continue
                if y >= y_max:
                    break
                if (seg_x_min < x_min < seg_x_max) or (seg_x_min < x_max < seg_x_max):
                    valid = False
                    break
                if x_min < seg_x_min and seg_x_max < x_max:
                    valid = False
                    break
            if not valid:
                continue

            area = (x_max - x_min + 1) * (y_max - y_min + 1)
            if area > max_area:
                max_area = area

    return max_area

def main():
    input_file = Path(__file__).parent.parent / "resources" / "day9-input.txt"
    points = parse_input(input_file)

    start = time.perf_counter()
    p1 = solve_part1(points)
    t1 = time.perf_counter() - start

    start = time.perf_counter()
    p2 = solve_part2(points)
    t2 = time.perf_counter() - start

    print(f"Part 1: {p1} ({t1*1000:.2f}ms)")
    print(f"Part 2: {p2} ({t2*1000:.2f}ms)")

if __name__ == "__main__":
    main()
