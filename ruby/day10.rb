#!/usr/bin/env ruby
require 'set'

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

  def self.solve_integer_system(target, buttons)
    n_counters = target.length
    n_buttons = buttons.length

    return target.all?(&:zero?) ? 0 : -1 if n_buttons == 0
    return 0 if target.all?(&:zero?)

    # Build augmented matrix [A | target]
    augmented = (0...n_counters).map do |counter|
      row = buttons.map { |btn| btn.include?(counter) ? 1 : 0 }
      row << target[counter]
      row
    end

    # Gaussian elimination with integer arithmetic
    pivot_cols = []
    pivot_row = 0

    (0...n_buttons).each do |col|
      break if pivot_row >= n_counters

      found = (pivot_row...n_counters).find { |row| augmented[row][col] != 0 }
      next unless found

      augmented[pivot_row], augmented[found] = augmented[found], augmented[pivot_row]
      pivot_cols << col

      (0...n_counters).each do |row|
        next if row == pivot_row || augmented[row][col] == 0

        a = augmented[pivot_row][col]
        b = augmented[row][col]
        (0..n_buttons).each do |c|
          augmented[row][c] = augmented[row][c] * a - augmented[pivot_row][c] * b
        end

        # Reduce by GCD
        g = augmented[row].reduce(0) { |acc, v| gcd(acc, v) }
        if g > 1
          (0..n_buttons).each { |c| augmented[row][c] /= g }
        end
      end

      pivot_row += 1
    end

    # Check for inconsistency
    (0...n_counters).each do |row|
      if (0...n_buttons).all? { |c| augmented[row][c] == 0 } && augmented[row][n_buttons] != 0
        return -1
      end
    end

    # Find free variables
    pivot_set = pivot_cols.to_set
    free_cols = (0...n_buttons).reject { |c| pivot_set.include?(c) }

    max_free = target.max + 10
    best_result = Float::INFINITY

    try_free_vars = lambda do |idx, free_vals, current_sum|
      return if current_sum >= best_result

      if idx == free_cols.length
        solution = Array.new(n_buttons, 0)

        # Set free variables
        free_cols.each_with_index { |col, i| solution[col] = free_vals[i] }

        # Back substitute
        pivot_cols.reverse.each_with_index do |col, rev_i|
          i = pivot_cols.length - 1 - rev_i
          rhs = augmented[i][n_buttons]
          ((col + 1)...n_buttons).each { |c| rhs -= augmented[i][c] * solution[c] }
          pivot = augmented[i][col]
          return if rhs % pivot != 0
          solution[col] = rhs / pivot
          return if solution[col] < 0
        end

        total = solution.sum
        best_result = [best_result, total].min
        return
      end

      (0..max_free).each do |v|
        break if v + current_sum >= best_result
        free_vals[idx] = v
        try_free_vars.call(idx + 1, free_vals, current_sum + v)
      end
    end

    if free_cols.length <= 4
      try_free_vars.call(0, Array.new(free_cols.length, 0), 0)
    elsif free_cols.empty?
      solution = Array.new(n_buttons, 0)
      pivot_cols.reverse.each_with_index do |col, rev_i|
        i = pivot_cols.length - 1 - rev_i
        rhs = augmented[i][n_buttons]
        ((col + 1)...n_buttons).each { |c| rhs -= augmented[i][c] * solution[c] }
        pivot = augmented[i][col]
        return -1 if rhs % pivot != 0
        solution[col] = rhs / pivot
        return -1 if solution[col] < 0
      end
      best_result = solution.sum
    else
      # Random search for many free variables
      10000.times do |attempt|
        break if best_result < Float::INFINITY

        free_vals = free_cols.each_with_index.map { |_, i| (attempt * (i + 1) * 17) % 50 }
        solution = Array.new(n_buttons, 0)

        free_cols.each_with_index { |col, i| solution[col] = free_vals[i] }

        valid = true
        pivot_cols.reverse.each_with_index do |col, rev_i|
          i = pivot_cols.length - 1 - rev_i
          rhs = augmented[i][n_buttons]
          ((col + 1)...n_buttons).each { |c| rhs -= augmented[i][c] * solution[c] }
          pivot = augmented[i][col]
          if rhs % pivot != 0 || rhs / pivot < 0
            valid = false
            break
          end
          solution[col] = rhs / pivot
        end

        best_result = [best_result, solution.sum].min if valid
      end
    end

    best_result == Float::INFINITY ? -1 : best_result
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
