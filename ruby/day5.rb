#!/usr/bin/env ruby

module Day5
  def self.parse_input(filename)
    content = File.read(filename).strip
    parts = content.split("\n\n")

    ranges = parts[0].lines.select { |l| l.include?('-') }.map do |line|
      a, b = line.split('-').map(&:to_i)
      [a, b]
    end

    ids = parts.length > 1 ? parts[1].lines.reject(&:empty?).map { |l| l.strip.to_i } : []

    { ranges: ranges, ids: ids }
  end

  def self.solve_part1(ranges, ids)
    ids.count do |id|
      ranges.any? { |start, finish| id >= start && id <= finish }
    end
  end

  def self.solve_part2(ranges)
    sorted = ranges.sort_by(&:first)

    merged = []
    sorted.each do |start, finish|
      if merged.empty? || start > merged.last[1] + 1
        merged << [start, finish]
      else
        merged.last[1] = [merged.last[1], finish].max
      end
    end

    merged.sum { |s, e| e - s + 1 }
  end
end

if __FILE__ == $0
  input_file = File.join(__dir__, '..', 'resources', 'day5-input.txt')
  input = Day5.parse_input(input_file)

  start = Process.clock_gettime(Process::CLOCK_MONOTONIC)
  p1 = Day5.solve_part1(input[:ranges], input[:ids])
  t1 = (Process.clock_gettime(Process::CLOCK_MONOTONIC) - start) * 1000

  start = Process.clock_gettime(Process::CLOCK_MONOTONIC)
  p2 = Day5.solve_part2(input[:ranges])
  t2 = (Process.clock_gettime(Process::CLOCK_MONOTONIC) - start) * 1000

  puts "Part 1: #{p1} (#{'%.2f' % t1}ms)"
  puts "Part 2: #{p2} (#{'%.2f' % t2}ms)"
end
