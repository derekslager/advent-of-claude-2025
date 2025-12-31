#!/usr/bin/env ruby

module Day4
  DIRECTIONS = [[-1, -1], [-1, 0], [-1, 1], [0, -1], [0, 1], [1, -1], [1, 0], [1, 1]]

  def self.parse_input(filename)
    File.readlines(filename).map(&:chomp).reject(&:empty?)
  end

  def self.count_neighbors(grid, row, col, rows, cols)
    count = 0
    DIRECTIONS.each do |dr, dc|
      nr, nc = row + dr, col + dc
      if nr >= 0 && nr < rows && nc >= 0 && nc < cols && grid[nr][nc] == '@'
        count += 1
      end
    end
    count
  end

  def self.find_accessible(grid)
    accessible = Set.new
    rows, cols = grid.length, grid[0].length
    grid.each_with_index do |row, r|
      row.chars.each_with_index do |ch, c|
        if ch == '@' && count_neighbors(grid, r, c, rows, cols) < 4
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
    rows, cols = grid.length, grid[0].length

    # Build initial neighbor counts for all '@' cells
    neighbor_counts = {}
    grid.each_with_index do |row, r|
      row.chars.each_with_index do |ch, c|
        if ch == '@'
          neighbor_counts[[r, c]] = count_neighbors(grid, r, c, rows, cols)
        end
      end
    end

    total = 0
    loop do
      # Find all accessible cells
      accessible = neighbor_counts.select { |_, cnt| cnt < 4 }.keys
      break if accessible.empty?

      total += accessible.size

      # Remove accessible cells and update neighbor counts
      accessible.each do |r, c|
        grid[r][c] = '.'
        neighbor_counts.delete([r, c])
        DIRECTIONS.each do |dr, dc|
          nr, nc = r + dr, c + dc
          neighbor_counts[[nr, nc]] -= 1 if neighbor_counts.key?([nr, nc])
        end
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
