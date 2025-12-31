#include <iostream>
#include <fstream>
#include <sstream>
#include <vector>
#include <string>
#include <algorithm>
#include <chrono>

using namespace std;

struct Point2D {
    int64_t x, y;
};

vector<Point2D> parseInput(const string& filename) {
    ifstream file(filename);
    vector<Point2D> points;
    string line;
    while (getline(file, line)) {
        if (line.empty()) continue;
        Point2D p;
        char comma;
        istringstream iss(line);
        iss >> p.x >> comma >> p.y;
        points.push_back(p);
    }
    return points;
}

int64_t solvePart1(const vector<Point2D>& points) {
    int64_t maxArea = 0;
    int n = points.size();

    for (int i = 0; i < n; i++) {
        for (int j = i + 1; j < n; j++) {
            int64_t area = (abs(points[j].x - points[i].x) + 1) *
                           (abs(points[j].y - points[i].y) + 1);
            maxArea = max(maxArea, area);
        }
    }

    return maxArea;
}

int64_t solvePart2(const vector<Point2D>& points) {
    int n = points.size();

    // Build vertical segments
    vector<tuple<int64_t, int64_t, int64_t>> verticalSegments;
    for (int i = 0; i < n; i++) {
        auto& p1 = points[i];
        auto& p2 = points[(i + 1) % n];
        if (p1.x == p2.x) {
            verticalSegments.push_back({p1.x, min(p1.y, p2.y), max(p1.y, p2.y)});
        }
    }
    sort(verticalSegments.begin(), verticalSegments.end());

    auto pointInside = [&](int64_t px, int64_t py) {
        int crossings = 0;
        for (auto& [x, yMin, yMax] : verticalSegments) {
            if (x > px && yMin < py && py < yMax) {
                crossings++;
            }
        }
        return crossings % 2 == 1;
    };

    auto pointOnBoundary = [&](int64_t px, int64_t py) {
        for (int i = 0; i < n; i++) {
            auto& p1 = points[i];
            auto& p2 = points[(i + 1) % n];
            if (p1.x == p2.x) {
                if (px == p1.x && py >= min(p1.y, p2.y) && py <= max(p1.y, p2.y)) {
                    return true;
                }
            } else {
                if (py == p1.y && px >= min(p1.x, p2.x) && px <= max(p1.x, p2.x)) {
                    return true;
                }
            }
        }
        return false;
    };

    auto pointInsideOrBoundary = [&](int64_t px, int64_t py) {
        return pointOnBoundary(px, py) || pointInside(px, py);
    };

    auto rectInside = [&](int64_t xMin, int64_t yMin, int64_t xMax, int64_t yMax) {
        if (!pointInsideOrBoundary(xMin, yMin)) return false;
        if (!pointInsideOrBoundary(xMax, yMin)) return false;
        if (!pointInsideOrBoundary(xMin, yMax)) return false;
        if (!pointInsideOrBoundary(xMax, yMax)) return false;

        for (auto& [x, segYMin, segYMax] : verticalSegments) {
            if (xMin < x && x < xMax) {
                if ((segYMin < yMin && yMin < segYMax) ||
                    (segYMin < yMax && yMax < segYMax)) {
                    return false;
                }
                if (yMin < segYMin && segYMax < yMax) {
                    return false;
                }
            }
        }

        for (int i = 0; i < n; i++) {
            auto& p1 = points[i];
            auto& p2 = points[(i + 1) % n];
            if (p1.y == p2.y) {
                int64_t segXMin = min(p1.x, p2.x);
                int64_t segXMax = max(p1.x, p2.x);
                int64_t y = p1.y;
                if (yMin < y && y < yMax) {
                    if ((segXMin < xMin && xMin < segXMax) ||
                        (segXMin < xMax && xMax < segXMax)) {
                        return false;
                    }
                    if (xMin < segXMin && segXMax < xMax) {
                        return false;
                    }
                }
            }
        }

        return true;
    };

    int64_t maxArea = 0;

    for (int i = 0; i < n; i++) {
        for (int j = i + 1; j < n; j++) {
            int64_t xMin = min(points[i].x, points[j].x);
            int64_t xMax = max(points[i].x, points[j].x);
            int64_t yMin = min(points[i].y, points[j].y);
            int64_t yMax = max(points[i].y, points[j].y);

            if (rectInside(xMin, yMin, xMax, yMax)) {
                int64_t area = (xMax - xMin + 1) * (yMax - yMin + 1);
                maxArea = max(maxArea, area);
            }
        }
    }

    return maxArea;
}

int main() {
    auto points = parseInput("../resources/day9-input.txt");

    auto start = chrono::high_resolution_clock::now();
    auto p1 = solvePart1(points);
    auto t1 = chrono::duration<double, milli>(chrono::high_resolution_clock::now() - start).count();

    start = chrono::high_resolution_clock::now();
    auto p2 = solvePart2(points);
    auto t2 = chrono::duration<double, milli>(chrono::high_resolution_clock::now() - start).count();

    cout << "Part 1: " << p1 << " (" << t1 << "ms)" << endl;
    cout << "Part 2: " << p2 << " (" << t2 << "ms)" << endl;
    return 0;
}
