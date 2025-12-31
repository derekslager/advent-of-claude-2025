const fs = require('fs');
const path = require('path');

function parseInput(filename) {
    const content = fs.readFileSync(filename, 'utf8').trim();
    const parts = content.split('\n\n');

    const ranges = parts[0].split('\n').filter(line => line.includes('-')).map(line => {
        const [a, b] = line.split('-');
        return [BigInt(a), BigInt(b)];
    });

    const ids = parts.length > 1
        ? parts[1].split('\n').filter(l => l.trim()).map(l => BigInt(l.trim()))
        : [];

    return { ranges, ids };
}

function solvePart1(ranges, ids) {
    let count = 0;
    for (const id of ids) {
        for (const [start, end] of ranges) {
            if (id >= start && id <= end) {
                count++;
                break;
            }
        }
    }
    return count;
}

function solvePart2(ranges) {
    const sorted = [...ranges].sort((a, b) => {
        if (a[0] < b[0]) return -1;
        if (a[0] > b[0]) return 1;
        return 0;
    });

    const merged = [];
    for (const [start, end] of sorted) {
        if (merged.length > 0 && start <= merged[merged.length - 1][1] + 1n) {
            merged[merged.length - 1][1] = merged[merged.length - 1][1] > end ? merged[merged.length - 1][1] : end;
        } else {
            merged.push([start, end]);
        }
    }

    let total = 0n;
    for (const [start, end] of merged) {
        total += end - start + 1n;
    }
    return total;
}

function main() {
    const inputFile = path.join(__dirname, '..', 'resources', 'day5-input.txt');
    const { ranges, ids } = parseInput(inputFile);

    let start = performance.now();
    const p1 = solvePart1(ranges, ids);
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
