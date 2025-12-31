#include <iostream>
#include <fstream>
#include <vector>
#include <string>
#include <chrono>

std::vector<std::string> parse_input(const std::string& filename) {
    std::vector<std::string> rotations;
    std::ifstream file(filename);
    std::string line;
    while (std::getline(file, line)) {
        if (!line.empty()) rotations.push_back(line);
    }
    return rotations;
}

std::pair<int, int> parse_rotation(const std::string& rot) {
    int sign = (rot[0] == 'R') ? 1 : -1;
    int amount = std::stoi(rot.substr(1));
    return {sign, amount};
}

int solve_part1(const std::vector<std::string>& rotations) {
    int pos = 50;
    int count = 0;
    for (const auto& rot : rotations) {
        auto [sign, amount] = parse_rotation(rot);
        pos = ((pos + sign * amount) % 100 + 100) % 100;
        if (pos == 0) count++;
    }
    return count;
}

int solve_part2(const std::vector<std::string>& rotations) {
    int pos = 50;
    int count = 0;
    for (const auto& rot : rotations) {
        auto [sign, amount] = parse_rotation(rot);
        for (int i = 0; i < amount; i++) {
            pos = ((pos + sign) % 100 + 100) % 100;
            if (pos == 0) count++;
        }
    }
    return count;
}

int main() {
    auto rotations = parse_input("../resources/day1-input.txt");

    auto start = std::chrono::high_resolution_clock::now();
    int p1 = solve_part1(rotations);
    auto t1 = std::chrono::duration<double, std::milli>(std::chrono::high_resolution_clock::now() - start).count();

    start = std::chrono::high_resolution_clock::now();
    int p2 = solve_part2(rotations);
    auto t2 = std::chrono::duration<double, std::milli>(std::chrono::high_resolution_clock::now() - start).count();

    std::cout << "Part 1: " << p1 << " (" << t1 << "ms)" << std::endl;
    std::cout << "Part 2: " << p2 << " (" << t2 << "ms)" << std::endl;
    return 0;
}
