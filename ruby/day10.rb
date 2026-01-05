#!/usr/bin/env ruby
require 'set'
require 'highs'

module Day10
  Machine = Struct.new(:lights, :buttons, :joltage)

  def self.parse_input(filename)
    File.readlines(filename).map(&:chomp).reject(&:empty?).map do |line|
      lights_match = line.match(/\[([.#]+)\]/)
      lights = lights_match[1].chars.map { |c| c == '#' ? 1 : 0 }

      buttons = line.scan(/\(([0-9,]+)\)/).map { |m| m[0].split(',').map(&:to_i) }

      jolt_match = line.match(/\{([0-9,]+)\}/)
      joltage = jolt_match[1].split(',').map(&:to_i)

      Machine.new(lights, buttons, joltage)
    end
  end

  def self.gcd(a, b)
    a, b = a.abs, b.abs
    b == 0 ? a : gcd(b, a % b)
  end

  def self.solve_gf2(target, buttons)
    n_lights = target.length
    n_buttons = buttons.length

    return target.all?(&:zero?) ? 0 : -1 if n_buttons == 0

    # Build augmented matrix [A | target]
    matrix = (0...n_lights).map do |light|
      row = buttons.map { |btn| btn.include?(light) ? 1 : 0 }
      row << target[light]
      row
    end

    # Gaussian elimination over GF(2)
    pivot_cols = []
    pivot_row = 0

    (0...n_buttons).each do |col|
      break if pivot_row >= n_lights

      found = (pivot_row...n_lights).find { |row| matrix[row][col] == 1 }
      next unless found

      matrix[pivot_row], matrix[found] = matrix[found], matrix[pivot_row]
      pivot_cols << col

      (0...n_lights).each do |row|
        next if row == pivot_row || matrix[row][col] != 1
        (0..n_buttons).each { |c| matrix[row][c] ^= matrix[pivot_row][c] }
      end

      pivot_row += 1
    end

    # Check for inconsistency
    (0...n_lights).each do |row|
      if (0...n_buttons).all? { |c| matrix[row][c] == 0 } && matrix[row][n_buttons] == 1
        return -1
      end
    end

    # Find free variables
    pivot_set = pivot_cols.to_set
    free_cols = (0...n_buttons).reject { |c| pivot_set.include?(c) }

    # Try all combinations of free variables
    min_presses = Float::INFINITY

    (0...(1 << free_cols.length)).each do |mask|
      solution = Array.new(n_buttons, 0)

      # Set free variables
      free_cols.each_with_index { |col, i| solution[col] = (mask >> i) & 1 }

      # Back substitute
      pivot_cols.reverse.each_with_index do |col, rev_i|
        i = pivot_cols.length - 1 - rev_i
        val = matrix[i][n_buttons]
        ((col + 1)...n_buttons).each { |c| val ^= matrix[i][c] * solution[c] }
        solution[col] = val
      end

      min_presses = [min_presses, solution.sum].min
    end

    min_presses == Float::INFINITY ? -1 : min_presses
  end

  # Use HiGHS MIP solver for integer linear programming
  def self.solve_integer_system(target, buttons)
    n_counters = target.length
    n_buttons = buttons.length

    return target.all?(&:zero?) ? 0 : -1 if n_buttons == 0
    return 0 if target.all?(&:zero?)

    begin
      max_val = target.max + 10

      # Build constraint matrix in rowwise sparse format
      # Each constraint: sum of buttons affecting counter i = target[i]
      a_start = [0]
      a_index = []
      a_value = []

      row_lower = []
      row_upper = []

      n_counters.times do |counter|
        row_lower << target[counter].to_f
        row_upper << target[counter].to_f

        buttons.each_with_index do |btn, btn_idx|
          if btn.include?(counter)
            a_index << btn_idx
            a_value << 1.0
          end
        end
        a_start << a_index.length
      end

      # Solve using HiGHS MIP
      model = Highs.mip(
        sense: :minimize,
        col_cost: Array.new(n_buttons, 1.0),
        col_lower: Array.new(n_buttons, 0.0),
        col_upper: Array.new(n_buttons, max_val.to_f),
        row_lower: row_lower,
        row_upper: row_upper,
        a_format: :rowwise,
        a_start: a_start,
        a_index: a_index,
        a_value: a_value,
        integrality: Array.new(n_buttons, 1)  # 1 = integer
      )

      result = model.solve

      if result[:status] == :optimal
        result[:col_value].sum.round
      else
        -1
      end
    rescue => e
      -1
    end
  end

  def self.solve_part1(machines)
    machines.sum do |m|
      presses = solve_gf2(m.lights, m.buttons)
      presses >= 0 ? presses : 0
    end
  end

  def self.solve_part2(machines)
    machines.sum do |m|
      presses = solve_integer_system(m.joltage, m.buttons)
      presses >= 0 ? presses : 0
    end
  end
end

if __FILE__ == $0
  input_file = File.join(__dir__, '..', 'resources', 'day10-input.txt')
  machines = Day10.parse_input(input_file)

  start = Process.clock_gettime(Process::CLOCK_MONOTONIC)
  p1 = Day10.solve_part1(machines)
  t1 = (Process.clock_gettime(Process::CLOCK_MONOTONIC) - start) * 1000

  start = Process.clock_gettime(Process::CLOCK_MONOTONIC)
  p2 = Day10.solve_part2(machines)
  t2 = (Process.clock_gettime(Process::CLOCK_MONOTONIC) - start) * 1000

  puts "Part 1: #{p1} (#{'%.2f' % t1}ms)"
  puts "Part 2: #{p2} (#{'%.2f' % t2}ms)"
end
