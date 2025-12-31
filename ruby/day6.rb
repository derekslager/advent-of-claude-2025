#!/usr/bin/env ruby

module Day6
  def self.parse_input(filename)
    File.readlines(filename).map(&:chomp).reject(&:empty?)
  end

  def self.parse_problems(lines)
    return [] if lines.empty?

    width = lines.map(&:length).max
    padded = lines.map { |l| l.ljust(width) }

    problems = []
    col = 0
    while col < width
      col += 1 while col < width && padded.all? { |l| l[col] == ' ' }
      break if col >= width

      start_col = col
      col += 1 while col < width && !padded.all? { |l| l[col] == ' ' }

      problem_lines = padded.map { |l| l[start_col...col] }
      problems << problem_lines unless problem_lines.empty?
    end
    problems
  end

  def self.solve_problem_part1(problem_lines)
    numbers = []
    operator = nil

    problem_lines.each do |line|
      stripped = line.strip
      if stripped == '+' || stripped == '*'
        operator = stripped
      elsif !stripped.empty?
        num_str = stripped.gsub(/\D/, '')
        numbers << num_str.to_i unless num_str.empty?
      end
    end

    return 0 if numbers.empty? || operator.nil?

    if operator == '+'
      numbers.sum
    else
      numbers.reduce(1, :*)
    end
  end

  def self.solve_problem_part2(problem_lines)
    return 0 if problem_lines.empty?

    width = problem_lines[0].length
    num_rows = problem_lines.length - 1
    operator = problem_lines.last.strip

    unless ['+', '*'].include?(operator)
      problem_lines.each do |line|
        line.each_char do |c|
          if c == '+' || c == '*'
            operator = c
            break
          end
        end
        break if ['+', '*'].include?(operator)
      end
    end

    numbers = []
    (width - 1).downto(0) do |col|
      num_str = ''
      (0...num_rows).each do |row|
        ch = problem_lines[row][col]
        num_str += ch if ch =~ /\d/
      end
      numbers << num_str.to_i unless num_str.empty?
    end

    return 0 if numbers.empty? || !['+', '*'].include?(operator)

    if operator == '+'
      numbers.sum
    else
      numbers.reduce(1, :*)
    end
  end

  def self.solve_part1(lines)
    parse_problems(lines).sum { |p| solve_problem_part1(p) }
  end

  def self.solve_part2(lines)
    parse_problems(lines).sum { |p| solve_problem_part2(p) }
  end
end

if __FILE__ == $0
  input_file = File.join(__dir__, '..', 'resources', 'day6-input.txt')
  lines = Day6.parse_input(input_file)

  start = Process.clock_gettime(Process::CLOCK_MONOTONIC)
  p1 = Day6.solve_part1(lines)
  t1 = (Process.clock_gettime(Process::CLOCK_MONOTONIC) - start) * 1000

  start = Process.clock_gettime(Process::CLOCK_MONOTONIC)
  p2 = Day6.solve_part2(lines)
  t2 = (Process.clock_gettime(Process::CLOCK_MONOTONIC) - start) * 1000

  puts "Part 1: #{p1} (#{'%.2f' % t1}ms)"
  puts "Part 2: #{p2} (#{'%.2f' % t2}ms)"
end
