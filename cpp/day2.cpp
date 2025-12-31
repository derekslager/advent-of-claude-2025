#include <iostream>
#include <fstream>
#include <vector>
#include <string>
#include <sstream>
#include <chrono>
#include <cstdint>

std::vector<std::pair<uint64_t, uint64_t>> parse_input(const std::string& filename) {
    std::vector<std::pair<uint64_t, uint64_t>> ranges;
    std::ifstream file(filename);
    std::string content((std::istreambuf_iterator<char>(file)),
                         std::istreambuf_iterator<char>());

    std::stringstream ss(content);
    std::string part;
    while (std::getline(ss, part, ',')) {
        size_t dash = part.find('-');
        if (dash != std::string::npos) {
            uint64_t start = std::stoull(part.substr(0, dash));
            uint64_t end = std::stoull(part.substr(dash + 1));
            ranges.push_back({start, end});
        }
    }
    return ranges;
}

bool is_repeated_twice(uint64_t n) {
    std::string s = std::to_string(n);
    size_t len = s.length();
    if (len % 2 != 0) return false;
    size_t half = len / 2;
    return s.substr(0, half) == s.substr(half);
}

bool is_repeated_pattern(uint64_t n) {
    std::string s = std::to_string(n);
    size_t len = s.length();
    for (size_t pattern_len = 1; pattern_len <= len / 2; pattern_len++) {
        if (len % pattern_len == 0) {
            std::string pattern = s.substr(0, pattern_len);
            std::string repeated;
            for (size_t i = 0; i < len / pattern_len; i++) {
                repeated += pattern;
            }
            if (repeated == s) return true;
        }
    }
    return false;
}

uint64_t solve_part1(const std::vector<std::pair<uint64_t, uint64_t>>& ranges) {
    uint64_t total = 0;
    for (const auto& [start, end] : ranges) {
        for (uint64_t n = start; n <= end; n++) {
            if (is_repeated_twice(n)) total += n;
        }
    }
    return total;
}

uint64_t solve_part2(const std::vector<std::pair<uint64_t, uint64_t>>& ranges) {
    uint64_t total = 0;
    for (const auto& [start, end] : ranges) {
        for (uint64_t n = start; n <= end; n++) {
            if (is_repeated_pattern(n)) total += n;
        }
    }
    return total;
}

int main() {
    auto ranges = parse_input("../resources/day2-input.txt");

    auto start = std::chrono::high_resolution_clock::now();
    uint64_t p1 = solve_part1(ranges);
    auto t1 = std::chrono::duration<double, std::milli>(std::chrono::high_resolution_clock::now() - start).count();

    start = std::chrono::high_resolution_clock::now();
    uint64_t p2 = solve_part2(ranges);
    auto t2 = std::chrono::duration<double, std::milli>(std::chrono::high_resolution_clock::now() - start).count();

    std::cout << "Part 1: " << p1 << " (" << t1 << "ms)" << std::endl;
    std::cout << "Part 2: " << p2 << " (" << t2 << "ms)" << std::endl;
    return 0;
}
