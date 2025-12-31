const fs = require('fs');
const path = require('path');

function parseInput(filename) {
    const points = [];
    const content = fs.readFileSync(filename, 'utf8');
    for (const line of content.split('\n')) {
        const trimmed = line.trim();
        if (trimmed) {
            const [x, y] = trimmed.split(',').map(Number);
            points.push([x, y]);
        }
    }
    return points;
}

function solvePart1(points) {
    let maxArea = 0n;
    const n = points.length;

    for (let i = 0; i < n; i++) {
        for (let j = i + 1; j < n; j++) {
            const [x1, y1] = points[i];
            const [x2, y2] = points[j];
            const area = BigInt(Math.abs(x2 - x1) + 1) * BigInt(Math.abs(y2 - y1) + 1);
            if (area > maxArea) maxArea = area;
        }
    }

    return maxArea;
}

function solvePart2(points) {
    const n = points.length;

    // Build vertical segments for the boundary
    const verticalSegments = [];
    for (let i = 0; i < n; i++) {
        const [x1, y1] = points[i];
        const [x2, y2] = points[(i + 1) % n];
        if (x1 === x2) {
            verticalSegments.push([x1, Math.min(y1, y2), Math.max(y1, y2)]);
        }
    }

    verticalSegments.sort((a, b) => a[0] - b[0]);

    function pointInside(px, py) {
        let crossings = 0;
        for (const [x, yMin, yMax] of verticalSegments) {
            if (x > px && yMin < py && py < yMax) {
                crossings++;
            }
        }
        return crossings % 2 === 1;
    }

    function pointOnBoundary(px, py) {
        for (let i = 0; i < n; i++) {
            const [x1, y1] = points[i];
            const [x2, y2] = points[(i + 1) % n];
            if (x1 === x2) {
                if (px === x1 && py >= Math.min(y1, y2) && py <= Math.max(y1, y2)) {
                    return true;
                }
            } else {
                if (py === y1 && px >= Math.min(x1, x2) && px <= Math.max(x1, x2)) {
                    return true;
                }
            }
        }
        return false;
    }

    function pointInsideOrBoundary(px, py) {
        return pointOnBoundary(px, py) || pointInside(px, py);
    }

    function rectInside(xMin, yMin, xMax, yMax) {
        // Check corners
        if (!pointInsideOrBoundary(xMin, yMin)) return false;
        if (!pointInsideOrBoundary(xMax, yMin)) return false;
        if (!pointInsideOrBoundary(xMin, yMax)) return false;
        if (!pointInsideOrBoundary(xMax, yMax)) return false;

        // Check if any vertical segment crosses the rectangle interior
        for (const [x, segYMin, segYMax] of verticalSegments) {
            if (xMin < x && x < xMax) {
                if ((segYMin < yMin && yMin < segYMax) || (segYMin < yMax && yMax < segYMax)) {
                    return false;
                }
                if (yMin < segYMin && segYMax < yMax) {
                    return false;
                }
            }
        }

        // Check if any horizontal segment crosses the rectangle interior
        for (let i = 0; i < n; i++) {
            const [px1, py1] = points[i];
            const [px2, py2] = points[(i + 1) % n];
            if (py1 === py2) {
                const segXMin = Math.min(px1, px2);
                const segXMax = Math.max(px1, px2);
                const y = py1;
                if (yMin < y && y < yMax) {
                    if ((segXMin < xMin && xMin < segXMax) || (segXMin < xMax && xMax < segXMax)) {
                        return false;
                    }
                    if (xMin < segXMin && segXMax < xMax) {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    let maxArea = 0n;

    for (let i = 0; i < n; i++) {
        for (let j = i + 1; j < n; j++) {
            const [x1, y1] = points[i];
            const [x2, y2] = points[j];

            const xMin = Math.min(x1, x2);
            const xMax = Math.max(x1, x2);
            const yMin = Math.min(y1, y2);
            const yMax = Math.max(y1, y2);

            if (rectInside(xMin, yMin, xMax, yMax)) {
                const area = BigInt(xMax - xMin + 1) * BigInt(yMax - yMin + 1);
                if (area > maxArea) maxArea = area;
            }
        }
    }

    return maxArea;
}

function main() {
    const inputFile = path.join(__dirname, '..', 'resources', 'day9-input.txt');
    const points = parseInput(inputFile);

    let start = performance.now();
    const p1 = solvePart1(points);
    const t1 = performance.now() - start;

    start = performance.now();
    const p2 = solvePart2(points);
    const t2 = performance.now() - start;

    console.log(`Part 1: ${p1} (${t1.toFixed(2)}ms)`);
    console.log(`Part 2: ${p2} (${t2.toFixed(2)}ms)`);
}

module.exports = { parseInput, solvePart1, solvePart2 };

if (require.main === module) {
    main();
}
