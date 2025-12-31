#!/usr/bin/env python3
import unittest
from pathlib import Path

import day1
import day2
import day3
import day4
import day5
import day6
import day7
import day8
import day9
import day10
import day11
import day12

class TestDay1(unittest.TestCase):
    def setUp(self):
        self.input_file = Path(__file__).parent.parent / "resources" / "day1-input.txt"
        self.rotations = day1.parse_input(self.input_file)

    def test_part1(self):
        self.assertEqual(day1.solve_part1(self.rotations), 1150)

    def test_part2(self):
        self.assertEqual(day1.solve_part2(self.rotations), 6738)

class TestDay2(unittest.TestCase):
    def setUp(self):
        self.input_file = Path(__file__).parent.parent / "resources" / "day2-input.txt"
        self.ranges = day2.parse_input(self.input_file)

    def test_part1(self):
        self.assertEqual(day2.solve_part1(self.ranges), 19219508902)

    def test_part2(self):
        self.assertEqual(day2.solve_part2(self.ranges), 27180728081)

class TestDay3(unittest.TestCase):
    def setUp(self):
        self.input_file = Path(__file__).parent.parent / "resources" / "day3-input.txt"
        self.banks = day3.parse_input(self.input_file)

    def test_part1(self):
        self.assertEqual(day3.solve_part1(self.banks), 17092)

    def test_part2(self):
        self.assertEqual(day3.solve_part2(self.banks), 170147128753455)

class TestDay4(unittest.TestCase):
    def setUp(self):
        self.input_file = Path(__file__).parent.parent / "resources" / "day4-input.txt"
        self.grid = day4.parse_input(self.input_file)

    def test_part1(self):
        self.assertEqual(day4.solve_part1(self.grid), 1376)

    def test_part2(self):
        self.assertEqual(day4.solve_part2(self.grid), 8587)

class TestDay5(unittest.TestCase):
    def setUp(self):
        self.input_file = Path(__file__).parent.parent / "resources" / "day5-input.txt"
        self.ranges, self.ids = day5.parse_input(self.input_file)

    def test_part1(self):
        self.assertEqual(day5.solve_part1(self.ranges, self.ids), 874)

    def test_part2(self):
        self.assertEqual(day5.solve_part2(self.ranges), 348548952146313)

class TestDay6(unittest.TestCase):
    def setUp(self):
        self.input_file = Path(__file__).parent.parent / "resources" / "day6-input.txt"
        self.lines = day6.parse_input(self.input_file)

    def test_part1(self):
        self.assertEqual(day6.solve_part1(self.lines), 6100348226985)

    def test_part2(self):
        self.assertEqual(day6.solve_part2(self.lines), 12377473011151)

class TestDay7(unittest.TestCase):
    def setUp(self):
        self.input_file = Path(__file__).parent.parent / "resources" / "day7-input.txt"
        self.grid = day7.parse_input(self.input_file)

    def test_part1(self):
        self.assertEqual(day7.solve_part1(self.grid), 1524)

    def test_part2(self):
        self.assertEqual(day7.solve_part2(self.grid), 32982105837605)

class TestDay8(unittest.TestCase):
    def setUp(self):
        self.input_file = Path(__file__).parent.parent / "resources" / "day8-input.txt"
        self.points = day8.parse_input(self.input_file)

    def test_part1(self):
        self.assertEqual(day8.solve_part1(self.points), 50568)

    def test_part2(self):
        self.assertEqual(day8.solve_part2(self.points), 36045012)

class TestDay9(unittest.TestCase):
    def setUp(self):
        self.input_file = Path(__file__).parent.parent / "resources" / "day9-input.txt"
        self.points = day9.parse_input(self.input_file)

    def test_part1(self):
        self.assertEqual(day9.solve_part1(self.points), 4777824480)

    def test_part2(self):
        self.assertEqual(day9.solve_part2(self.points), 1542119040)

class TestDay10(unittest.TestCase):
    def setUp(self):
        self.input_file = Path(__file__).parent.parent / "resources" / "day10-input.txt"
        self.machines = day10.parse_input(self.input_file)

    def test_part1(self):
        self.assertEqual(day10.solve_part1(self.machines), 419)

    def test_part2(self):
        self.assertEqual(day10.solve_part2(self.machines), 18369)

class TestDay11(unittest.TestCase):
    def setUp(self):
        self.input_file = Path(__file__).parent.parent / "resources" / "day11-input.txt"
        self.graph = day11.parse_input(self.input_file)

    def test_part1(self):
        self.assertEqual(day11.solve_part1(self.graph), 690)

    def test_part2(self):
        self.assertEqual(day11.solve_part2(self.graph), 557332758684000)

class TestDay12(unittest.TestCase):
    def setUp(self):
        self.input_file = Path(__file__).parent.parent / "resources" / "day12-input.txt"
        self.shapes, self.regions = day12.parse_input(self.input_file)

    def test_part1(self):
        self.assertEqual(day12.solve_part1(self.shapes, self.regions), 443)

if __name__ == "__main__":
    unittest.main()
