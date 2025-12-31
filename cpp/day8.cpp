#include <iostream>
#include <fstream>
#include <sstream>
#include <vector>
#include <string>
#include <algorithm>
#include <map>
#include <chrono>

using namespace std;

struct Point3D {
    int64_t x, y, z;
};

vector<Point3D> parseInput(const string& filename) {
    ifstream file(filename);
    vector<Point3D> points;
    string line;
    while (getline(file, line)) {
        if (line.empty()) continue;
        Point3D p;
        char comma;
        istringstream iss(line);
        iss >> p.x >> comma >> p.y >> comma >> p.z;
        points.push_back(p);
    }
    return points;
}

class UnionFind {
public:
    vector<int> parent, rank_, size_;

    UnionFind(int n) : parent(n), rank_(n, 0), size_(n, 1) {
        for (int i = 0; i < n; i++) parent[i] = i;
    }

    int find(int x) {
        if (parent[x] != x) parent[x] = find(parent[x]);
        return parent[x];
    }

    bool unite(int x, int y) {
        int px = find(x), py = find(y);
        if (px == py) return false;
        if (rank_[px] < rank_[py]) swap(px, py);
        parent[py] = px;
        size_[px] += size_[py];
        if (rank_[px] == rank_[py]) rank_[px]++;
        return true;
    }

    int getSize(int x) { return size_[find(x)]; }
};

int64_t distSq(const Point3D& p1, const Point3D& p2) {
    int64_t dx = p1.x - p2.x;
    int64_t dy = p1.y - p2.y;
    int64_t dz = p1.z - p2.z;
    return dx*dx + dy*dy + dz*dz;
}

uint64_t solvePart1(const vector<Point3D>& points) {
    int n = points.size();
    vector<tuple<int64_t, int, int>> edges;

    for (int i = 0; i < n; i++) {
        for (int j = i + 1; j < n; j++) {
            edges.push_back({distSq(points[i], points[j]), i, j});
        }
    }

    sort(edges.begin(), edges.end());

    UnionFind uf(n);
    int connections = 0;

    for (auto& [d, i, j] : edges) {
        if (connections >= 1000) break;
        if (uf.find(i) != uf.find(j)) {
            uf.unite(i, j);
        }
        connections++;
    }

    map<int, int> circuitSizes;
    for (int i = 0; i < n; i++) {
        int root = uf.find(i);
        circuitSizes[root] = uf.getSize(i);
    }

    vector<int> sizes;
    for (auto& [k, v] : circuitSizes) sizes.push_back(v);
    sort(sizes.rbegin(), sizes.rend());

    if (sizes.size() >= 3) {
        return (uint64_t)sizes[0] * sizes[1] * sizes[2];
    } else if (sizes.size() == 2) {
        return (uint64_t)sizes[0] * sizes[1];
    } else if (sizes.size() == 1) {
        return sizes[0];
    }
    return 0;
}

int64_t solvePart2(const vector<Point3D>& points) {
    int n = points.size();
    vector<tuple<int64_t, int, int>> edges;

    for (int i = 0; i < n; i++) {
        for (int j = i + 1; j < n; j++) {
            edges.push_back({distSq(points[i], points[j]), i, j});
        }
    }

    sort(edges.begin(), edges.end());

    UnionFind uf(n);
    int lastI = 0, lastJ = 0;

    for (auto& [d, i, j] : edges) {
        if (uf.find(i) != uf.find(j)) {
            uf.unite(i, j);
            lastI = i;
            lastJ = j;
            if (uf.getSize(i) == n) break;
        }
    }

    return points[lastI].x * points[lastJ].x;
}

int main() {
    auto points = parseInput("../resources/day8-input.txt");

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
