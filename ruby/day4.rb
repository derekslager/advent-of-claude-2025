#!/usr/bin/env ruby

module Day4
  def self.parse_input(filename)
    File.readlines(filename).map(&:chomp).reject(&:empty?)
  end

  def self.count_neighbors(grid, row, col)
    rows = grid.length
    cols = grid[0].length
    count = 0
    (-1..1).each do |dr|
      (-1..1).each do |dc|
        next if dr == 0 && dc == 0
        nr, nc = row + dr, col + dc
        if nr >= 0 && nr < rows && nc >= 0 && nc < cols && grid[nr][nc] == '@'
          count += 1
        end
      end
    end
    count
  end

  def self.find_accessible(grid)
    accessible = Set.new
    grid.each_with_index do |row, r|
      row.chars.each_with_index do |ch, c|
        if ch == '@' && count_neighbors(grid, r, c) < 4
          accessible << [r, c]
        end
      end
    end
    accessible
  end

  def self.solve_part1(grid)
    find_accessible(grid).size
  end

  def self.solve_part2(grid)
    grid = grid.map(&:dup)
    total = 0
    loop do
      accessible = find_accessible(grid)
      break if accessible.empty?
      total += accessible.size
      accessible.each do |r, c|
        grid[r][c] = '.'
      end
    end
    total
  end
end

if __FILE__ == $0
  require 'set'
  input_file = File.join(__dir__, '..', 'resources', 'day4-input.txt')
  grid = Day4.parse_input(input_file)

  start = Process.clock_gettime(Process::CLOCK_MONOTONIC)
  p1 = Day4.solve_part1(grid)
  t1 = (Process.clock_gettime(Process::CLOCK_MONOTONIC) - start) * 1000

  start = Process.clock_gettime(Process::CLOCK_MONOTONIC)
  p2 = Day4.solve_part2(grid)
  t2 = (Process.clock_gettime(Process::CLOCK_MONOTONIC) - start) * 1000

  puts "Part 1: #{p1} (#{'%.2f' % t1}ms)"
  puts "Part 2: #{p2} (#{'%.2f' % t2}ms)"
end
