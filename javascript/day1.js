const fs = require('fs');
const path = require('path');

function parseInput(filename) {
    return fs.readFileSync(filename, 'utf8').trim().split('\n').filter(Boolean);
}

function parseRotation(rot) {
    const direction = rot[0];
    const amount = parseInt(rot.slice(1), 10);
    return { sign: direction === 'R' ? 1 : -1, amount };
}

function solvePart1(rotations) {
    let pos = 50;
    let count = 0;
    for (const rot of rotations) {
        const { sign, amount } = parseRotation(rot);
        pos = ((pos + sign * amount) % 100 + 100) % 100;
        if (pos === 0) count++;
    }
    return count;
}

function solvePart2(rotations) {
    let pos = 50;
    let count = 0;
    for (const rot of rotations) {
        const { sign, amount } = parseRotation(rot);
        for (let i = 0; i < amount; i++) {
            pos = ((pos + sign) % 100 + 100) % 100;
            if (pos === 0) count++;
        }
    }
    return count;
}

function main() {
    const inputFile = path.join(__dirname, '..', 'resources', 'day1-input.txt');
    const rotations = parseInput(inputFile);

    let start = performance.now();
    const p1 = solvePart1(rotations);
    const t1 = performance.now() - start;

    start = performance.now();
    const p2 = solvePart2(rotations);
    const t2 = performance.now() - start;

    console.log(`Part 1: ${p1} (${t1.toFixed(2)}ms)`);
    console.log(`Part 2: ${p2} (${t2.toFixed(2)}ms)`);
}

module.exports = { parseInput, solvePart1, solvePart2 };

if (require.main === module) {
    main();
}
