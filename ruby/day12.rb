#!/usr/bin/env ruby
require 'set'

module Day12
  def self.parse_input(filename)
    content = File.read(filename)
    parts = content.strip.split("\n\n")

    shape_sizes = []
    regions = []

    parts.each do |part|
      lines = part.strip.split("\n")
      first_line = lines[0]

      if first_line[0].match?(/\d/) && first_line.include?(':') && !first_line.include?('x')
        # Shape definition
        cells = Set.new
        lines[1..].each_with_index do |line, row|
          line.chars.each_with_index do |ch, col|
            cells.add([row, col]) if ch == '#'
          end
        end
        shape_sizes << cells.size
      else
        # Region definitions
        lines.each do |line|
          if line.include?('x') && line.include?(':')
            dims, counts = line.split(':')
            w, h = dims.split('x').map(&:to_i)
            quantities = counts.strip.split.map(&:to_i)
            regions << { w: w, h: h, quantities: quantities }
          end
        end
      end
    end

    { shape_sizes: shape_sizes, regions: regions }
  end

  def self.solve_part1(input)
    shape_sizes = input[:shape_sizes]
    regions = input[:regions]

    regions.count do |region|
      total_cells = region[:quantities].each_with_index.sum { |q, i| q * shape_sizes[i] }
      total_cells <= region[:w] * region[:h]
    end
  end

  def self.solve_part2(input)
    solve_part1(input)
  end
end

if __FILE__ == $0
  input_file = File.join(__dir__, '..', 'resources', 'day12-input.txt')
  input = Day12.parse_input(input_file)

  start = Process.clock_gettime(Process::CLOCK_MONOTONIC)
  p1 = Day12.solve_part1(input)
  t1 = (Process.clock_gettime(Process::CLOCK_MONOTONIC) - start) * 1000

  puts "Part 1: #{p1} (#{'%.2f' % t1}ms)"
end
