#include <iostream>
#include <fstream>
#include <sstream>
#include <vector>
#include <string>
#include <regex>
#include <algorithm>
#include <chrono>
#include <cmath>
#include <limits>
#include <set>

using namespace std;

struct Machine {
    vector<int> lights;
    vector<vector<size_t>> buttons;
    vector<int64_t> joltage;
};

vector<Machine> parseInput(const string& filename) {
    ifstream file(filename);
    vector<Machine> machines;
    string line;

    regex lightsRe(R"(\[([.#]+)\])");
    regex btnRe(R"(\(([0-9,]+)\))");
    regex joltRe(R"(\{([0-9,]+)\})");

    while (getline(file, line)) {
        if (line.empty()) continue;

        Machine m;

        smatch match;
        if (regex_search(line, match, lightsRe)) {
            string lights = match[1].str();
            for (char c : lights) {
                m.lights.push_back(c == '#' ? 1 : 0);
            }
        }

        sregex_iterator btnIt(line.begin(), line.end(), btnRe);
        sregex_iterator btnEnd;
        for (; btnIt != btnEnd; ++btnIt) {
            vector<size_t> indices;
            string btnStr = (*btnIt)[1].str();
            stringstream ss(btnStr);
            string num;
            while (getline(ss, num, ',')) {
                indices.push_back(stoul(num));
            }
            m.buttons.push_back(indices);
        }

        if (regex_search(line, match, joltRe)) {
            string joltStr = match[1].str();
            stringstream ss(joltStr);
            string num;
            while (getline(ss, num, ',')) {
                m.joltage.push_back(stoll(num));
            }
        }

        machines.push_back(m);
    }

    return machines;
}

int64_t gcd(int64_t a, int64_t b) {
    a = abs(a);
    b = abs(b);
    while (b) {
        int64_t t = b;
        b = a % b;
        a = t;
    }
    return a;
}

int solveGF2(const vector<int>& target, const vector<vector<size_t>>& buttons) {
    int nLights = target.size();
    int nButtons = buttons.size();

    if (nButtons == 0) {
        for (int t : target) {
            if (t != 0) return -1;
        }
        return 0;
    }

    // Build augmented matrix [A | target]
    vector<vector<int>> matrix(nLights, vector<int>(nButtons + 1));
    for (int light = 0; light < nLights; light++) {
        for (int btn = 0; btn < nButtons; btn++) {
            auto& b = buttons[btn];
            matrix[light][btn] = find(b.begin(), b.end(), (size_t)light) != b.end() ? 1 : 0;
        }
        matrix[light][nButtons] = target[light];
    }

    // Gaussian elimination over GF(2)
    vector<int> pivotCols;
    int pivotRow = 0;

    for (int col = 0; col < nButtons; col++) {
        int found = -1;
        for (int row = pivotRow; row < nLights; row++) {
            if (matrix[row][col] == 1) {
                found = row;
                break;
            }
        }

        if (found == -1) continue;

        swap(matrix[pivotRow], matrix[found]);
        pivotCols.push_back(col);

        for (int row = 0; row < nLights; row++) {
            if (row != pivotRow && matrix[row][col] == 1) {
                for (int c = 0; c <= nButtons; c++) {
                    matrix[row][c] ^= matrix[pivotRow][c];
                }
            }
        }
        pivotRow++;
    }

    // Check for inconsistency
    for (int row = 0; row < nLights; row++) {
        bool allZero = true;
        for (int c = 0; c < nButtons; c++) {
            if (matrix[row][c] != 0) {
                allZero = false;
                break;
            }
        }
        if (allZero && matrix[row][nButtons] == 1) {
            return -1;
        }
    }

    // Find free variables
    set<int> pivotSet(pivotCols.begin(), pivotCols.end());
    vector<int> freeCols;
    for (int c = 0; c < nButtons; c++) {
        if (pivotSet.find(c) == pivotSet.end()) {
            freeCols.push_back(c);
        }
    }

    // Try all combinations of free variables
    int minPresses = numeric_limits<int>::max();

    for (int mask = 0; mask < (1 << freeCols.size()); mask++) {
        vector<int> solution(nButtons, 0);

        // Set free variables
        for (size_t i = 0; i < freeCols.size(); i++) {
            solution[freeCols[i]] = (mask >> i) & 1;
        }

        // Back substitute
        for (int i = (int)pivotCols.size() - 1; i >= 0; i--) {
            int col = pivotCols[i];
            int val = matrix[i][nButtons];
            for (int c = col + 1; c < nButtons; c++) {
                val ^= matrix[i][c] * solution[c];
            }
            solution[col] = val;
        }

        int presses = 0;
        for (int s : solution) presses += s;
        minPresses = min(minPresses, presses);
    }

    return minPresses == numeric_limits<int>::max() ? -1 : minPresses;
}

