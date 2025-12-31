#!/usr/bin/env ruby

module Day1
  def self.parse_input(filename)
    File.readlines(filename).map(&:strip).reject(&:empty?)
  end

  def self.parse_rotation(rot)
    direction = rot[0]
    amount = rot[1..].to_i
    sign = direction == 'R' ? 1 : -1
    [sign, amount]
  end

  def self.solve_part1(rotations)
    pos = 50
    count = 0
    rotations.each do |rot|
      sign, amount = parse_rotation(rot)
      pos = (pos + sign * amount) % 100
      count += 1 if pos == 0
    end
    count
  end

  def self.solve_part2(rotations)
    pos = 50
    count = 0
    rotations.each do |rot|
      sign, amount = parse_rotation(rot)
      amount.times do
        pos = (pos + sign) % 100
        count += 1 if pos == 0
      end
    end
    count
  end
end

if __FILE__ == $0
  input_file = File.join(__dir__, '..', 'resources', 'day1-input.txt')
  rotations = Day1.parse_input(input_file)

  start = Process.clock_gettime(Process::CLOCK_MONOTONIC)
  p1 = Day1.solve_part1(rotations)
  t1 = (Process.clock_gettime(Process::CLOCK_MONOTONIC) - start) * 1000

  start = Process.clock_gettime(Process::CLOCK_MONOTONIC)
  p2 = Day1.solve_part2(rotations)
  t2 = (Process.clock_gettime(Process::CLOCK_MONOTONIC) - start) * 1000

  puts "Part 1: #{p1} (#{'%.2f' % t1}ms)"
  puts "Part 2: #{p2} (#{'%.2f' % t2}ms)"
end
