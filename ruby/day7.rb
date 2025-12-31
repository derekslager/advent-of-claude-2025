#!/usr/bin/env ruby

require 'set'

module Day7
  def self.parse_input(filename)
    File.readlines(filename).map(&:chomp).reject(&:empty?)
  end

  def self.find_start(grid)
    grid.each_with_index do |row, r|
      row.each_char.with_index do |ch, c|
        return [r, c] if ch == 'S'
      end
    end
    nil
  end

  def self.solve_part1(grid)
    rows = grid.length
    cols = rows > 0 ? grid[0].length : 0
    start_r, start_c = find_start(grid)
    return 0 unless start_r

    beam_positions = Set.new([start_c])
    splits = 0
    r = start_r

    while r < rows - 1 && !beam_positions.empty?
      r += 1
      new_positions = Set.new

      beam_positions.each do |c|
        next if c < 0 || c >= cols
        ch = grid[r][c]
        if ch == '^'
          splits += 1
          new_positions << (c - 1)
          new_positions << (c + 1)
        else
          new_positions << c
        end
      end

      beam_positions = new_positions
    end

    splits
  end

  def self.solve_part2(grid)
    rows = grid.length
    cols = rows > 0 ? grid[0].length : 0
    start_r, start_c = find_start(grid)
    return 0 unless start_r

    timeline_counts = Hash.new(0)
    timeline_counts[start_c] = 1
    r = start_r

    while r < rows - 1 && !timeline_counts.empty?
      r += 1
      new_counts = Hash.new(0)

      timeline_counts.each do |c, count|
        next if c < 0 || c >= cols
        ch = grid[r][c]
        if ch == '^'
          new_counts[c - 1] += count
          new_counts[c + 1] += count
        else
          new_counts[c] += count
        end
      end

      timeline_counts = new_counts
    end

    timeline_counts.values.sum
  end
end

if __FILE__ == $0
  input_file = File.join(__dir__, '..', 'resources', 'day7-input.txt')
  grid = Day7.parse_input(input_file)

  start = Process.clock_gettime(Process::CLOCK_MONOTONIC)
  p1 = Day7.solve_part1(grid)
  t1 = (Process.clock_gettime(Process::CLOCK_MONOTONIC) - start) * 1000

  start = Process.clock_gettime(Process::CLOCK_MONOTONIC)
  p2 = Day7.solve_part2(grid)
  t2 = (Process.clock_gettime(Process::CLOCK_MONOTONIC) - start) * 1000

  puts "Part 1: #{p1} (#{'%.2f' % t1}ms)"
  puts "Part 2: #{p2} (#{'%.2f' % t2}ms)"
end