int64_t solveIntegerSystem(const vector<int64_t>& target, const vector<vector<size_t>>& buttons) {
    int nCounters = target.size();
    int nButtons = buttons.size();

    if (nButtons == 0) {
        for (int64_t t : target) {
            if (t != 0) return -1;
        }
        return 0;
    }

    bool allZero = true;
    for (int64_t t : target) {
        if (t != 0) {
            allZero = false;
            break;
        }
    }
    if (allZero) return 0;

    // Build augmented matrix [A | target]
    vector<vector<int64_t>> augmented(nCounters, vector<int64_t>(nButtons + 1));
    for (int counter = 0; counter < nCounters; counter++) {
        for (int btn = 0; btn < nButtons; btn++) {
            auto& b = buttons[btn];
            augmented[counter][btn] = find(b.begin(), b.end(), (size_t)counter) != b.end() ? 1 : 0;
        }
        augmented[counter][nButtons] = target[counter];
    }

    // Gaussian elimination with integer arithmetic
    vector<int> pivotCols;
    int pivotRow = 0;

    for (int col = 0; col < nButtons && pivotRow < nCounters; col++) {
        int found = -1;
        for (int row = pivotRow; row < nCounters; row++) {
            if (augmented[row][col] != 0) {
                found = row;
                break;
            }
        }

        if (found == -1) continue;

        swap(augmented[pivotRow], augmented[found]);
        pivotCols.push_back(col);

        for (int row = 0; row < nCounters; row++) {
            if (row != pivotRow && augmented[row][col] != 0) {
                int64_t a = augmented[pivotRow][col];
                int64_t b = augmented[row][col];
                for (int c = 0; c <= nButtons; c++) {
                    augmented[row][c] = augmented[row][c] * a - augmented[pivotRow][c] * b;
                }
                // Reduce by GCD
                int64_t g = 0;
                for (int c = 0; c <= nButtons; c++) {
                    g = gcd(g, augmented[row][c]);
                }
                if (g > 1) {
                    for (int c = 0; c <= nButtons; c++) {
                        augmented[row][c] /= g;
                    }
                }
            }
        }
        pivotRow++;
    }

    // Check for inconsistency
    for (int row = 0; row < nCounters; row++) {
        bool rowAllZero = true;
        for (int c = 0; c < nButtons; c++) {
            if (augmented[row][c] != 0) {
                rowAllZero = false;
                break;
            }
        }
        if (rowAllZero && augmented[row][nButtons] != 0) {
            return -1;
        }
    }

    // Find free variables
    set<int> pivotSet(pivotCols.begin(), pivotCols.end());
    vector<int> freeCols;
    for (int c = 0; c < nButtons; c++) {
        if (pivotSet.find(c) == pivotSet.end()) {
            freeCols.push_back(c);
        }
    }

    int64_t maxFree = *max_element(target.begin(), target.end()) + 10;
    int64_t bestResult = numeric_limits<int64_t>::max();

    function<void(int, vector<int64_t>&, int64_t)> tryFreeVars = [&](int idx, vector<int64_t>& freeVals, int64_t currentSum) {
        if (currentSum >= bestResult) return;

        if (idx == (int)freeCols.size()) {
            vector<int64_t> solution(nButtons, 0);

            for (size_t i = 0; i < freeCols.size(); i++) {
                solution[freeCols[i]] = freeVals[i];
            }

            for (int i = (int)pivotCols.size() - 1; i >= 0; i--) {
                int col = pivotCols[i];
                int64_t rhs = augmented[i][nButtons];
                for (int c = col + 1; c < nButtons; c++) {
                    rhs -= augmented[i][c] * solution[c];
                }
                int64_t pivot = augmented[i][col];
                if (rhs % pivot != 0) return;
                solution[col] = rhs / pivot;
                if (solution[col] < 0) return;
            }

            int64_t total = 0;
            for (int64_t s : solution) total += s;
            if (total < bestResult) bestResult = total;
            return;
        }

        for (int64_t v = 0; v <= maxFree && v + currentSum < bestResult; v++) {
            freeVals[idx] = v;
            tryFreeVars(idx + 1, freeVals, currentSum + v);
        }
    };

    if (freeCols.size() <= 4) {
        vector<int64_t> freeVals(freeCols.size(), 0);
        tryFreeVars(0, freeVals, 0);
    } else if (freeCols.empty()) {
        vector<int64_t> solution(nButtons, 0);
        for (int i = (int)pivotCols.size() - 1; i >= 0; i--) {
            int col = pivotCols[i];
            int64_t rhs = augmented[i][nButtons];
            for (int c = col + 1; c < nButtons; c++) {
                rhs -= augmented[i][c] * solution[c];
            }
            int64_t pivot = augmented[i][col];
            if (rhs % pivot != 0) return -1;
            solution[col] = rhs / pivot;
            if (solution[col] < 0) return -1;
        }
        bestResult = 0;
        for (int64_t s : solution) bestResult += s;
    } else {
        // Random search for many free variables
        for (int attempt = 0; attempt < 10000 && bestResult == numeric_limits<int64_t>::max(); attempt++) {
            vector<int64_t> freeVals(freeCols.size());
            for (size_t i = 0; i < freeCols.size(); i++) {
                freeVals[i] = (attempt * (i + 1) * 17) % 50;
            }

            vector<int64_t> solution(nButtons, 0);
            for (size_t i = 0; i < freeCols.size(); i++) {
                solution[freeCols[i]] = freeVals[i];
            }

            bool valid = true;
            for (int i = (int)pivotCols.size() - 1; i >= 0; i--) {
                int col = pivotCols[i];
                int64_t rhs = augmented[i][nButtons];
                for (int c = col + 1; c < nButtons; c++) {
                    rhs -= augmented[i][c] * solution[c];
                }
                int64_t pivot = augmented[i][col];
                if (rhs % pivot != 0 || rhs / pivot < 0) {
                    valid = false;
                    break;
                }
                solution[col] = rhs / pivot;
            }

            if (valid) {
                int64_t total = 0;
                for (int64_t s : solution) total += s;
                if (total < bestResult) bestResult = total;
            }
        }
    }

    return bestResult == numeric_limits<int64_t>::max() ? -1 : bestResult;
}

int solvePart1(const vector<Machine>& machines) {
    int total = 0;
    for (const auto& m : machines) {
        int presses = solveGF2(m.lights, m.buttons);
        if (presses >= 0) total += presses;
    }
    return total;
}

int64_t solvePart2(const vector<Machine>& machines) {
    int64_t total = 0;
    for (const auto& m : machines) {
        int64_t presses = solveIntegerSystem(m.joltage, m.buttons);
        if (presses >= 0) total += presses;
    }
    return total;
}

int main() {
    auto machines = parseInput("../resources/day10-input.txt");

    auto start = chrono::high_resolution_clock::now();
    auto p1 = solvePart1(machines);
    auto t1 = chrono::duration<double, milli>(chrono::high_resolution_clock::now() - start).count();

    start = chrono::high_resolution_clock::now();
    auto p2 = solvePart2(machines);
    auto t2 = chrono::duration<double, milli>(chrono::high_resolution_clock::now() - start).count();

    cout << "Part 1: " << p1 << " (" << t1 << "ms)" << endl;
    cout << "Part 2: " << p2 << " (" << t2 << "ms)" << endl;
    return 0;
}
