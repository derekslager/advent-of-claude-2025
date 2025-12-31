const fs = require('fs');
const path = require('path');

function parseInput(filename) {
    return fs.readFileSync(filename, 'utf8').split('\n').filter(line => line.length > 0);
}

function findStart(grid) {
    for (let r = 0; r < grid.length; r++) {
        for (let c = 0; c < grid[r].length; c++) {
            if (grid[r][c] === 'S') {
                return [r, c];
            }
        }
    }
    return null;
}

function solvePart1(grid) {
    const rows = grid.length;
    const cols = grid[0] ? grid[0].length : 0;
    const start = findStart(grid);
    if (!start) return 0;

    // For Part 1, beams merge at same position
    let beamPositions = new Set([start[1]]);
    let splits = 0;
    let r = start[0];

    while (r < rows - 1 && beamPositions.size > 0) {
        r++;
        const newPositions = new Set();

        for (const c of beamPositions) {
            if (c < 0 || c >= cols) continue;
            if (r < grid.length && c < grid[r].length && grid[r][c] === '^') {
                splits++;
                if (c - 1 >= 0) newPositions.add(c - 1);
                if (c + 1 < cols) newPositions.add(c + 1);
            } else {
                newPositions.add(c);
            }
        }

        beamPositions = newPositions;
    }

    return splits;
}

function solvePart2(grid) {
    const rows = grid.length;
    const cols = grid[0] ? grid[0].length : 0;
    const start = findStart(grid);
    if (!start) return 0n;

    // Track timeline counts at each column position
    let timelineCounts = new Map();
    timelineCounts.set(start[1], 1n);

    let r = start[0];

    while (r < rows - 1 && timelineCounts.size > 0) {
        r++;
        const newCounts = new Map();

        for (const [c, count] of timelineCounts) {
            if (c < 0 || c >= cols) continue;
            if (r < grid.length && c < grid[r].length && grid[r][c] === '^') {
                // Split: each timeline becomes 2
                if (c - 1 >= 0) {
                    newCounts.set(c - 1, (newCounts.get(c - 1) || 0n) + count);
                }
                if (c + 1 < cols) {
                    newCounts.set(c + 1, (newCounts.get(c + 1) || 0n) + count);
                }
            } else {
                newCounts.set(c, (newCounts.get(c) || 0n) + count);
            }
        }

        timelineCounts = newCounts;
    }

    let total = 0n;
    for (const count of timelineCounts.values()) {
        total += count;
    }
    return total;
}

function main() {
    const inputFile = path.join(__dirname, '..', 'resources', 'day7-input.txt');
    const grid = parseInput(inputFile);

    let start = performance.now();
    const p1 = solvePart1(grid);
    const t1 = performance.now() - start;

    start = performance.now();
    const p2 = solvePart2(grid);
    const t2 = performance.now() - start;

    console.log(`Part 1: ${p1} (${t1.toFixed(2)}ms)`);
    console.log(`Part 2: ${p2} (${t2.toFixed(2)}ms)`);
}

module.exports = { parseInput, solvePart1, solvePart2 };

if (require.main === module) {
    main();
}
