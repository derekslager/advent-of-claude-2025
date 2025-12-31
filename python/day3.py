#!/usr/bin/env python3
import time
from pathlib import Path

def parse_input(filename):
    with open(filename) as f:
        return [line.strip() for line in f if line.strip()]

def max_joltage_2(bank):
    max_val = 0
    n = len(bank)
    # Pre-convert to integers for faster comparison
    digits = [int(c) for c in bank]
    for i in range(n):
        d1 = digits[i]
        for j in range(i + 1, n):
            d2 = digits[j]
            # val = d1*10 + d2 or d2*10 + d1, we want max of all pairs
            val = d1 * 10 + d2
            if val > max_val:
                max_val = val
    return max_val

def max_joltage_12(bank):
    n = len(bank)
    digits_to_remove = n - 12

    # Greedy: for each position, pick the largest digit we can afford
    result = []
    start = 0
    for i in range(12):
        remaining_picks = 12 - i - 1
        best_digit = '0'
        best_idx = -1
        # We can pick from start to (n - remaining_picks - 1)
        end = n - remaining_picks
        for j in range(start, end):
            if bank[j] > best_digit:
                best_digit = bank[j]
                best_idx = j
        result.append(best_digit)
        start = best_idx + 1

    return int(''.join(result))

def solve_part1(banks):
    return sum(max_joltage_2(bank) for bank in banks)

def solve_part2(banks):
    return sum(max_joltage_12(bank) for bank in banks)

def main():
    input_file = Path(__file__).parent.parent / "resources" / "day3-input.txt"
    banks = parse_input(input_file)

    start = time.perf_counter()
    p1 = solve_part1(banks)
    t1 = time.perf_counter() - start

    start = time.perf_counter()
    p2 = solve_part2(banks)
    t2 = time.perf_counter() - start

    print(f"Part 1: {p1} ({t1*1000:.2f}ms)")
    print(f"Part 2: {p2} ({t2*1000:.2f}ms)")

if __name__ == "__main__":
    main()
