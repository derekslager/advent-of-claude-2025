#!/usr/bin/env python3
"""Day 11: Reactor - Path counting in a directed graph."""

from typing import Dict, List
from functools import lru_cache


def parse_input(filename: str) -> Dict[str, List[str]]:
    graph = {}
    with open(filename) as f:
        for line in f:
            line = line.strip()
            if not line:
                continue
            parts = line.split(':')
            source = parts[0].strip()
            targets = parts[1].strip().split()
            graph[source] = targets
    return graph


def count_paths(graph: Dict[str, List[str]], start: str, end: str) -> int:
    """Count all paths from start to end using memoization."""
    @lru_cache(maxsize=None)
    def dfs(node: str) -> int:
        if node == end:
            return 1
        if node not in graph:
            return 0
        return sum(dfs(neighbor) for neighbor in graph[node])

    return dfs(start)


def solve_part1(graph: Dict[str, List[str]]) -> int:
    return count_paths(graph, 'you', 'out')


def solve_part2(graph: Dict[str, List[str]]) -> int:
    # Count paths from svr to out that visit both dac and fft
    # Two possible orderings: svr->dac->fft->out or svr->fft->dac->out

    # Path 1: svr -> ... -> dac -> ... -> fft -> ... -> out
    svr_to_dac = count_paths(graph, 'svr', 'dac')
    dac_to_fft = count_paths(graph, 'dac', 'fft')
    fft_to_out = count_paths(graph, 'fft', 'out')
    path1 = svr_to_dac * dac_to_fft * fft_to_out

    # Path 2: svr -> ... -> fft -> ... -> dac -> ... -> out
    svr_to_fft = count_paths(graph, 'svr', 'fft')
    fft_to_dac = count_paths(graph, 'fft', 'dac')
    dac_to_out = count_paths(graph, 'dac', 'out')
    path2 = svr_to_fft * fft_to_dac * dac_to_out

    return path1 + path2


if __name__ == '__main__':
    import time

    graph = parse_input('../resources/day11-input.txt')

    start = time.perf_counter()
    p1 = solve_part1(graph)
    t1 = (time.perf_counter() - start) * 1000

    start = time.perf_counter()
    p2 = solve_part2(graph)
    t2 = (time.perf_counter() - start) * 1000

    print(f"Part 1: {p1} ({t1:.2f}ms)")
    print(f"Part 2: {p2} ({t2:.2f}ms)")
