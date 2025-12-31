const fs = require('fs');
const path = require('path');

function parseInput(filename) {
    return fs.readFileSync(filename, 'utf8').trim().split('\n').filter(Boolean);
}

function maxJoltage2(bank) {
    let maxVal = 0;
    const n = bank.length;
    for (let i = 0; i < n; i++) {
        for (let j = i + 1; j < n; j++) {
            const val = parseInt(bank[i] + bank[j], 10);
            maxVal = Math.max(maxVal, val);
        }
    }
    return maxVal;
}

function maxJoltage12(bank) {
    const n = bank.length;
    const result = [];
    let start = 0;

    for (let i = 0; i < 12; i++) {
        const remainingPicks = 12 - i - 1;
        let bestDigit = '0';
        let bestIdx = -1;
        const end = n - remainingPicks;

        for (let j = start; j < end; j++) {
            if (bank[j] > bestDigit) {
                bestDigit = bank[j];
                bestIdx = j;
            }
        }
        result.push(bestDigit);
        start = bestIdx + 1;
    }

    return BigInt(result.join(''));
}

function solvePart1(banks) {
    return banks.reduce((sum, bank) => sum + maxJoltage2(bank), 0);
}

function solvePart2(banks) {
    return banks.reduce((sum, bank) => sum + maxJoltage12(bank), 0n);
}

function main() {
    const inputFile = path.join(__dirname, '..', 'resources', 'day3-input.txt');
    const banks = parseInput(inputFile);

    let start = performance.now();
    const p1 = solvePart1(banks);
    const t1 = performance.now() - start;

    start = performance.now();
    const p2 = solvePart2(banks);
    const t2 = performance.now() - start;

    console.log(`Part 1: ${p1} (${t1.toFixed(2)}ms)`);
    console.log(`Part 2: ${p2} (${t2.toFixed(2)}ms)`);
}

module.exports = { parseInput, solvePart1, solvePart2 };

if (require.main === module) {
    main();
}
