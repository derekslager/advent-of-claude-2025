const fs = require('fs');

function parseInput(filename) {
    const lines = fs.readFileSync(filename, 'utf8').trim().split('\n');
    const graph = {};

    for (const line of lines) {
        if (!line.trim()) continue;
        const [source, targets] = line.split(':');
        graph[source.trim()] = targets.trim().split(/\s+/);
    }

    return graph;
}

function countPaths(graph, start, end) {
    const memo = new Map();

    function dfs(node) {
        if (node === end) return 1n;
        if (!graph[node]) return 0n;
        if (memo.has(node)) return memo.get(node);

        let count = 0n;
        for (const neighbor of graph[node]) {
            count += dfs(neighbor);
        }
        memo.set(node, count);
        return count;
    }

    return dfs(start);
}

function solvePart1(graph) {
    return Number(countPaths(graph, 'you', 'out'));
}

function solvePart2(graph) {
    // Count paths from svr to out that visit both dac and fft
    // Two possible orderings: svr->dac->fft->out or svr->fft->dac->out

    // Path 1: svr -> ... -> dac -> ... -> fft -> ... -> out
    const svrToDac = countPaths(graph, 'svr', 'dac');
    const dacToFft = countPaths(graph, 'dac', 'fft');
    const fftToOut = countPaths(graph, 'fft', 'out');
    const path1 = svrToDac * dacToFft * fftToOut;

    // Path 2: svr -> ... -> fft -> ... -> dac -> ... -> out
    const svrToFft = countPaths(graph, 'svr', 'fft');
    const fftToDac = countPaths(graph, 'fft', 'dac');
    const dacToOut = countPaths(graph, 'dac', 'out');
    const path2 = svrToFft * fftToDac * dacToOut;

    return Number(path1 + path2);
}

if (require.main === module) {
    const graph = parseInput('../resources/day11-input.txt');

    let start = performance.now();
    const p1 = solvePart1(graph);
    const t1 = performance.now() - start;

    start = performance.now();
    const p2 = solvePart2(graph);
    const t2 = performance.now() - start;

    console.log(`Part 1: ${p1} (${t1.toFixed(2)}ms)`);
    console.log(`Part 2: ${p2} (${t2.toFixed(2)}ms)`);
}

module.exports = { parseInput, solvePart1, solvePart2 };
