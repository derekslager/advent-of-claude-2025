#!/usr/bin/env ruby

module Day3
  def self.parse_input(filename)
    File.readlines(filename).map(&:strip).reject(&:empty?)
  end

  def self.max_joltage_2(bank)
    n = bank.length
    max_val = 0
    # Pre-convert to integers for faster comparison
    digits = bank.chars.map(&:to_i)
    (0...n).each do |i|
      d1 = digits[i]
      ((i + 1)...n).each do |j|
        val = d1 * 10 + digits[j]
        max_val = val if val > max_val
      end
    end
    max_val
  end

  def self.max_joltage_12(bank)
    n = bank.length
    result = []
    start = 0

    12.times do |i|
      remaining_picks = 12 - i - 1
      best_digit = '0'
      best_idx = start
      end_idx = n - remaining_picks

      (start...end_idx).each do |j|
        if bank[j] > best_digit
          best_digit = bank[j]
          best_idx = j
        end
      end
      result << best_digit
      start = best_idx + 1
    end

    result.join.to_i
  end

  def self.solve_part1(banks)
    banks.sum { |bank| max_joltage_2(bank) }
  end

  def self.solve_part2(banks)
    banks.sum { |bank| max_joltage_12(bank) }
  end
end

if __FILE__ == $0
  input_file = File.join(__dir__, '..', 'resources', 'day3-input.txt')
  banks = Day3.parse_input(input_file)

  start = Process.clock_gettime(Process::CLOCK_MONOTONIC)
  p1 = Day3.solve_part1(banks)
  t1 = (Process.clock_gettime(Process::CLOCK_MONOTONIC) - start) * 1000

  start = Process.clock_gettime(Process::CLOCK_MONOTONIC)
  p2 = Day3.solve_part2(banks)
  t2 = (Process.clock_gettime(Process::CLOCK_MONOTONIC) - start) * 1000

  puts "Part 1: #{p1} (#{'%.2f' % t1}ms)"
  puts "Part 2: #{p2} (#{'%.2f' % t2}ms)"
end
