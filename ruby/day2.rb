#!/usr/bin/env ruby

module Day2
  POWERS = (0..15).map { |i| 10 ** i }.freeze

  def self.parse_input(filename)
    content = File.read(filename).strip
    content.split(',').filter_map do |part|
      if part.include?('-')
        a, b = part.split('-')
        [a.to_i, b.to_i]
      end
    end
  end

  def self.count_digits(n)
    return 1 if n < 10
    return 2 if n < 100
    return 3 if n < 1000
    return 4 if n < 10000
    return 5 if n < 100000
    return 6 if n < 1000000
    return 7 if n < 10000000
    return 8 if n < 100000000
    return 9 if n < 1000000000
    return 10 if n < 10000000000
    return 11 if n < 100000000000
    12
  end

  def self.repeated_twice?(n, num_digits)
    return false if num_digits.odd?
    half = num_digits >> 1
    divisor = POWERS[half]
    n / divisor == n % divisor
  end

  def self.repeated_pattern?(n, num_digits)
    return false if num_digits < 2

    # Pattern length 1: all same digit
    first_digit = n % 10
    temp = n / 10
    all_same = true
    while temp > 0
      unless temp % 10 == first_digit
        all_same = false
        break
      end
      temp /= 10
    end
    return true if all_same

    # Pattern lengths 2 and above
    pattern_len = 2
    half = num_digits / 2
    while pattern_len <= half
      if (num_digits % pattern_len).zero?
        divisor = POWERS[pattern_len]
        repetitions = num_digits / pattern_len

        temp = n
        first_chunk = temp % divisor
        temp /= divisor
        match = true
        (repetitions - 1).times do
          unless temp % divisor == first_chunk
            match = false
            break
          end
          temp /= divisor
        end
        return true if match
      end
      pattern_len += 1
    end
    false
  end

  def self.solve_part1(ranges)
    total = 0
    ranges.each do |start, finish|
      n = start
      while n <= finish
        num_digits = count_digits(n)
        total += n if repeated_twice?(n, num_digits)
        n += 1
      end
    end
    total
  end

  def self.solve_part2(ranges)
    total = 0
    ranges.each do |start, finish|
      n = start
      while n <= finish
        num_digits = count_digits(n)
        total += n if repeated_pattern?(n, num_digits)
        n += 1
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
