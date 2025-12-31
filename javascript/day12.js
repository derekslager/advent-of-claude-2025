const fs = require('fs');

function parseInput(filename) {
    const content = fs.readFileSync(filename, 'utf8').trim();
    const parts = content.split('\n\n');

    const shapes = [];
    const regions = [];

    for (const part of parts) {
        const lines = part.trim().split('\n');
        const firstLine = lines[0];

        if (firstLine[0].match(/\d/) && firstLine.includes(':') && !firstLine.includes('x')) {
            // Shape definition
            const cells = new Set();
            for (let row = 1; row < lines.length; row++) {
                for (let col = 0; col < lines[row].length; col++) {
                    if (lines[row][col] === '#') {
                        cells.add(`${row - 1},${col}`);
                    }
                }
            }
            shapes.push(cells);
        } else {
            // Region definitions
            for (const line of lines) {
                if (line.includes('x') && line.includes(':')) {
                    const [dims, counts] = line.split(':');
                    const [w, h] = dims.split('x').map(Number);
                    const quantities = counts.trim().split(/\s+/).map(Number);
                    regions.push({ w, h, quantities });
                }
            }
        }
    }

    return { shapes, regions };
}

function solvePart1(shapes, regions) {
    const shapeSizes = shapes.map(s => s.size);

    let count = 0;
    for (const { w, h, quantities } of regions) {
        let totalCells = 0;
        for (let i = 0; i < quantities.length; i++) {
            totalCells += quantities[i] * shapeSizes[i];
        }
        if (totalCells <= w * h) {
            count++;
        }
    }

    return count;
}

if (require.main === module) {
    const { shapes, regions } = parseInput('../resources/day12-input.txt');

    let start = performance.now();
    const p1 = solvePart1(shapes, regions);
    const t1 = performance.now() - start;

    console.log(`Part 1: ${p1} (${t1.toFixed(2)}ms)`);
}

module.exports = { parseInput, solvePart1 };
