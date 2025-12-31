#include <iostream>
#include <fstream>
#include <sstream>
#include <vector>
#include <string>
#include <set>
#include <chrono>

using namespace std;

struct Input {
    vector<int> shapeSizes;
    vector<tuple<int, int, vector<int>>> regions;
};

Input parseInput(const string& filename) {
    ifstream file(filename);
    Input input;

    string content((istreambuf_iterator<char>(file)), istreambuf_iterator<char>());

    // Split by double newlines
    vector<string> parts;
    size_t pos = 0;
    while (true) {
        size_t next = content.find("\n\n", pos);
        if (next == string::npos) {
            parts.push_back(content.substr(pos));
            break;
        }
        parts.push_back(content.substr(pos, next - pos));
        pos = next + 2;
    }

    for (const auto& part : parts) {
        istringstream iss(part);
        string line;
        getline(iss, line);

        // Check if shape definition (starts with digit, has :, no x)
        if (!line.empty() && isdigit(line[0]) && line.find(':') != string::npos && line.find('x') == string::npos) {
            set<pair<int, int>> cells;
            int row = 0;
            while (getline(iss, line)) {
                for (int col = 0; col < (int)line.size(); col++) {
                    if (line[col] == '#') {
                        cells.insert({row, col});
                    }
                }
                row++;
            }
            input.shapeSizes.push_back(cells.size());
        } else {
            // Region definitions - process all lines including first
            istringstream iss2(part);
            while (getline(iss2, line)) {
                if (line.find('x') != string::npos && line.find(':') != string::npos) {
                    size_t colonPos = line.find(':');
                    string dims = line.substr(0, colonPos);
                    string counts = line.substr(colonPos + 1);

                    size_t xPos = dims.find('x');
                    int w = stoi(dims.substr(0, xPos));
                    int h = stoi(dims.substr(xPos + 1));

                    vector<int> quantities;
                    istringstream qss(counts);
                    int q;
                    while (qss >> q) {
                        quantities.push_back(q);
                    }

                    input.regions.push_back({w, h, quantities});
                }
            }
        }
    }

    return input;
}

int solvePart1(const Input& input) {
    int count = 0;

    for (const auto& [w, h, quantities] : input.regions) {
        int totalCells = 0;
        for (int i = 0; i < (int)quantities.size(); i++) {
            totalCells += quantities[i] * input.shapeSizes[i];
        }
        if (totalCells <= w * h) {
            count++;
        }
    }

    return count;
}

int main() {
    auto input = parseInput("../resources/day12-input.txt");

    auto start = chrono::high_resolution_clock::now();
    auto p1 = solvePart1(input);
    auto t1 = chrono::duration<double, milli>(chrono::high_resolution_clock::now() - start).count();

    cout << "Part 1: " << p1 << " (" << t1 << "ms)" << endl;
    return 0;
}
