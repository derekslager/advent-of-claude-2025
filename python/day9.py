#!/usr/bin/env python3
import time
from pathlib import Path
import numpy as np
from numba import njit
from numba.typed import Dict
from numba.core import types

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

@njit(cache=True)
def bisect_left_numba(arr, x):
    lo, hi = 0, len(arr)
    while lo < hi:
        mid = (lo + hi) >> 1
        if arr[mid] < x:
            lo = mid + 1
        else:
            hi = mid
    return lo

@njit(cache=True)
def point_inside_numba(px, py, vseg_arr, n_vseg):
    crossings = 0
    start = bisect_left_numba(vseg_arr[:, 0], px + 1)
    for k in range(start, n_vseg):
        y_min = vseg_arr[k, 1]
        y_max = vseg_arr[k, 2]
        if y_min < py < y_max:
            crossings += 1
    return crossings & 1

@njit(cache=True)
def solve_part2_inner(points_arr, vseg_arr, hseg_arr, boundary_arr):
    n = len(points_arr)
    n_vseg = len(vseg_arr)
    n_hseg = len(hseg_arr)

    # Build boundary set using a simple hash
    boundary_set = set(boundary_arr)

    max_area = 0
    for i in range(n):
        x1, y1 = points_arr[i, 0], points_arr[i, 1]
        for j in range(i + 1, n):
            x2, y2 = points_arr[j, 0], points_arr[j, 1]

            x_min = x1 if x1 < x2 else x2
            x_max = x2 if x1 < x2 else x1
            y_min = y1 if y1 < y2 else y2
            y_max = y2 if y1 < y2 else y1

            # Check corners
            key1 = (x_min << 20) | y_min
            if key1 not in boundary_set and not point_inside_numba(x_min, y_min, vseg_arr, n_vseg):
                continue
            key2 = (x_max << 20) | y_min
            if key2 not in boundary_set and not point_inside_numba(x_max, y_min, vseg_arr, n_vseg):
                continue
            key3 = (x_min << 20) | y_max
            if key3 not in boundary_set and not point_inside_numba(x_min, y_max, vseg_arr, n_vseg):
                continue
            key4 = (x_max << 20) | y_max
            if key4 not in boundary_set and not point_inside_numba(x_max, y_max, vseg_arr, n_vseg):
                continue

            # Check vertical segments
            valid = True
            start = bisect_left_numba(vseg_arr[:, 0], x_min + 1)
            for k in range(start, n_vseg):
                x = vseg_arr[k, 0]
                if x >= x_max:
                    break
                seg_y_min = vseg_arr[k, 1]
                seg_y_max = vseg_arr[k, 2]
                if (seg_y_min < y_min < seg_y_max) or (seg_y_min < y_max < seg_y_max):
                    valid = False
                    break
                if y_min < seg_y_min and seg_y_max < y_max:
                    valid = False
                    break
            if not valid:
                continue

            # Check horizontal segments
            start = bisect_left_numba(hseg_arr[:, 0], y_min + 1)
            for k in range(start, n_hseg):
                y = hseg_arr[k, 0]
                if y >= y_max:
                    break
                seg_x_min = hseg_arr[k, 1]
                seg_x_max = hseg_arr[k, 2]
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

def solve_part2(points):
    n = len(points)

    # Pre-compute vertical and horizontal segments
    vertical_segments = []
    horizontal_segments = []
    boundary_keys = []

    for i in range(n):
        x1, y1 = points[i]
        x2, y2 = points[(i + 1) % n]

        if x1 == x2:  # Vertical
            y_min, y_max = (y1, y2) if y1 < y2 else (y2, y1)
            vertical_segments.append((x1, y_min, y_max))
            for y in range(y_min, y_max + 1):
                boundary_keys.append((x1 << 20) | y)
        else:  # Horizontal
            x_min, x_max = (x1, x2) if x1 < x2 else (x2, x1)
            horizontal_segments.append((y1, x_min, x_max))
            for x in range(x_min, x_max + 1):
                boundary_keys.append((x << 20) | y1)

    vertical_segments.sort()
    horizontal_segments.sort()

    # Convert to numpy arrays
    points_arr = np.array(points, dtype=np.int64)
    vseg_arr = np.array(vertical_segments, dtype=np.int64)
    hseg_arr = np.array(horizontal_segments, dtype=np.int64)
    boundary_arr = np.array(list(set(boundary_keys)), dtype=np.int64)

    return solve_part2_inner(points_arr, vseg_arr, hseg_arr, boundary_arr)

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
