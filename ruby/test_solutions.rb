#!/usr/bin/env ruby

require 'minitest/autorun'
require 'set'
require_relative 'day1'
require_relative 'day2'
require_relative 'day3'
require_relative 'day4'
require_relative 'day5'
require_relative 'day6'
require_relative 'day7'
require_relative 'day8'
require_relative 'day9'
require_relative 'day10'
require_relative 'day11'
require_relative 'day12'

class TestDay1 < Minitest::Test
  def setup
    @input_file = File.join(__dir__, '..', 'resources', 'day1-input.txt')
    @rotations = Day1.parse_input(@input_file)
  end

  def test_part1
    assert_equal 1150, Day1.solve_part1(@rotations)
  end

  def test_part2
    assert_equal 6738, Day1.solve_part2(@rotations)
  end
end

class TestDay2 < Minitest::Test
  def setup
    @input_file = File.join(__dir__, '..', 'resources', 'day2-input.txt')
    @ranges = Day2.parse_input(@input_file)
  end

  def test_part1
    assert_equal 19219508902, Day2.solve_part1(@ranges)
  end

  def test_part2
    assert_equal 27180728081, Day2.solve_part2(@ranges)
  end
end

class TestDay3 < Minitest::Test
  def setup
    @input_file = File.join(__dir__, '..', 'resources', 'day3-input.txt')
    @banks = Day3.parse_input(@input_file)
  end

  def test_part1
    assert_equal 17092, Day3.solve_part1(@banks)
  end

  def test_part2
    assert_equal 170147128753455, Day3.solve_part2(@banks)
  end
end

class TestDay4 < Minitest::Test
  def setup
    @input_file = File.join(__dir__, '..', 'resources', 'day4-input.txt')
    @grid = Day4.parse_input(@input_file)
  end

  def test_part1
    assert_equal 1376, Day4.solve_part1(@grid)
  end

  def test_part2
    assert_equal 8587, Day4.solve_part2(@grid)
  end
end

class TestDay5 < Minitest::Test
  def setup
    @input_file = File.join(__dir__, '..', 'resources', 'day5-input.txt')
    @input = Day5.parse_input(@input_file)
  end

  def test_part1
    assert_equal 874, Day5.solve_part1(@input[:ranges], @input[:ids])
  end

  def test_part2
    assert_equal 348548952146313, Day5.solve_part2(@input[:ranges])
  end
end

class TestDay6 < Minitest::Test
  def setup
    @input_file = File.join(__dir__, '..', 'resources', 'day6-input.txt')
    @lines = Day6.parse_input(@input_file)
  end

  def test_part1
    assert_equal 6100348226985, Day6.solve_part1(@lines)
  end

  def test_part2
    assert_equal 12377473011151, Day6.solve_part2(@lines)
  end
end

class TestDay7 < Minitest::Test
  def setup
    @input_file = File.join(__dir__, '..', 'resources', 'day7-input.txt')
    @grid = Day7.parse_input(@input_file)
  end

  def test_part1
    assert_equal 1524, Day7.solve_part1(@grid)
  end

  def test_part2
    assert_equal 32982105837605, Day7.solve_part2(@grid)
  end
end

class TestDay8 < Minitest::Test
  def setup
    @input_file = File.join(__dir__, '..', 'resources', 'day8-input.txt')
    @points = Day8.parse_input(@input_file)
  end

  def test_part1
    assert_equal 50568, Day8.solve_part1(@points)
  end

  def test_part2
    assert_equal 36045012, Day8.solve_part2(@points)
  end
end

class TestDay9 < Minitest::Test
  def setup
    @input_file = File.join(__dir__, '..', 'resources', 'day9-input.txt')
    @points = Day9.parse_input(@input_file)
  end

  def test_part1
    assert_equal 4777824480, Day9.solve_part1(@points)
  end

  def test_part2
    assert_equal 1542119040, Day9.solve_part2(@points)
  end
end

class TestDay10 < Minitest::Test
  def setup
    @input_file = File.join(__dir__, '..', 'resources', 'day10-input.txt')
    @machines = Day10.parse_input(@input_file)
  end

  def test_part1
    assert_equal 419, Day10.solve_part1(@machines)
  end

  def test_part2
    assert_equal 18369, Day10.solve_part2(@machines)
  end
end

class TestDay11 < Minitest::Test
  def setup
    @input_file = File.join(__dir__, '..', 'resources', 'day11-input.txt')
    @graph = Day11.parse_input(@input_file)
  end

  def test_part1
    assert_equal 690, Day11.solve_part1(@graph)
  end

  def test_part2
    assert_equal 557332758684000, Day11.solve_part2(@graph)
  end
end

class TestDay12 < Minitest::Test
  def setup
    @input_file = File.join(__dir__, '..', 'resources', 'day12-input.txt')
    @input = Day12.parse_input(@input_file)
  end

  def test_part1
    assert_equal 443, Day12.solve_part1(@input)
  end
end
