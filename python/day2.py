#!/usr/bin/env python3
import time
from pathlib import Path
from numba import njit
import numpy as np

def parse_input(filename):
    with open(filename) as f:
        content = f.read().strip()
    ranges = []
    for part in content.split(','):
        if '-' in part:
            start, end = part.split('-')
            ranges.append((int(start), int(end)))
    return ranges

@njit(cache=True)
def count_digits_fast(n):
    if n < 10: return 1
    if n < 100: return 2
    if n < 1000: return 3
    if n < 10000: return 4
    if n < 100000: return 5
    if n < 1000000: return 6
    if n < 10000000: return 7
    if n < 100000000: return 8
    if n < 1000000000: return 9
    if n < 10000000000: return 10
    if n < 100000000000: return 11
    return 12

@njit(cache=True)
def power10(n):
    if n == 0: return 1
    if n == 1: return 10
    if n == 2: return 100
    if n == 3: return 1000
    if n == 4: return 10000
    if n == 5: return 100000
    if n == 6: return 1000000
    if n == 7: return 10000000
    if n == 8: return 100000000
    if n == 9: return 1000000000
    if n == 10: return 10000000000
    return 10 ** n

@njit(cache=True)
def is_repeated_pattern_numeric(n, num_digits):
    # Need at least 2 digits to have a repeated pattern
    if num_digits < 2:
        return False

    # Pattern length 1: all same digit (need at least 2 digits)
    first_digit = n % 10
    temp = n // 10
    all_same = True
    while temp > 0:
        if temp % 10 != first_digit:
            all_same = False
            break
        temp //= 10
    if all_same:
        return True

    # Pattern lengths 2 and above
    # Extract chunks from right to left and check they're all equal
    for pattern_len in range(2, num_digits // 2 + 1):
        if num_digits % pattern_len != 0:
            continue

        divisor = power10(pattern_len)
        repetitions = num_digits // pattern_len

        # Check all chunks are equal without allocating array
        temp = n
        first_chunk = temp % divisor
        temp //= divisor
        match = True
        for _ in range(repetitions - 1):
            if temp % divisor != first_chunk:
                match = False
                break
            temp //= divisor

        if match:
            return True

    return False

@njit(cache=True)
def solve_part2_inner(ranges_arr):
    total = 0
    for i in range(len(ranges_arr)):
        start = ranges_arr[i, 0]
        end = ranges_arr[i, 1]
        for n in range(start, end + 1):
            num_digits = count_digits_fast(n)
            if is_repeated_pattern_numeric(n, num_digits):
                total += n
    return total

@njit(cache=True)
def is_repeated_twice_numeric(n, num_digits):
    if num_digits & 1:
        return False
    half = num_digits >> 1
    divisor = power10(half)
    return n // divisor == n % divisor

@njit(cache=True)
def solve_part1_inner(ranges_arr):
    total = 0
    for i in range(len(ranges_arr)):
        start = ranges_arr[i, 0]
        end = ranges_arr[i, 1]
        for n in range(start, end + 1):
            num_digits = count_digits_fast(n)
            if is_repeated_twice_numeric(n, num_digits):
                total += n
    return total

def solve_part1(ranges):
    ranges_arr = np.array(ranges, dtype=np.int64)
    return solve_part1_inner(ranges_arr)

def solve_part2(ranges):
    ranges_arr = np.array(ranges, dtype=np.int64)
    return solve_part2_inner(ranges_arr)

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
