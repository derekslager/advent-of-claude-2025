use std::fs;
use std::path::Path;

pub fn parse_input(path: &Path) -> Vec<(i64, i64, i64)> {
    fs::read_to_string(path)
        .unwrap()
        .lines()
        .filter(|l| !l.is_empty())
        .map(|l| {
            let parts: Vec<i64> = l.split(',').map(|s| s.parse().unwrap()).collect();
            (parts[0], parts[1], parts[2])
        })
        .collect()
}

struct UnionFind {
    parent: Vec<usize>,
    rank: Vec<usize>,
    size: Vec<usize>,
}

impl UnionFind {
    fn new(n: usize) -> Self {
        UnionFind {
            parent: (0..n).collect(),
            rank: vec![0; n],
            size: vec![1; n],
        }
    }

    fn find(&mut self, x: usize) -> usize {
        if self.parent[x] != x {
            self.parent[x] = self.find(self.parent[x]);
        }
        self.parent[x]
    }

    fn union(&mut self, x: usize, y: usize) -> bool {
        let mut px = self.find(x);
        let mut py = self.find(y);
        if px == py {
            return false;
        }
        if self.rank[px] < self.rank[py] {
            std::mem::swap(&mut px, &mut py);
        }
        self.parent[py] = px;
        self.size[px] += self.size[py];
        if self.rank[px] == self.rank[py] {
            self.rank[px] += 1;
        }
        true
    }

    fn get_size(&mut self, x: usize) -> usize {
        let p = self.find(x);
        self.size[p]
    }
}

fn dist_sq(p1: &(i64, i64, i64), p2: &(i64, i64, i64)) -> i64 {
    (p1.0 - p2.0).pow(2) + (p1.1 - p2.1).pow(2) + (p1.2 - p2.2).pow(2)
}

pub fn solve_part1(points: &[(i64, i64, i64)]) -> u64 {
    let n = points.len();
    let mut edges: Vec<(i64, usize, usize)> = Vec::new();

    for i in 0..n {
        for j in (i + 1)..n {
            let d = dist_sq(&points[i], &points[j]);
            edges.push((d, i, j));
        }
    }

    edges.sort_by_key(|e| e.0);

    let mut uf = UnionFind::new(n);
    let mut connections = 0;

    for &(_, i, j) in &edges {
        if connections >= 1000 {
            break;
        }
        if uf.find(i) != uf.find(j) {
            uf.union(i, j);
        }
        connections += 1;
    }

    let mut circuit_sizes: std::collections::HashMap<usize, usize> = std::collections::HashMap::new();
    for i in 0..n {
        let root = uf.find(i);
        circuit_sizes.insert(root, uf.get_size(i));
    }

    let mut sizes: Vec<usize> = circuit_sizes.values().copied().collect();
    sizes.sort_by(|a, b| b.cmp(a));

    if sizes.len() >= 3 {
        (sizes[0] * sizes[1] * sizes[2]) as u64
    } else if sizes.len() == 2 {
        (sizes[0] * sizes[1]) as u64
    } else if sizes.len() == 1 {
        sizes[0] as u64
    } else {
        0
    }
}

pub fn solve_part2(points: &[(i64, i64, i64)]) -> i64 {
    let n = points.len();
    let mut edges: Vec<(i64, usize, usize)> = Vec::new();

    for i in 0..n {
        for j in (i + 1)..n {
            let d = dist_sq(&points[i], &points[j]);
            edges.push((d, i, j));
        }
    }

    edges.sort_by_key(|e| e.0);

    let mut uf = UnionFind::new(n);
    let mut last_i = 0;
    let mut last_j = 0;

    for &(_, i, j) in &edges {
        if uf.find(i) != uf.find(j) {
            uf.union(i, j);
            last_i = i;
            last_j = j;
            if uf.get_size(i) == n {
                break;
            }
        }
    }

    points[last_i].0 * points[last_j].0
}
