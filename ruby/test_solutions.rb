#!/usr/bin/env ruby

require 'minitest/autorun'
require_relative 'day1'
require_relative 'day2'
require_relative 'day3'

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
