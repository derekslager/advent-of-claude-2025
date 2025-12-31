const fs = require('fs');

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

function solveIntegerSystem(target, buttons) {
    const nCounters = target.length;
    const nButtons = buttons.length;

    if (nButtons === 0) {
        return target.every(t => t === 0) ? 0 : -1;
    }

    if (target.every(t => t === 0)) {
        return 0;
    }

    // GCD helper for exact rational arithmetic
    const gcd = (a, b) => {
        a = Math.abs(a);
        b = Math.abs(b);
        while (b) { [a, b] = [b, a % b]; }
        return a;
    };

    // Build augmented matrix [A | b]
    const augmented = [];
    for (let i = 0; i < nCounters; i++) {
        const row = buttons.map(btn => btn.includes(i) ? 1 : 0);
        row.push(target[i]);
        augmented.push(row);
    }

    // Gaussian elimination over rationals (keep as integers with scaling)
    const pivotCols = [];
    let pivotRow = 0;

    for (let col = 0; col < nButtons && pivotRow < nCounters; col++) {
        let found = -1;
        for (let row = pivotRow; row < nCounters; row++) {
            if (augmented[row][col] !== 0) {
                found = row;
                break;
            }
        }
        if (found === -1) continue;

        [augmented[pivotRow], augmented[found]] = [augmented[found], augmented[pivotRow]];
        pivotCols.push(col);

        // Eliminate using integer arithmetic
        for (let row = 0; row < nCounters; row++) {
            if (row !== pivotRow && augmented[row][col] !== 0) {
                const a = augmented[pivotRow][col];
                const b = augmented[row][col];
                for (let c = 0; c <= nButtons; c++) {
                    augmented[row][c] = augmented[row][c] * a - augmented[pivotRow][c] * b;
                }
                // Reduce by GCD to prevent overflow
                let g = 0;
                for (let c = 0; c <= nButtons; c++) {
                    g = gcd(g, augmented[row][c]);
                }
                if (g > 1) {
                    for (let c = 0; c <= nButtons; c++) {
                        augmented[row][c] /= g;
                    }
                }
            }
        }
        pivotRow++;
    }

    // Check for inconsistency
    for (let row = 0; row < nCounters; row++) {
        let allZero = true;
        for (let c = 0; c < nButtons; c++) {
            if (augmented[row][c] !== 0) {
                allZero = false;
                break;
            }
        }
        if (allZero && augmented[row][nButtons] !== 0) {
            return -1;
        }
    }

    // Identify free variables
    const freeCols = [];
    for (let c = 0; c < nButtons; c++) {
        if (!pivotCols.includes(c)) freeCols.push(c);
    }

    // For each assignment of free variables, compute the unique solution
    // and check if it's valid (non-negative integers)
    let bestResult = Infinity;
    const maxFree = Math.max(...target) + 10;

    const tryFreeVars = (idx, freeVals, currentSum) => {
        if (currentSum >= bestResult) return;

        if (idx === freeCols.length) {
            const solution = new Array(nButtons).fill(0);

            // Set free variables
            for (let i = 0; i < freeCols.length; i++) {
                solution[freeCols[i]] = freeVals[i];
            }

            // Back-substitute for pivot variables
            for (let i = pivotCols.length - 1; i >= 0; i--) {
                const col = pivotCols[i];
                let rhs = augmented[i][nButtons];
                for (let c = col + 1; c < nButtons; c++) {
                    rhs -= augmented[i][c] * solution[c];
                }
                const pivot = augmented[i][col];
                if (rhs % pivot !== 0) return;
                solution[col] = rhs / pivot;
                if (solution[col] < 0) return;
            }

            const total = solution.reduce((a, b) => a + b, 0);
            if (total < bestResult) {
                bestResult = total;
            }
            return;
        }

        // Try values for this free variable
        for (let v = 0; v <= maxFree && v + currentSum < bestResult; v++) {
            freeVals[idx] = v;
            tryFreeVars(idx + 1, freeVals, currentSum + v);
        }
    };

    // If few free variables, enumerate; otherwise use heuristics
    if (freeCols.length <= 4) {
        tryFreeVars(0, new Array(freeCols.length).fill(0), 0);
    } else if (freeCols.length === 0) {
        // No free variables - unique solution
        const solution = new Array(nButtons).fill(0);
        for (let i = pivotCols.length - 1; i >= 0; i--) {
            const col = pivotCols[i];
            let rhs = augmented[i][nButtons];
            for (let c = col + 1; c < nButtons; c++) {
                rhs -= augmented[i][c] * solution[c];
            }
            const pivot = augmented[i][col];
            if (rhs % pivot !== 0) return -1;
            solution[col] = rhs / pivot;
            if (solution[col] < 0) return -1;
        }
        bestResult = solution.reduce((a, b) => a + b, 0);
    } else {
        // Many free variables - use greedy + local search
        // Start with all free vars = 0 and increase if needed
        for (let attempts = 0; attempts < 10000 && bestResult === Infinity; attempts++) {
            const freeVals = freeCols.map(() => Math.floor(Math.random() * 50));
            const solution = new Array(nButtons).fill(0);

            for (let i = 0; i < freeCols.length; i++) {
                solution[freeCols[i]] = freeVals[i];
            }

            let valid = true;
            for (let i = pivotCols.length - 1; i >= 0; i--) {
                const col = pivotCols[i];
                let rhs = augmented[i][nButtons];
                for (let c = col + 1; c < nButtons; c++) {
                    rhs -= augmented[i][c] * solution[c];
                }
                const pivot = augmented[i][col];
                if (rhs % pivot !== 0 || rhs / pivot < 0) {
                    valid = false;
                    break;
                }
                solution[col] = rhs / pivot;
            }

            if (valid) {
                const total = solution.reduce((a, b) => a + b, 0);
                if (total < bestResult) bestResult = total;
            }
        }
    }

    return bestResult === Infinity ? -1 : bestResult;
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

function solvePart2(machines) {
    let total = 0;
    for (const machine of machines) {
        const presses = solveIntegerSystem(machine.joltage, machine.buttons);
        if (presses >= 0) {
            total += presses;
        }
    }
    return total;
}

if (require.main === module) {
    const machines = parseInput('../resources/day10-input.txt');

    let start = performance.now();
    const p1 = solvePart1(machines);
    const t1 = performance.now() - start;

    start = performance.now();
    const p2 = solvePart2(machines);
    const t2 = performance.now() - start;

    console.log(`Part 1: ${p1} (${t1.toFixed(2)}ms)`);
    console.log(`Part 2: ${p2} (${t2.toFixed(2)}ms)`);
}

module.exports = { parseInput, solvePart1, solvePart2 };
