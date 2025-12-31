#!/usr/bin/env ruby

module Day2
  def self.parse_input(filename)
    content = File.read(filename).strip
    content.split(',').filter_map do |part|
      if part.include?('-')
        a, b = part.split('-')
        [a.to_i, b.to_i]
      end
    end
  end

  def self.repeated_twice?(n)
    s = n.to_s
    len = s.length
    return false if len.odd?
    half = len / 2
    s[0...half] == s[half..]
  end

  def self.repeated_pattern?(n)
    s = n.to_s
    len = s.length
    (1..len / 2).any? do |pattern_len|
      next false unless (len % pattern_len).zero?
      pattern = s[0...pattern_len]
      pattern * (len / pattern_len) == s
    end
  end

  def self.solve_part1(ranges)
    total = 0
    ranges.each do |start, finish|
      (start..finish).each do |n|
        total += n if repeated_twice?(n)
      end
    end
    total
  end

  def self.solve_part2(ranges)
    total = 0
    ranges.each do |start, finish|
      (start..finish).each do |n|
        total += n if repeated_pattern?(n)
      end
    end
    total
  end
end

if __FILE__ == $0
  input_file = File.join(__dir__, '..', 'resources', 'day2-input.txt')
  ranges = Day2.parse_input(input_file)

  start = Process.clock_gettime(Process::CLOCK_MONOTONIC)
  p1 = Day2.solve_part1(ranges)
  t1 = (Process.clock_gettime(Process::CLOCK_MONOTONIC) - start) * 1000

  start = Process.clock_gettime(Process::CLOCK_MONOTONIC)
  p2 = Day2.solve_part2(ranges)
  t2 = (Process.clock_gettime(Process::CLOCK_MONOTONIC) - start) * 1000

  puts "Part 1: #{p1} (#{'%.2f' % t1}ms)"
  puts "Part 2: #{p2} (#{'%.2f' % t2}ms)"
end
