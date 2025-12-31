#!/usr/bin/env python3
import time
from pathlib import Path
import heapq

def parse_input(filename):
    points = []
    with open(filename) as f:
        for line in f:
            line = line.strip()
            if line:
                x, y, z = map(int, line.split(','))
                points.append((x, y, z))
    return points

class UnionFind:
    def __init__(self, n):
        self.parent = list(range(n))
        self.rank = [0] * n
        self.size = [1] * n

    def find(self, x):
        if self.parent[x] != x:
            self.parent[x] = self.find(self.parent[x])
        return self.parent[x]

    def union(self, x, y):
        px, py = self.find(x), self.find(y)
        if px == py:
            return False
        if self.rank[px] < self.rank[py]:
            px, py = py, px
        self.parent[py] = px
        self.size[px] += self.size[py]
        if self.rank[px] == self.rank[py]:
            self.rank[px] += 1
        return True

    def get_size(self, x):
        return self.size[self.find(x)]

def dist_sq(p1, p2):
    return (p1[0] - p2[0])**2 + (p1[1] - p2[1])**2 + (p1[2] - p2[2])**2

def solve_part1(points):
    n = len(points)
    # Generate all pairs with distances
    edges = []
    for i in range(n):
        for j in range(i + 1, n):
            d = dist_sq(points[i], points[j])
            edges.append((d, i, j))

    # Sort by distance
    edges.sort()

    uf = UnionFind(n)
    connections = 0

    for d, i, j in edges:
        if connections >= 1000:
            break
        if uf.find(i) != uf.find(j):
            uf.union(i, j)
            connections += 1
        else:
            connections += 1  # Still counts as an attempted connection

    # Find sizes of all circuits
    circuit_sizes = {}
    for i in range(n):
        root = uf.find(i)
        circuit_sizes[root] = uf.get_size(i)

    sizes = sorted(circuit_sizes.values(), reverse=True)
    if len(sizes) >= 3:
        return sizes[0] * sizes[1] * sizes[2]
    elif len(sizes) == 2:
        return sizes[0] * sizes[1]
    elif len(sizes) == 1:
        return sizes[0]
    return 0

def solve_part2(points):
    n = len(points)
    # Generate all pairs with distances
    edges = []
    for i in range(n):
        for j in range(i + 1, n):
            d = dist_sq(points[i], points[j])
            edges.append((d, i, j))

    # Sort by distance
    edges.sort()

    uf = UnionFind(n)
    last_i, last_j = 0, 0

    for d, i, j in edges:
        if uf.find(i) != uf.find(j):
            uf.union(i, j)
            last_i, last_j = i, j
            # Check if all connected
            if uf.get_size(i) == n:
                break

    return points[last_i][0] * points[last_j][0]

def main():
    input_file = Path(__file__).parent.parent / "resources" / "day8-input.txt"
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
