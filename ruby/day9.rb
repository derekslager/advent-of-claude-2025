#!/usr/bin/env ruby
require 'set'

module Day9
  def self.parse_input(filename)
    File.readlines(filename).map(&:chomp).reject(&:empty?).map do |line|
      x, y = line.split(',').map(&:to_i)
      [x, y]
    end
  end

  def self.solve_part1(points)
    n = points.length
    max_area = 0

    (0...n).each do |i|
      x1, y1 = points[i]
      ((i + 1)...n).each do |j|
        x2, y2 = points[j]
        area = ((x2 - x1).abs + 1) * ((y2 - y1).abs + 1)
        max_area = area if area > max_area
      end
    end

    max_area
  end

  def self.solve_part2(points)
    n = points.length

    # Pre-compute segments and boundary points
    vertical_segments = []
    horizontal_segments = []
    boundary_points = Set.new

    (0...n).each do |i|
      x1, y1 = points[i]
      x2, y2 = points[(i + 1) % n]

      if x1 == x2  # Vertical
        y_min, y_max = y1 < y2 ? [y1, y2] : [y2, y1]
        vertical_segments << [x1, y_min, y_max]
        (y_min..y_max).each { |y| boundary_points.add([x1, y]) }
      else  # Horizontal
        x_min, x_max = x1 < x2 ? [x1, x2] : [x2, x1]
        horizontal_segments << [y1, x_min, x_max]
        (x_min..x_max).each { |x| boundary_points.add([x, y1]) }
      end
    end

    vertical_segments.sort_by! { |s| s[0] }
    horizontal_segments.sort_by! { |s| s[0] }

    point_inside = lambda do |px, py|
      crossings = 0
      vertical_segments.each do |x, y_min, y_max|
        next if x <= px
        crossings += 1 if y_min < py && py < y_max
      end
      crossings.odd?
    end

    rect_inside = lambda do |x_min, y_min, x_max, y_max|
      # Check corners
      [[x_min, y_min], [x_max, y_min], [x_min, y_max], [x_max, y_max]].each do |px, py|
        unless boundary_points.include?([px, py]) || point_inside.call(px, py)
          return false
        end
      end

      # Check vertical segments
      vertical_segments.each do |x, seg_y_min, seg_y_max|
        next if x <= x_min
        break if x >= x_max
        if (seg_y_min < y_min && y_min < seg_y_max) ||
           (seg_y_min < y_max && y_max < seg_y_max) ||
           (y_min < seg_y_min && seg_y_max < y_max)
          return false
        end
      end

      # Check horizontal segments
      horizontal_segments.each do |y, seg_x_min, seg_x_max|
        next if y <= y_min
        break if y >= y_max
        if (seg_x_min < x_min && x_min < seg_x_max) ||
           (seg_x_min < x_max && x_max < seg_x_max) ||
           (x_min < seg_x_min && seg_x_max < x_max)
          return false
        end
      end

      true
    end

    max_area = 0

    (0...n).each do |i|
      x1, y1 = points[i]
      ((i + 1)...n).each do |j|
        x2, y2 = points[j]
        x_min, x_max = x1 < x2 ? [x1, x2] : [x2, x1]
        y_min, y_max = y1 < y2 ? [y1, y2] : [y2, y1]

        if rect_inside.call(x_min, y_min, x_max, y_max)
          area = (x_max - x_min + 1) * (y_max - y_min + 1)
          max_area = area if area > max_area
        end
      end
    end

    max_area
  end
end

if __FILE__ == $0
  input_file = File.join(__dir__, '..', 'resources', 'day9-input.txt')
  points = Day9.parse_input(input_file)

  start = Process.clock_gettime(Process::CLOCK_MONOTONIC)
  p1 = Day9.solve_part1(points)
  t1 = (Process.clock_gettime(Process::CLOCK_MONOTONIC) - start) * 1000

  start = Process.clock_gettime(Process::CLOCK_MONOTONIC)
  p2 = Day9.solve_part2(points)
  t2 = (Process.clock_gettime(Process::CLOCK_MONOTONIC) - start) * 1000

  puts "Part 1: #{p1} (#{'%.2f' % t1}ms)"
  puts "Part 2: #{p2} (#{'%.2f' % t2}ms)"
end
