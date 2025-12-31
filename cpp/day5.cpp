#include <iostream>
#include <fstream>
#include <sstream>
#include <vector>
#include <string>
#include <algorithm>
#include <chrono>

using namespace std;

pair<vector<pair<uint64_t, uint64_t>>, vector<uint64_t>> parseInput(const string& filename) {
    ifstream file(filename);
    string content((istreambuf_iterator<char>(file)), istreambuf_iterator<char>());

    vector<pair<uint64_t, uint64_t>> ranges;
    vector<uint64_t> ids;

    size_t sep = content.find("\n\n");
    string rangesPart = content.substr(0, sep);
    string idsPart = sep != string::npos ? content.substr(sep + 2) : "";

    istringstream rs(rangesPart);
    string line;
    while (getline(rs, line)) {
        size_t dash = line.find('-');
        if (dash != string::npos) {
            uint64_t a = stoull(line.substr(0, dash));
            uint64_t b = stoull(line.substr(dash + 1));
            ranges.push_back({a, b});
        }
    }

    istringstream is(idsPart);
    while (getline(is, line)) {
        if (!line.empty()) {
            ids.push_back(stoull(line));
        }
    }

    return {ranges, ids};
}

int solvePart1(const vector<pair<uint64_t, uint64_t>>& ranges, const vector<uint64_t>& ids) {
    int count = 0;
    for (auto id : ids) {
        for (auto& [start, end] : ranges) {
            if (id >= start && id <= end) {
                count++;
                break;
            }
        }
    }
    return count;
}

uint64_t solvePart2(vector<pair<uint64_t, uint64_t>> ranges) {
    sort(ranges.begin(), ranges.end());

    vector<pair<uint64_t, uint64_t>> merged;
    for (auto& [start, end] : ranges) {
        if (!merged.empty() && start <= merged.back().second + 1) {
            merged.back().second = max(merged.back().second, end);
        } else {
            merged.push_back({start, end});
        }
    }

    uint64_t total = 0;
    for (auto& [start, end] : merged) {
        total += end - start + 1;
    }
    return total;
}

int main() {
    auto [ranges, ids] = parseInput("../resources/day5-input.txt");

    auto start = chrono::high_resolution_clock::now();
    auto p1 = solvePart1(ranges, ids);
    auto t1 = chrono::duration<double, milli>(chrono::high_resolution_clock::now() - start).count();

    start = chrono::high_resolution_clock::now();
    auto p2 = solvePart2(ranges);
    auto t2 = chrono::duration<double, milli>(chrono::high_resolution_clock::now() - start).count();

    cout << "Part 1: " << p1 << " (" << t1 << "ms)" << endl;
    cout << "Part 2: " << p2 << " (" << t2 << "ms)" << endl;
    return 0;
}
