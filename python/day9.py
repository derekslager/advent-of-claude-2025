#!/usr/bin/env python3
import time
from pathlib import Path
from bisect import bisect_left, bisect_right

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
    # Find largest rectangle with red tiles at opposite corners
    # Area includes both endpoints, so it's (width+1) * (height+1)
    max_area = 0
    n = len(points)

    for i in range(n):
        for j in range(i + 1, n):
            x1, y1 = points[i]
            x2, y2 = points[j]
            area = (abs(x2 - x1) + 1) * (abs(y2 - y1) + 1)
            max_area = max(max_area, area)

    return max_area

def solve_part2(points):
    n = len(points)

    # Build vertical segments for the boundary
    # Each segment is (x, y_min, y_max) where y_min < y_max
    vertical_segments = []
    for i in range(n):
        x1, y1 = points[i]
        x2, y2 = points[(i + 1) % n]
        if x1 == x2:  # Vertical segment
            vertical_segments.append((x1, min(y1, y2), max(y1, y2)))

    # Sort vertical segments by x
    vertical_segments.sort()

    # For a rectangle to be entirely inside the polygon,
    # we need to check if all four corners are inside and
    # no edge crosses the boundary

    def point_inside(px, py):
        # Ray casting: count crossings to the right
        crossings = 0
        for x, y_min, y_max in vertical_segments:
            if x > px and y_min < py < y_max:
                crossings += 1
        return crossings % 2 == 1

    def point_on_boundary(px, py):
        # Check if point is on any segment
        for i in range(n):
            x1, y1 = points[i]
            x2, y2 = points[(i + 1) % n]
            if x1 == x2:  # Vertical
                if px == x1 and min(y1, y2) <= py <= max(y1, y2):
                    return True
            else:  # Horizontal
                if py == y1 and min(x1, x2) <= px <= max(x1, x2):
                    return True
        return False

    def point_inside_or_boundary(px, py):
        return point_on_boundary(px, py) or point_inside(px, py)

    def rect_inside(x_min, y_min, x_max, y_max):
        # Check corners
        if not point_inside_or_boundary(x_min, y_min):
            return False
        if not point_inside_or_boundary(x_max, y_min):
            return False
        if not point_inside_or_boundary(x_min, y_max):
            return False
        if not point_inside_or_boundary(x_max, y_max):
            return False

        # Check if any vertical segment crosses the top or bottom edge
        for x, seg_y_min, seg_y_max in vertical_segments:
            if x_min < x < x_max:
                # Check if segment crosses y_min or y_max
                if seg_y_min < y_min < seg_y_max or seg_y_min < y_max < seg_y_max:
                    return False
                # Check if segment is entirely inside
                if y_min < seg_y_min and seg_y_max < y_max:
                    return False

        # Check if any horizontal segment crosses the left or right edge
        for i in range(n):
            px1, py1 = points[i]
            px2, py2 = points[(i + 1) % n]
            if py1 == py2:  # Horizontal segment
                seg_x_min, seg_x_max = min(px1, px2), max(px1, px2)
                y = py1
                if y_min < y < y_max:
                    if seg_x_min < x_min < seg_x_max or seg_x_min < x_max < seg_x_max:
                        return False
                    if x_min < seg_x_min and seg_x_max < x_max:
                        return False

        return True

    max_area = 0

    for i in range(n):
        for j in range(i + 1, n):
            x1, y1 = points[i]
            x2, y2 = points[j]

            x_min, x_max = min(x1, x2), max(x1, x2)
            y_min, y_max = min(y1, y2), max(y1, y2)

            if rect_inside(x_min, y_min, x_max, y_max):
                area = (x_max - x_min + 1) * (y_max - y_min + 1)
                max_area = max(max_area, area)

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
