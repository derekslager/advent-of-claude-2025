#!/usr/bin/env ruby

module Day11
  def self.parse_input(filename)
    graph = {}
    File.readlines(filename).each do |line|
      line = line.chomp
      next if line.empty?
      source, targets_str = line.split(':')
      graph[source.strip] = targets_str.strip.split
    end
    graph
  end

  def self.count_paths(graph, start, finish, memo = {})
    return 1 if start == finish
    return memo[start] if memo.key?(start)
    return 0 unless graph.key?(start)

    count = graph[start].sum { |neighbor| count_paths(graph, neighbor, finish, memo) }
    memo[start] = count
    count
  end

  def self.solve_part1(graph)
    count_paths(graph, 'you', 'out')
  end

  def self.solve_part2(graph)
    # Count paths from svr to out that visit both dac and fft
    # Two possible orderings: svr->dac->fft->out or svr->fft->dac->out

    # Path 1: svr -> ... -> dac -> ... -> fft -> ... -> out
    svr_to_dac = count_paths(graph, 'svr', 'dac', {})
    dac_to_fft = count_paths(graph, 'dac', 'fft', {})
    fft_to_out = count_paths(graph, 'fft', 'out', {})
    path1 = svr_to_dac * dac_to_fft * fft_to_out

    # Path 2: svr -> ... -> fft -> ... -> dac -> ... -> out
    svr_to_fft = count_paths(graph, 'svr', 'fft', {})
    fft_to_dac = count_paths(graph, 'fft', 'dac', {})
    dac_to_out = count_paths(graph, 'dac', 'out', {})
    path2 = svr_to_fft * fft_to_dac * dac_to_out

    path1 + path2
  end
end

if __FILE__ == $0
  input_file = File.join(__dir__, '..', 'resources', 'day11-input.txt')
  graph = Day11.parse_input(input_file)

  start = Process.clock_gettime(Process::CLOCK_MONOTONIC)
  p1 = Day11.solve_part1(graph)
  t1 = (Process.clock_gettime(Process::CLOCK_MONOTONIC) - start) * 1000

  start = Process.clock_gettime(Process::CLOCK_MONOTONIC)
  p2 = Day11.solve_part2(graph)
  t2 = (Process.clock_gettime(Process::CLOCK_MONOTONIC) - start) * 1000

  puts "Part 1: #{p1} (#{'%.2f' % t1}ms)"
  puts "Part 2: #{p2} (#{'%.2f' % t2}ms)"
end
