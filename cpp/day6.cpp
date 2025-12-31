#include <iostream>
#include <fstream>
#include <vector>
#include <string>
#include <chrono>
#include <algorithm>

using namespace std;

vector<string> parseInput(const string& filename) {
    ifstream file(filename);
    vector<string> lines;
    string line;
    while (getline(file, line)) {
        if (!line.empty()) lines.push_back(line);
    }
    return lines;
}

vector<vector<string>> parseProblems(const vector<string>& lines) {
    if (lines.empty()) return {};

    size_t width = 0;
    for (auto& l : lines) width = max(width, l.size());

    vector<string> padded;
    for (auto& l : lines) {
        string p = l;
        p.resize(width, ' ');
        padded.push_back(p);
    }

    vector<vector<string>> problems;
    size_t col = 0;
    while (col < width) {
        while (col < width) {
            bool allSpace = true;
            for (auto& l : padded) {
                if (l[col] != ' ') { allSpace = false; break; }
            }
            if (!allSpace) break;
            col++;
        }
        if (col >= width) break;

        size_t startCol = col;
        while (col < width) {
            bool allSpace = true;
            for (auto& l : padded) {
                if (l[col] != ' ') { allSpace = false; break; }
            }
            if (allSpace) break;
            col++;
        }

        vector<string> problemLines;
        for (auto& l : padded) {
            problemLines.push_back(l.substr(startCol, col - startCol));
        }
        if (!problemLines.empty()) problems.push_back(problemLines);
    }
    return problems;
}

uint64_t solveProblemPart1(const vector<string>& problemLines) {
    vector<uint64_t> numbers;
    char op = 0;

    for (auto& line : problemLines) {
        string stripped;
        size_t start = line.find_first_not_of(" ");
        size_t end = line.find_last_not_of(" ");
        if (start != string::npos) stripped = line.substr(start, end - start + 1);

        if (stripped == "+" || stripped == "*") {
            op = stripped[0];
        } else if (!stripped.empty()) {
            string numStr;
            for (char c : stripped) {
                if (isdigit(c)) numStr += c;
            }
            if (!numStr.empty()) numbers.push_back(stoull(numStr));
        }
    }

    if (numbers.empty() || op == 0) return 0;

    if (op == '+') {
        uint64_t sum = 0;
        for (auto n : numbers) sum += n;
        return sum;
    } else {
        uint64_t prod = 1;
        for (auto n : numbers) prod *= n;
        return prod;
    }
}

uint64_t solveProblemPart2(const vector<string>& problemLines) {
    if (problemLines.empty()) return 0;

    size_t width = problemLines[0].size();
    size_t numRows = problemLines.size() - 1;

    string lastLine = problemLines.back();
    size_t start = lastLine.find_first_not_of(" ");
    size_t end = lastLine.find_last_not_of(" ");
    string stripped = (start != string::npos) ? lastLine.substr(start, end - start + 1) : "";

    char op = 0;
    if (stripped == "+" || stripped == "*") {
        op = stripped[0];
    } else {
        for (auto& line : problemLines) {
            for (char c : line) {
                if (c == '+' || c == '*') {
                    op = c;
                    break;
                }
            }
            if (op) break;
        }
    }

    vector<uint64_t> numbers;
    for (int col = width - 1; col >= 0; col--) {
        string numStr;
        for (size_t row = 0; row < numRows; row++) {
            char ch = problemLines[row][col];
            if (isdigit(ch)) numStr += ch;
        }
        if (!numStr.empty()) numbers.push_back(stoull(numStr));
    }

    if (numbers.empty() || (op != '+' && op != '*')) return 0;

    if (op == '+') {
        uint64_t sum = 0;
        for (auto n : numbers) sum += n;
        return sum;
    } else {
        uint64_t prod = 1;
        for (auto n : numbers) prod *= n;
        return prod;
    }
}

uint64_t solvePart1(const vector<string>& lines) {
    auto problems = parseProblems(lines);
    uint64_t sum = 0;
    for (auto& p : problems) sum += solveProblemPart1(p);
    return sum;
}

uint64_t solvePart2(const vector<string>& lines) {
    auto problems = parseProblems(lines);
    uint64_t sum = 0;
    for (auto& p : problems) sum += solveProblemPart2(p);
    return sum;
}

int main() {
    auto lines = parseInput("../resources/day6-input.txt");

    auto start = chrono::high_resolution_clock::now();
    auto p1 = solvePart1(lines);
    auto t1 = chrono::duration<double, milli>(chrono::high_resolution_clock::now() - start).count();

    start = chrono::high_resolution_clock::now();
    auto p2 = solvePart2(lines);
    auto t2 = chrono::duration<double, milli>(chrono::high_resolution_clock::now() - start).count();

    cout << "Part 1: " << p1 << " (" << t1 << "ms)" << endl;
    cout << "Part 2: " << p2 << " (" << t2 << "ms)" << endl;
    return 0;
}
