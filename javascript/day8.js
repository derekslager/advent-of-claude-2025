const fs = require('fs');
const path = require('path');

function parseInput(filename) {
    const points = [];
    const content = fs.readFileSync(filename, 'utf8');
    for (const line of content.split('\n')) {
        const trimmed = line.trim();
        if (trimmed) {
            const [x, y, z] = trimmed.split(',').map(Number);
            points.push([x, y, z]);
        }
    }
    return points;
}

class UnionFind {
    constructor(n) {
        this.parent = Array.from({ length: n }, (_, i) => i);
        this.rank = new Array(n).fill(0);
        this.size = new Array(n).fill(1);
    }

    find(x) {
        if (this.parent[x] !== x) {
            this.parent[x] = this.find(this.parent[x]);
        }
        return this.parent[x];
    }

    union(x, y) {
        let px = this.find(x);
        let py = this.find(y);
        if (px === py) return false;

        if (this.rank[px] < this.rank[py]) {
            [px, py] = [py, px];
        }
        this.parent[py] = px;
        this.size[px] += this.size[py];
        if (this.rank[px] === this.rank[py]) {
            this.rank[px]++;
        }
        return true;
    }

    getSize(x) {
        return this.size[this.find(x)];
    }
}

function distSq(p1, p2) {
    return (p1[0] - p2[0]) ** 2 + (p1[1] - p2[1]) ** 2 + (p1[2] - p2[2]) ** 2;
}

function solvePart1(points) {
    const n = points.length;
    const edges = [];

    for (let i = 0; i < n; i++) {
        for (let j = i + 1; j < n; j++) {
            const d = distSq(points[i], points[j]);
            edges.push([d, i, j]);
        }
    }

    edges.sort((a, b) => a[0] - b[0]);

    const uf = new UnionFind(n);
    let connections = 0;

    for (const [d, i, j] of edges) {
        if (connections >= 1000) break;
        if (uf.find(i) !== uf.find(j)) {
            uf.union(i, j);
        }
        connections++;
    }

    // Find sizes of all circuits
    const circuitSizes = new Map();
    for (let i = 0; i < n; i++) {
        const root = uf.find(i);
        circuitSizes.set(root, uf.getSize(i));
    }

    const sizes = Array.from(circuitSizes.values()).sort((a, b) => b - a);

    if (sizes.length >= 3) {
        return sizes[0] * sizes[1] * sizes[2];
    } else if (sizes.length === 2) {
        return sizes[0] * sizes[1];
    } else if (sizes.length === 1) {
        return sizes[0];
    }
    return 0;
}

function solvePart2(points) {
    const n = points.length;
    const edges = [];

    for (let i = 0; i < n; i++) {
        for (let j = i + 1; j < n; j++) {
            const d = distSq(points[i], points[j]);
            edges.push([d, i, j]);
        }
    }

    edges.sort((a, b) => a[0] - b[0]);

    const uf = new UnionFind(n);
    let lastI = 0, lastJ = 0;

    for (const [d, i, j] of edges) {
        if (uf.find(i) !== uf.find(j)) {
            uf.union(i, j);
            lastI = i;
            lastJ = j;
            if (uf.getSize(i) === n) break;
        }
    }

    return points[lastI][0] * points[lastJ][0];
}

function main() {
    const inputFile = path.join(__dirname, '..', 'resources', 'day8-input.txt');
    const points = parseInput(inputFile);

    let start = performance.now();
    const p1 = solvePart1(points);
    const t1 = performance.now() - start;

    start = performance.now();
    const p2 = solvePart2(points);
    const t2 = performance.now() - start;

    console.log(`Part 1: ${p1} (${t1.toFixed(2)}ms)`);
    console.log(`Part 2: ${p2} (${t2.toFixed(2)}ms)`);
}

module.exports = { parseInput, solvePart1, solvePart2 };

if (require.main === module) {
    main();
}
