#!/usr/bin/env python3
import time
from pathlib import Path

def parse_input(filename):
    with open(filename) as f:
        return [line.strip() for line in f if line.strip()]

def parse_rotation(rot):
    direction = rot[0]
    amount = int(rot[1:])
    return (1 if direction == 'R' else -1), amount

def solve_part1(rotations):
    pos = 50
    count = 0
    for rot in rotations:
        sign, amount = parse_rotation(rot)
        pos = (pos + sign * amount) % 100
        if pos == 0:
            count += 1
    return count

def solve_part2(rotations):
    pos = 50
    count = 0
    for rot in rotations:
        sign, amount = parse_rotation(rot)
        for _ in range(amount):
            pos = (pos + sign) % 100
            if pos == 0:
                count += 1
    return count

def main():
    input_file = Path(__file__).parent.parent / "resources" / "day1-input.txt"
    rotations = parse_input(input_file)

    start = time.perf_counter()
    p1 = solve_part1(rotations)
    t1 = time.perf_counter() - start

    start = time.perf_counter()
    p2 = solve_part2(rotations)
    t2 = time.perf_counter() - start

    print(f"Part 1: {p1} ({t1*1000:.2f}ms)")
    print(f"Part 2: {p2} ({t2*1000:.2f}ms)")

if __name__ == "__main__":
    main()
