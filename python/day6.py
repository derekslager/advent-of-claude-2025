#!/usr/bin/env python3
import time
from pathlib import Path

def parse_input(filename):
    with open(filename) as f:
        return [line.rstrip('\n') for line in f if line.strip()]

def parse_problems(lines):
    if not lines:
        return []

    width = max(len(line) for line in lines)
    lines = [line.ljust(width) for line in lines]

    problems = []
    col = 0
    while col < width:
        while col < width and all(line[col] == ' ' for line in lines):
            col += 1
        if col >= width:
            break

        start_col = col
        while col < width and not all(line[col] == ' ' for line in lines):
            col += 1

        problem_lines = []
        for line in lines:
            problem_lines.append(line[start_col:col])

        if problem_lines:
            problems.append(problem_lines)

    return problems

def solve_problem_part1(problem_lines):
    # Each row is a number, last row has operator
    numbers = []
    operator = None

    for line in problem_lines:
        stripped = line.strip()
        if stripped in ['+', '*']:
            operator = stripped
        elif stripped:
            # Extract digits from line
            num_str = ''.join(c for c in stripped if c.isdigit())
            if num_str:
                numbers.append(int(num_str))

    if not numbers or not operator:
        return 0

    if operator == '+':
        return sum(numbers)
    else:
        result = 1
        for n in numbers:
            result *= n
        return result

def solve_problem_part2(problem_lines):
    # Each column is a number (top=most significant), read columns right-to-left
    if not problem_lines:
        return 0

    width = len(problem_lines[0])
    num_rows = len(problem_lines) - 1  # Exclude operator row
    operator = problem_lines[-1].strip()

    if operator not in ['+', '*']:
        # Find operator
        for line in problem_lines:
            for c in line:
                if c in '+*':
                    operator = c
                    break

    # Build numbers from columns (right to left)
    numbers = []
    for col in range(width - 1, -1, -1):
        num_str = ''
        for row in range(num_rows):
            ch = problem_lines[row][col]
            if ch.isdigit():
                num_str += ch
        if num_str:
            numbers.append(int(num_str))

    if not numbers or operator not in ['+', '*']:
        return 0

    if operator == '+':
        return sum(numbers)
    else:
        result = 1
        for n in numbers:
            result *= n
        return result

def solve_part1(lines):
    problems = parse_problems(lines)
    return sum(solve_problem_part1(p) for p in problems)

def solve_part2(lines):
    problems = parse_problems(lines)
    return sum(solve_problem_part2(p) for p in problems)

def main():
    input_file = Path(__file__).parent.parent / "resources" / "day6-input.txt"
    lines = parse_input(input_file)

    start = time.perf_counter()
    p1 = solve_part1(lines)
    t1 = time.perf_counter() - start

    start = time.perf_counter()
    p2 = solve_part2(lines)
    t2 = time.perf_counter() - start

    print(f"Part 1: {p1} ({t1*1000:.2f}ms)")
    print(f"Part 2: {p2} ({t2*1000:.2f}ms)")

if __name__ == "__main__":
    main()
