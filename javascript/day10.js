const fs = require('fs');

const highsPromise = require('highs')();

function parseInput(filename) {
    const lines = fs.readFileSync(filename, 'utf8').trim().split('\n');
    const machines = [];

    for (const line of lines) {
        if (!line.trim()) continue;

        // Parse indicator lights [.##.]
        const lightsMatch = line.match(/\[([.#]+)\]/);
        const lights = lightsMatch[1].split('').map(c => c === '#' ? 1 : 0);

        // Parse buttons (0,1,2) or (0)
        const buttons = [];
        const btnRegex = /\(([0-9,]+)\)/g;
        let match;
        while ((match = btnRegex.exec(line)) !== null) {
            buttons.push(match[1].split(',').map(Number));
        }

        // Parse joltage {3,5,4,7}
        const joltMatch = line.match(/\{([0-9,]+)\}/);
        const joltage = joltMatch[1].split(',').map(Number);

        machines.push({ lights, buttons, joltage });
    }

    return machines;
}

function solveGF2(target, buttons) {
    const nLights = target.length;
    const nButtons = buttons.length;

    if (nButtons === 0) {
        return target.every(t => t === 0) ? 0 : -1;
    }

    // Build augmented matrix
    const matrix = [];
    for (let light = 0; light < nLights; light++) {
        const row = [];
        for (const btn of buttons) {
            row.push(btn.includes(light) ? 1 : 0);
        }
        row.push(target[light]);
        matrix.push(row);
    }

    // Gaussian elimination over GF(2)
    const pivotCols = [];
    let pivotRow = 0;

    for (let col = 0; col < nButtons; col++) {
        let found = -1;
        for (let row = pivotRow; row < nLights; row++) {
            if (matrix[row][col] === 1) {
                found = row;
                break;
            }
        }

        if (found === -1) continue;

        // Swap rows
        [matrix[pivotRow], matrix[found]] = [matrix[found], matrix[pivotRow]];
        pivotCols.push(col);

        // Eliminate
        for (let row = 0; row < nLights; row++) {
            if (row !== pivotRow && matrix[row][col] === 1) {
                for (let c = 0; c <= nButtons; c++) {
                    matrix[row][c] ^= matrix[pivotRow][c];
                }
            }
        }

        pivotRow++;
    }

    // Check for inconsistency
    for (let row = 0; row < nLights; row++) {
        let allZero = true;
        for (let c = 0; c < nButtons; c++) {
            if (matrix[row][c] !== 0) {
                allZero = false;
                break;
            }
        }
        if (allZero && matrix[row][nButtons] === 1) {
            return -1;
        }
    }

    // Find free variables
    const freeCols = [];
    for (let c = 0; c < nButtons; c++) {
        if (!pivotCols.includes(c)) {
            freeCols.push(c);
        }
    }

    // Try all combinations of free variables
    let minPresses = Infinity;

    for (let mask = 0; mask < (1 << freeCols.length); mask++) {
        const solution = new Array(nButtons).fill(0);

        // Set free variables
        for (let i = 0; i < freeCols.length; i++) {
            solution[freeCols[i]] = (mask >> i) & 1;
        }

        // Back substitute
        for (let i = pivotCols.length - 1; i >= 0; i--) {
            const col = pivotCols[i];
            let val = matrix[i][nButtons];
            for (let c = col + 1; c < nButtons; c++) {
                val ^= matrix[i][c] * solution[c];
            }
            solution[col] = val;
        }

        const presses = solution.reduce((a, b) => a + b, 0);
        minPresses = Math.min(minPresses, presses);
    }

    return minPresses === Infinity ? -1 : minPresses;
}

function solvePart1(machines) {
    let total = 0;
    for (const machine of machines) {
        const presses = solveGF2(machine.lights, machine.buttons);
        if (presses >= 0) {
            total += presses;
        }
    }
    return total;
}

function solveIntegerSystemHiGHS(target, buttons, solver) {
    const nCounters = target.length;
    const nButtons = buttons.length;

    if (nButtons === 0) {
        return target.every(t => t === 0) ? 0 : -1;
    }

    if (target.every(t => t === 0)) {
        return 0;
    }

    const maxVal = Math.max(...target) + 10;

    // Build LP format problem
    let lp = 'Minimize\n obj:';
    for (let i = 0; i < nButtons; i++) {
        lp += ` + x${i}`;
    }
    lp += '\nSubject To\n';

    for (let counter = 0; counter < nCounters; counter++) {
        const terms = [];
        for (let btnIdx = 0; btnIdx < nButtons; btnIdx++) {
            if (buttons[btnIdx].includes(counter)) {
                terms.push(`x${btnIdx}`);
            }
        }
        if (terms.length > 0) {
            lp += ` c${counter}: ${terms.join(' + ')} = ${target[counter]}\n`;
        } else if (target[counter] !== 0) {
            return -1;
        }
    }

    lp += 'Bounds\n';
    for (let i = 0; i < nButtons; i++) {
        lp += ` 0 <= x${i} <= ${maxVal}\n`;
    }

    lp += 'General\n';
    for (let i = 0; i < nButtons; i++) {
        lp += ` x${i}\n`;
    }

    lp += 'End\n';

    try {
        const result = solver.solve(lp);
        if (result.Status === 'Optimal') {
            let total = 0;
            for (let i = 0; i < nButtons; i++) {
                const val = result.Columns[`x${i}`];
                if (val) total += Math.round(val.Primal);
            }
            return total;
        }
        return -1;
    } catch (e) {
        return -1;
    }
}

function solvePart2(machines, solver) {
    let total = 0;
    for (const machine of machines) {
        const presses = solveIntegerSystemHiGHS(machine.joltage, machine.buttons, solver);
        if (presses >= 0) {
            total += presses;
        }
    }
    return total;
}

async function main() {
    const solver = await highsPromise;
    const machines = parseInput('../resources/day10-input.txt');

    let start = performance.now();
    const p1 = solvePart1(machines);
    const t1 = performance.now() - start;

    start = performance.now();
    const p2 = solvePart2(machines, solver);
    const t2 = performance.now() - start;

    console.log(`Part 1: ${p1} (${t1.toFixed(2)}ms)`);
    console.log(`Part 2: ${p2} (${t2.toFixed(2)}ms)`);
}

if (require.main === module) {
    main();
}

module.exports = { parseInput, solvePart1, solvePart2, highsPromise };
