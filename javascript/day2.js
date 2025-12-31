const fs = require('fs');
const path = require('path');

function parseInput(filename) {
    const content = fs.readFileSync(filename, 'utf8').trim();
    const ranges = [];
    for (const part of content.split(',')) {
        if (part.includes('-')) {
            const [start, end] = part.split('-').map(Number);
            ranges.push([start, end]);
        }
    }
    return ranges;
}

function isRepeatedTwice(n) {
    const s = n.toString();
    if (s.length % 2 !== 0) return false;
    const half = s.length / 2;
    return s.slice(0, half) === s.slice(half);
}

function isRepeatedPattern(n) {
    const s = n.toString();
    const len = s.length;
    for (let patternLen = 1; patternLen <= len / 2; patternLen++) {
        if (len % patternLen === 0) {
            const pattern = s.slice(0, patternLen);
            if (pattern.repeat(len / patternLen) === s) {
                return true;
            }
        }
    }
    return false;
}

function solvePart1(ranges) {
    let total = 0n;
    for (const [start, end] of ranges) {
        for (let n = start; n <= end; n++) {
            if (isRepeatedTwice(n)) {
                total += BigInt(n);
            }
        }
    }
    return total;
}

function solvePart2(ranges) {
    let total = 0n;
    for (const [start, end] of ranges) {
        for (let n = start; n <= end; n++) {
            if (isRepeatedPattern(n)) {
                total += BigInt(n);
            }
        }
    }
    return total;
}

function main() {
    const inputFile = path.join(__dirname, '..', 'resources', 'day2-input.txt');
    const ranges = parseInput(inputFile);

    let start = performance.now();
    const p1 = solvePart1(ranges);
    const t1 = performance.now() - start;

    start = performance.now();
    const p2 = solvePart2(ranges);
    const t2 = performance.now() - start;

    console.log(`Part 1: ${p1} (${t1.toFixed(2)}ms)`);
    console.log(`Part 2: ${p2} (${t2.toFixed(2)}ms)`);
}

module.exports = { parseInput, solvePart1, solvePart2 };

if (require.main === module) {
    main();
}
