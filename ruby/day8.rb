#!/usr/bin/env ruby

module Day8
  Point3D = Struct.new(:x, :y, :z)

  class UnionFind
    def initialize(n)
      @parent = (0...n).to_a
      @rank = Array.new(n, 0)
      @size = Array.new(n, 1)
    end

    def find(x)
      @parent[x] = find(@parent[x]) if @parent[x] != x
      @parent[x]
    end

    def unite(x, y)
      px, py = find(x), find(y)
      return false if px == py

      px, py = py, px if @rank[px] < @rank[py]
      @parent[py] = px
      @size[px] += @size[py]
      @rank[px] += 1 if @rank[px] == @rank[py]
      true
    end

    def get_size(x)
      @size[find(x)]
    end
  end

  def self.parse_input(filename)
    File.readlines(filename).map(&:chomp).reject(&:empty?).map do |line|
      x, y, z = line.split(',').map(&:to_i)
      Point3D.new(x, y, z)
    end
  end

  def self.dist_sq(p1, p2)
    dx = p1.x - p2.x
    dy = p1.y - p2.y
    dz = p1.z - p2.z
    dx * dx + dy * dy + dz * dz
  end

  def self.solve_part1(points)
    n = points.length
    edges = []

    (0...n).each do |i|
      ((i + 1)...n).each do |j|
        edges << [dist_sq(points[i], points[j]), i, j]
      end
    end

    edges.sort_by! { |e| e[0] }

    uf = UnionFind.new(n)
    connections = 0

    edges.each do |_, i, j|
      break if connections >= 1000
      uf.unite(i, j) if uf.find(i) != uf.find(j)
      connections += 1
    end

    circuit_sizes = {}
    (0...n).each do |i|
      root = uf.find(i)
      circuit_sizes[root] = uf.get_size(i)
    end

    sizes = circuit_sizes.values.sort.reverse

    case sizes.length
    when 0 then 0
    when 1 then sizes[0]
    when 2 then sizes[0] * sizes[1]
    else sizes[0] * sizes[1] * sizes[2]
    end
  end

  def self.solve_part2(points)
    n = points.length
    edges = []

    (0...n).each do |i|
      ((i + 1)...n).each do |j|
        edges << [dist_sq(points[i], points[j]), i, j]
      end
    end

    edges.sort_by! { |e| e[0] }

    uf = UnionFind.new(n)
    last_i, last_j = 0, 0

    edges.each do |_, i, j|
      if uf.find(i) != uf.find(j)
        uf.unite(i, j)
        last_i, last_j = i, j
        break if uf.get_size(i) == n
      end
    end

    points[last_i].x * points[last_j].x
  end
end

if __FILE__ == $0
  input_file = File.join(__dir__, '..', 'resources', 'day8-input.txt')
  points = Day8.parse_input(input_file)

  start = Process.clock_gettime(Process::CLOCK_MONOTONIC)
  p1 = Day8.solve_part1(points)
  t1 = (Process.clock_gettime(Process::CLOCK_MONOTONIC) - start) * 1000

  start = Process.clock_gettime(Process::CLOCK_MONOTONIC)
  p2 = Day8.solve_part2(points)
  t2 = (Process.clock_gettime(Process::CLOCK_MONOTONIC) - start) * 1000

  puts "Part 1: #{p1} (#{'%.2f' % t1}ms)"
  puts "Part 2: #{p2} (#{'%.2f' % t2}ms)"
end
