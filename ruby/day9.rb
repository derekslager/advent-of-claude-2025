#!/usr/bin/env ruby

module Day9
  Point2D = Struct.new(:x, :y)

  def self.parse_input(filename)
    File.readlines(filename).map(&:chomp).reject(&:empty?).map do |line|
      x, y = line.split(',').map(&:to_i)
      Point2D.new(x, y)
    end
  end

  def self.solve_part1(points)
    n = points.length
    max_area = 0

    (0...n).each do |i|
      ((i + 1)...n).each do |j|
        area = ((points[j].x - points[i].x).abs + 1) *
               ((points[j].y - points[i].y).abs + 1)
        max_area = [max_area, area].max
      end
    end

    max_area
  end

  def self.build_vertical_segments(points)
    n = points.length
    segments = []

    (0...n).each do |i|
      p1 = points[i]
      p2 = points[(i + 1) % n]
      if p1.x == p2.x
        segments << [p1.x, [p1.y, p2.y].min, [p1.y, p2.y].max]
      end
    end

    segments.sort_by { |s| s[0] }
  end

  def self.point_inside?(px, py, vertical_segments)
    crossings = vertical_segments.count do |x, y_min, y_max|
      x > px && y_min < py && py < y_max
    end
    crossings.odd?
  end

  def self.point_on_boundary?(px, py, points)
    n = points.length
    (0...n).any? do |i|
      p1 = points[i]
      p2 = points[(i + 1) % n]
      if p1.x == p2.x
        px == p1.x && py >= [p1.y, p2.y].min && py <= [p1.y, p2.y].max
      else
        py == p1.y && px >= [p1.x, p2.x].min && px <= [p1.x, p2.x].max
      end
    end
  end

  def self.point_inside_or_boundary?(px, py, points, vertical_segments)
    point_on_boundary?(px, py, points) || point_inside?(px, py, vertical_segments)
  end

  def self.rect_inside?(x_min, y_min, x_max, y_max, points, vertical_segments)
    # Check all four corners
    return false unless point_inside_or_boundary?(x_min, y_min, points, vertical_segments)
    return false unless point_inside_or_boundary?(x_max, y_min, points, vertical_segments)
    return false unless point_inside_or_boundary?(x_min, y_max, points, vertical_segments)
    return false unless point_inside_or_boundary?(x_max, y_max, points, vertical_segments)

    # Check vertical segments don't cross through rectangle
    vertical_segments.each do |x, seg_y_min, seg_y_max|
      if x_min < x && x < x_max
        return false if (seg_y_min < y_min && y_min < seg_y_max) ||
                        (seg_y_min < y_max && y_max < seg_y_max) ||
                        (y_min < seg_y_min && seg_y_max < y_max)
      end
    end

    # Check horizontal segments don't cross through rectangle
    n = points.length
    (0...n).each do |i|
      p1 = points[i]
      p2 = points[(i + 1) % n]
      if p1.y == p2.y
        seg_x_min = [p1.x, p2.x].min
        seg_x_max = [p1.x, p2.x].max
        y = p1.y
        if y_min < y && y < y_max
          return false if (seg_x_min < x_min && x_min < seg_x_max) ||
                          (seg_x_min < x_max && x_max < seg_x_max) ||
                          (x_min < seg_x_min && seg_x_max < x_max)
        end
      end
    end

    true
  end

  def self.solve_part2(points)
    n = points.length
    vertical_segments = build_vertical_segments(points)
    max_area = 0

    (0...n).each do |i|
      ((i + 1)...n).each do |j|
        x_min = [points[i].x, points[j].x].min
        x_max = [points[i].x, points[j].x].max
        y_min = [points[i].y, points[j].y].min
        y_max = [points[i].y, points[j].y].max

        if rect_inside?(x_min, y_min, x_max, y_max, points, vertical_segments)
          area = (x_max - x_min + 1) * (y_max - y_min + 1)
          max_area = [max_area, area].max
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
