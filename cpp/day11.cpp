#include <iostream>
#include <fstream>
#include <sstream>
#include <string>
#include <vector>
#include <unordered_map>
#include <chrono>

using namespace std;

unordered_map<string, vector<string>> parseInput(const string& filename) {
    ifstream file(filename);
    unordered_map<string, vector<string>> graph;
    string line;

    while (getline(file, line)) {
        if (line.empty()) continue;

        size_t colonPos = line.find(':');
        string source = line.substr(0, colonPos);
        string targetsStr = line.substr(colonPos + 1);

        vector<string> targets;
        istringstream iss(targetsStr);
        string target;
        while (iss >> target) {
            targets.push_back(target);
        }
        graph[source] = targets;
    }

    return graph;
}

int64_t countPaths(const unordered_map<string, vector<string>>& graph,
                   const string& start, const string& end,
                   unordered_map<string, int64_t>& memo) {
    if (start == end) return 1;

    auto it = memo.find(start);
    if (it != memo.end()) return it->second;

    auto graphIt = graph.find(start);
    if (graphIt == graph.end()) {
        memo[start] = 0;
        return 0;
    }

    int64_t count = 0;
    for (const auto& neighbor : graphIt->second) {
        count += countPaths(graph, neighbor, end, memo);
    }
    memo[start] = count;
    return count;
}

int64_t solvePart1(const unordered_map<string, vector<string>>& graph) {
    unordered_map<string, int64_t> memo;
    return countPaths(graph, "you", "out", memo);
}

int64_t solvePart2(const unordered_map<string, vector<string>>& graph) {
    // Count paths from svr to out that visit both dac and fft
    // Two possible orderings: svr->dac->fft->out or svr->fft->dac->out

    // Path 1: svr -> ... -> dac -> ... -> fft -> ... -> out
    unordered_map<string, int64_t> memo1, memo2, memo3;
    int64_t svrToDac = countPaths(graph, "svr", "dac", memo1);
    int64_t dacToFft = countPaths(graph, "dac", "fft", memo2);
    int64_t fftToOut = countPaths(graph, "fft", "out", memo3);
    int64_t path1 = svrToDac * dacToFft * fftToOut;

    // Path 2: svr -> ... -> fft -> ... -> dac -> ... -> out
    unordered_map<string, int64_t> memo4, memo5, memo6;
    int64_t svrToFft = countPaths(graph, "svr", "fft", memo4);
    int64_t fftToDac = countPaths(graph, "fft", "dac", memo5);
    int64_t dacToOut = countPaths(graph, "dac", "out", memo6);
    int64_t path2 = svrToFft * fftToDac * dacToOut;

    return path1 + path2;
}

int main() {
    auto graph = parseInput("../resources/day11-input.txt");

    auto start = chrono::high_resolution_clock::now();
    auto p1 = solvePart1(graph);
    auto t1 = chrono::duration<double, milli>(chrono::high_resolution_clock::now() - start).count();

    start = chrono::high_resolution_clock::now();
    auto p2 = solvePart2(graph);
    auto t2 = chrono::duration<double, milli>(chrono::high_resolution_clock::now() - start).count();

    cout << "Part 1: " << p1 << " (" << t1 << "ms)" << endl;
    cout << "Part 2: " << p2 << " (" << t2 << "ms)" << endl;
    return 0;
}
