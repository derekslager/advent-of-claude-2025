#include <iostream>
#include <fstream>
#include <vector>
#include <string>
#include <set>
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

int countNeighbors(const vector<string>& grid, int row, int col) {
    int count = 0;
    int rows = grid.size();
    int cols = grid[0].size();
    for (int dr = -1; dr <= 1; dr++) {
        for (int dc = -1; dc <= 1; dc++) {
            if (dr == 0 && dc == 0) continue;
            int nr = row + dr, nc = col + dc;
            if (nr >= 0 && nr < rows && nc >= 0 && nc < cols && grid[nr][nc] == '@') {
                count++;
            }
        }
    }
    return count;
}

set<pair<int,int>> findAccessible(const vector<string>& grid) {
    set<pair<int,int>> accessible;
    for (int r = 0; r < (int)grid.size(); r++) {
        for (int c = 0; c < (int)grid[0].size(); c++) {
            if (grid[r][c] == '@' && countNeighbors(grid, r, c) < 4) {
                accessible.insert({r, c});
            }
        }
    }
    return accessible;
}

int solvePart1(const vector<string>& grid) {
    return findAccessible(grid).size();
}

int solvePart2(vector<string> grid) {
    int total = 0;
    while (true) {
        auto accessible = findAccessible(grid);
        if (accessible.empty()) break;
        total += accessible.size();
        for (auto& [r, c] : accessible) {
            grid[r][c] = '.';
        }
    }
    return total;
}

int main() {
    auto grid = parseInput("../resources/day4-input.txt");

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
