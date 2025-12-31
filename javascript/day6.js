const fs = require('fs');
const path = require('path');

function parseInput(filename) {
    return fs.readFileSync(filename, 'utf8').split('\n').filter(line => line.length > 0);
}

function parseProblems(lines) {
    if (lines.length === 0) return [];

    const width = Math.max(...lines.map(l => l.length));
    lines = lines.map(l => l.padEnd(width));

    const problems = [];
    let col = 0;
    while (col < width) {
        while (col < width && lines.every(l => l[col] === ' ')) col++;
        if (col >= width) break;

        const startCol = col;
        while (col < width && !lines.every(l => l[col] === ' ')) col++;

        const problemLines = lines.map(l => l.slice(startCol, col));
        if (problemLines.length > 0) problems.push(problemLines);
    }
    return problems;
}

function solveProblemPart1(problemLines) {
    const numbers = [];
    let operator = null;

    for (const line of problemLines) {
        const stripped = line.trim();
        if (stripped === '+' || stripped === '*') {
            operator = stripped;
        } else if (stripped) {
            const numStr = stripped.replace(/\D/g, '');
            if (numStr) numbers.push(BigInt(numStr));
        }
    }

    if (numbers.length === 0 || !operator) return 0n;

    if (operator === '+') {
        return numbers.reduce((a, b) => a + b, 0n);
    } else {
        return numbers.reduce((a, b) => a * b, 1n);
    }
}

function solveProblemPart2(problemLines) {
    if (problemLines.length === 0) return 0n;

    const width = problemLines[0].length;
    const numRows = problemLines.length - 1;
    let operator = problemLines[problemLines.length - 1].trim();

    if (operator !== '+' && operator !== '*') {
        for (const line of problemLines) {
            for (const c of line) {
                if (c === '+' || c === '*') {
                    operator = c;
                    break;
                }
            }
        }
    }

    const numbers = [];
    for (let col = width - 1; col >= 0; col--) {
        let numStr = '';
        for (let row = 0; row < numRows; row++) {
            const ch = problemLines[row][col];
            if (ch >= '0' && ch <= '9') numStr += ch;
        }
        if (numStr) numbers.push(BigInt(numStr));
    }

    if (numbers.length === 0 || (operator !== '+' && operator !== '*')) return 0n;

    if (operator === '+') {
        return numbers.reduce((a, b) => a + b, 0n);
    } else {
        return numbers.reduce((a, b) => a * b, 1n);
    }
}

function solvePart1(lines) {
    const problems = parseProblems(lines);
    return problems.reduce((sum, p) => sum + solveProblemPart1(p), 0n);
}

function solvePart2(lines) {
    const problems = parseProblems(lines);
    return problems.reduce((sum, p) => sum + solveProblemPart2(p), 0n);
}

function main() {
    const inputFile = path.join(__dirname, '..', 'resources', 'day6-input.txt');
    const lines = parseInput(inputFile);

    let start = performance.now();
    const p1 = solvePart1(lines);
    const t1 = performance.now() - start;

    start = performance.now();
    const p2 = solvePart2(lines);
    const t2 = performance.now() - start;

    console.log(`Part 1: ${p1} (${t1.toFixed(2)}ms)`);
    console.log(`Part 2: ${p2} (${t2.toFixed(2)}ms)`);
}

module.exports = { parseInput, solvePart1, solvePart2 };

if (require.main === module) {
    main();
}
