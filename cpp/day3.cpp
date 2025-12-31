#include <iostream>
#include <fstream>
#include <vector>
#include <string>
#include <chrono>
#include <cstdint>

std::vector<std::string> parse_input(const std::string& filename) {
    std::vector<std::string> banks;
    std::ifstream file(filename);
    std::string line;
    while (std::getline(file, line)) {
        if (!line.empty()) banks.push_back(line);
    }
    return banks;
}

int max_joltage_2(const std::string& bank) {
    int max_val = 0;
    size_t n = bank.size();
    for (size_t i = 0; i < n; i++) {
        for (size_t j = i + 1; j < n; j++) {
            int val = (bank[i] - '0') * 10 + (bank[j] - '0');
            if (val > max_val) max_val = val;
        }
    }
    return max_val;
}

uint64_t max_joltage_12(const std::string& bank) {
    size_t n = bank.size();
    std::string result;
    result.reserve(12);
    size_t start = 0;

    for (int i = 0; i < 12; i++) {
        int remaining_picks = 12 - i - 1;
        char best_digit = '0';
        size_t best_idx = 0;
        size_t end = n - remaining_picks;

        for (size_t j = start; j < end; j++) {
            if (bank[j] > best_digit) {
                best_digit = bank[j];
                best_idx = j;
            }
        }
        result += best_digit;
        start = best_idx + 1;
    }

    return std::stoull(result);
}

int solve_part1(const std::vector<std::string>& banks) {
    int total = 0;
    for (const auto& bank : banks) {
        total += max_joltage_2(bank);
    }
    return total;
}

uint64_t solve_part2(const std::vector<std::string>& banks) {
    uint64_t total = 0;
    for (const auto& bank : banks) {
        total += max_joltage_12(bank);
    }
    return total;
}

int main() {
    auto banks = parse_input("../resources/day3-input.txt");

    auto start = std::chrono::high_resolution_clock::now();
    int p1 = solve_part1(banks);
    auto t1 = std::chrono::duration<double, std::milli>(std::chrono::high_resolution_clock::now() - start).count();

    start = std::chrono::high_resolution_clock::now();
    uint64_t p2 = solve_part2(banks);
    auto t2 = std::chrono::duration<double, std::milli>(std::chrono::high_resolution_clock::now() - start).count();

    std::cout << "Part 1: " << p1 << " (" << t1 << "ms)" << std::endl;
    std::cout << "Part 2: " << p2 << " (" << t2 << "ms)" << std::endl;
    return 0;
}
