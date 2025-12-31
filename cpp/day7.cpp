#include <iostream>
#include <fstream>
#include <vector>
#include <string>
#include <set>
#include <map>
#include <chrono>

using namespace std;

vector<string> parseInput(const string& filename) {
    ifstream file(filename);
    vector<string> grid;
    string line;
    while (getline(file, line)) {
        if (!line.empty()) grid.push_back(line);
    }
    return grid;
}

pair<int, int> findStart(const vector<string>& grid) {
    for (int r = 0; r < (int)grid.size(); r++) {
        for (int c = 0; c < (int)grid[r].size(); c++) {
            if (grid[r][c] == 'S') {
                return {r, c};
            }
        }
    }
    return {-1, -1};
}

int solvePart1(const vector<string>& grid) {
    int rows = grid.size();
    int cols = rows > 0 ? grid[0].size() : 0;
    auto [startR, startC] = findStart(grid);
    if (startR < 0) return 0;

    set<int> beamPositions;
    beamPositions.insert(startC);
    int splits = 0;
    int r = startR;

    while (r < rows - 1 && !beamPositions.empty()) {
        r++;
        set<int> newPositions;

        for (int c : beamPositions) {
            if (c < 0 || c >= cols) continue;
            char ch = grid[r][c];
            if (ch == '^') {
                splits++;
                if (c > 0) newPositions.insert(c - 1);
                if (c + 1 < cols) newPositions.insert(c + 1);
            } else {
                newPositions.insert(c);
            }
        }

        beamPositions = newPositions;
    }

    return splits;
}

uint64_t solvePart2(const vector<string>& grid) {
    int rows = grid.size();
    int cols = rows > 0 ? grid[0].size() : 0;
    auto [startR, startC] = findStart(grid);
    if (startR < 0) return 0;

    map<int, uint64_t> timelineCounts;
    timelineCounts[startC] = 1;

    int r = startR;

    while (r < rows - 1 && !timelineCounts.empty()) {
        r++;
        map<int, uint64_t> newCounts;

        for (auto& [c, count] : timelineCounts) {
            if (c < 0 || c >= cols) continue;
            char ch = grid[r][c];
            if (ch == '^') {
                if (c > 0) newCounts[c - 1] += count;
                if (c + 1 < cols) newCounts[c + 1] += count;
            } else {
                newCounts[c] += count;
            }
        }

        timelineCounts = newCounts;
    }

    uint64_t total = 0;
    for (auto& [c, count] : timelineCounts) {
        total += count;
    }
    return total;
}

int main() {
    auto grid = parseInput("../resources/day7-input.txt");

    auto start = chrono::high_resolution_clock::now();
    auto p1 = solvePart1(grid);
    auto t1 = chrono::duration<double, milli>(chrono::high_resolution_clock::now() - start).count();

    start = chrono::high_resolution_clock::now();
    auto p2 = solvePart2(grid);
    auto t2 = chrono::duration<double, milli>(chrono::high_resolution_clock::now() - start).count();

    cout << "Part 1: " << p1 << " (" << t1 << "ms)" << endl;
    cout << "Part 2: " << p2 << " (" << t2 << "ms)" << endl;
    return 0;
}
