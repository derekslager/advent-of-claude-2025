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
    pattern_len = 1
    while pattern_len <= len / 2
      if (len % pattern_len).zero?
        pattern = s[0, pattern_len]
        repeats = len / pattern_len
        match = true
        k = 1
        while k < repeats
          unless s[k * pattern_len, pattern_len] == pattern
            match = false
            break
          end
          k += 1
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
      (start..finish).each do |n|
        total += n if repeated_twice?(n)
      end
    end
    total
  end

  def self.solve_part2(ranges)
    total = 0
    ranges.each do |start, finish|
      n = start
      while n <= finish
        s = n.to_s
        len = s.length
        pattern_len = 1
        found = false
        while pattern_len <= len / 2
          if (len % pattern_len).zero?
            pattern = s[0, pattern_len]
            repeats = len / pattern_len
            match = true
            k = 1
            while k < repeats
              unless s[k * pattern_len, pattern_len] == pattern
                match = false
                break
              end
              k += 1
            end
            if match
              found = true
              break
            end
          end
          pattern_len += 1
        end
        total += n if found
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
