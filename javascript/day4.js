const fs = require('fs');
const path = require('path');

function parseInput(filename) {
    return fs.readFileSync(filename, 'utf8').split('\n').filter(line => line.length > 0);
}

function countNeighbors(grid, row, col) {
    let count = 0;
    const rows = grid.length;
    const cols = grid[0].length;
    for (let dr = -1; dr <= 1; dr++) {
        for (let dc = -1; dc <= 1; dc++) {
            if (dr === 0 && dc === 0) continue;
            const nr = row + dr, nc = col + dc;
            if (nr >= 0 && nr < rows && nc >= 0 && nc < cols && grid[nr][nc] === '@') {
                count++;
            }
        }
    }
    return count;
}

function findAccessible(grid) {
    const accessible = new Set();
    const rows = grid.length;
    const cols = grid[0].length;
    for (let r = 0; r < rows; r++) {
        for (let c = 0; c < cols; c++) {
            if (grid[r][c] === '@' && countNeighbors(grid, r, c) < 4) {
                accessible.add(`${r},${c}`);
            }
        }
    }
    return accessible;
}

function solvePart1(grid) {
    return findAccessible(grid).size;
}

function solvePart2(grid) {
    grid = grid.map(row => row.split(''));
    let total = 0;
    while (true) {
        const accessible = findAccessible(grid.map(row => row.join('')));
        if (accessible.size === 0) break;
        total += accessible.size;
        for (const key of accessible) {
            const [r, c] = key.split(',').map(Number);
            grid[r][c] = '.';
        }
    }
    return total;
}

function main() {
    const inputFile = path.join(__dirname, '..', 'resources', 'day4-input.txt');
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
