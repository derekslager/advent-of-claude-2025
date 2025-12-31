#!/usr/bin/env python3
"""Day 10: Factory - Button puzzles with light toggling and counter incrementing."""

import re
from typing import List, Tuple

def parse_input(filename: str) -> List[dict]:
    machines = []
    with open(filename) as f:
        for line in f:
            line = line.strip()
            if not line:
                continue

            # Parse indicator lights [.##.]
            lights_match = re.search(r'\[([.#]+)\]', line)
            lights = [1 if c == '#' else 0 for c in lights_match.group(1)]

            # Parse buttons (0,1,2) or (0)
            buttons = []
            for btn_match in re.finditer(r'\(([0-9,]+)\)', line):
                indices = [int(x) for x in btn_match.group(1).split(',')]
                buttons.append(indices)

            # Parse joltage {3,5,4,7}
            jolt_match = re.search(r'\{([0-9,]+)\}', line)
            joltage = [int(x) for x in jolt_match.group(1).split(',')]

            machines.append({
                'lights': lights,
                'buttons': buttons,
                'joltage': joltage
            })
    return machines


def solve_gf2(target: List[int], buttons: List[List[int]]) -> int:
    """Solve linear system over GF(2) to find minimum buttons to press."""
    n_lights = len(target)
    n_buttons = len(buttons)

    if n_buttons == 0:
        return 0 if all(t == 0 for t in target) else -1

    # Build augmented matrix [A | target]
    matrix = []
    for light in range(n_lights):
        row = []
        for btn in buttons:
            row.append(1 if light in btn else 0)
        row.append(target[light])
        matrix.append(row)

    # Gaussian elimination over GF(2)
    pivot_cols = []
    pivot_row = 0

    for col in range(n_buttons):
        # Find pivot
        found = None
        for row in range(pivot_row, n_lights):
            if matrix[row][col] == 1:
                found = row
                break

        if found is None:
            continue

        # Swap rows
        matrix[pivot_row], matrix[found] = matrix[found], matrix[pivot_row]
        pivot_cols.append(col)

        # Eliminate
        for row in range(n_lights):
            if row != pivot_row and matrix[row][col] == 1:
                for c in range(n_buttons + 1):
                    matrix[row][c] ^= matrix[pivot_row][c]

        pivot_row += 1

    # Check for inconsistency
    for row in range(n_lights):
        if all(matrix[row][c] == 0 for c in range(n_buttons)) and matrix[row][n_buttons] == 1:
            return -1

    # Identify free variables (columns not in pivot_cols)
    free_cols = [c for c in range(n_buttons) if c not in pivot_cols]

    # Try all combinations of free variables to find minimum solution
    min_presses = float('inf')

    for mask in range(1 << len(free_cols)):
        solution = [0] * n_buttons

        # Set free variables based on mask
        for i, col in enumerate(free_cols):
            solution[col] = (mask >> i) & 1

        # Back substitute for pivot variables
        valid = True
        for i in range(len(pivot_cols) - 1, -1, -1):
            col = pivot_cols[i]
            val = matrix[i][n_buttons]
            for c in range(col + 1, n_buttons):
                val ^= matrix[i][c] * solution[c]
            solution[col] = val

        if valid:
            min_presses = min(min_presses, sum(solution))

    return min_presses if min_presses != float('inf') else -1


def solve_part1(machines: List[dict]) -> int:
    total = 0
    for machine in machines:
        presses = solve_gf2(machine['lights'], machine['buttons'])
        if presses >= 0:
            total += presses
    return total


def solve_integer_system(target: List[int], buttons: List[List[int]]) -> int:
    """Solve integer system to find minimum button presses."""
    n_counters = len(target)
    n_buttons = len(buttons)

    if n_buttons == 0:
        return 0 if all(t == 0 for t in target) else -1

    # Build matrix: rows are counters, columns are buttons
    # matrix[i][j] = 1 if button j affects counter i
    matrix = []
    for counter in range(n_counters):
        row = [1 if counter in btn else 0 for btn in buttons]
        matrix.append(row)

    # Use scipy for linear programming if available, otherwise use a simpler approach
    # For this puzzle, we'll use a BFS/optimization approach

    # Try to use scipy's linear programming
    try:
        from scipy.optimize import linprog, milp
        from scipy.optimize import LinearConstraint, Bounds
        import numpy as np

        A_eq = np.array(matrix, dtype=float)
        b_eq = np.array(target, dtype=float)
        c = np.ones(n_buttons)  # Minimize sum of presses

        # Use milp for integer constraints
        integrality = np.ones(n_buttons)  # All variables are integers
        bounds = Bounds(lb=0, ub=np.inf)
        constraints = LinearConstraint(A_eq, b_eq, b_eq)

        result = milp(c, constraints=constraints, integrality=integrality, bounds=bounds)

        if result.success:
            return int(round(sum(result.x)))
        else:
            return -1
    except ImportError:
        pass

    # Fallback: greedy + exhaustive for small cases
    # Use a smarter approach based on solving the system

    # Find a particular solution using extended methods
    # For simplicity, try a greedy approach

    from itertools import combinations

    # Try finding minimum by checking combinations of button press counts
    # This is exponential but works for small inputs

    max_presses = max(target) * 2 if target else 0

    # Use dynamic programming or BFS
    from collections import deque

    # State: tuple of current counter values
    initial = tuple([0] * n_counters)
    goal = tuple(target)

    if initial == goal:
        return 0

    visited = {initial: 0}
    queue = deque([(initial, 0)])

    while queue:
        state, presses = queue.popleft()

        for btn in buttons:
            new_state = list(state)
            for idx in btn:
                if idx < n_counters:
                    new_state[idx] += 1
            new_state = tuple(new_state)

            if new_state == goal:
                return presses + 1

            # Prune: don't exceed target
            if all(new_state[i] <= target[i] for i in range(n_counters)):
                if new_state not in visited:
                    visited[new_state] = presses + 1
                    queue.append((new_state, presses + 1))

    return -1


def solve_part2(machines: List[dict]) -> int:
    total = 0
    for machine in machines:
        presses = solve_integer_system(machine['joltage'], machine['buttons'])
        if presses >= 0:
            total += presses
    return total


if __name__ == '__main__':
    import time

    machines = parse_input('../resources/day10-input.txt')

    start = time.perf_counter()
    p1 = solve_part1(machines)
    t1 = (time.perf_counter() - start) * 1000

    start = time.perf_counter()
    p2 = solve_part2(machines)
    t2 = (time.perf_counter() - start) * 1000

    print(f"Part 1: {p1} ({t1:.2f}ms)")
    print(f"Part 2: {p2} ({t2:.2f}ms)")
