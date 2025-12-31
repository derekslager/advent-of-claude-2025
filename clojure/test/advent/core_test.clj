(ns advent.core-test
  (:require [clojure.test :refer [deftest is testing]]
            [advent.day1 :as day1]
            [advent.day2 :as day2]
            [advent.day3 :as day3]
            [advent.day4 :as day4]
            [advent.day5 :as day5]
            [advent.day6 :as day6]
            [advent.day7 :as day7]
            [advent.day8 :as day8]
            [advent.day9 :as day9]
            [advent.day10 :as day10]
            [advent.day11 :as day11]
            [advent.day12 :as day12]))

(deftest day1-test
  (let [input (day1/parse-input "day1-input.txt")]
    (testing "Part 1"
      (is (= 1150 (day1/solve-part1 input))))
    (testing "Part 2"
      (is (= 6738 (day1/solve-part2 input))))))

(deftest day2-test
  (let [input (day2/parse-input "day2-input.txt")]
    (testing "Part 1"
      (is (= 19219508902 (day2/solve-part1 input))))
    (testing "Part 2"
      (is (= 27180728081 (day2/solve-part2 input))))))

(deftest day3-test
  (let [input (day3/parse-input "day3-input.txt")]
    (testing "Part 1"
      (is (= 17092 (day3/solve-part1 input))))
    (testing "Part 2"
      (is (= 170147128753455 (day3/solve-part2 input))))))

(deftest day4-test
  (let [input (day4/parse-input "day4-input.txt")]
    (testing "Part 1"
      (is (= 1376 (day4/solve-part1 input))))
    (testing "Part 2"
      (is (= 8587 (day4/solve-part2 input))))))

(deftest day5-test
  (let [input (day5/parse-input "day5-input.txt")]
    (testing "Part 1"
      (is (= 874 (day5/solve-part1 input))))
    (testing "Part 2"
      (is (= 348548952146313 (day5/solve-part2 input))))))

(deftest day6-test
  (let [input (day6/parse-input "day6-input.txt")]
    (testing "Part 1"
      (is (= 6100348226985 (day6/solve-part1 input))))
    (testing "Part 2"
      (is (= 12377473011151 (day6/solve-part2 input))))))

(deftest day7-test
  (let [input (day7/parse-input "day7-input.txt")]
    (testing "Part 1"
      (is (= 1524 (day7/solve-part1 input))))
    (testing "Part 2"
      (is (= 32982105837605 (day7/solve-part2 input))))))

(deftest day8-test
  (let [input (day8/parse-input "day8-input.txt")]
    (testing "Part 1"
      (is (= 50568 (day8/solve-part1 input))))
    (testing "Part 2"
      (is (= 36045012 (day8/solve-part2 input))))))

(deftest day9-test
  (let [input (day9/parse-input "day9-input.txt")]
    (testing "Part 1"
      (is (= 4777824480 (day9/solve-part1 input))))
    (testing "Part 2"
      (is (= 1542119040 (day9/solve-part2 input))))))

(deftest day10-test
  (let [input (day10/parse-input "day10-input.txt")]
    (testing "Part 1"
      (is (= 419 (day10/solve-part1 input))))
    (testing "Part 2"
      (is (= 18369 (day10/solve-part2 input))))))

(deftest day11-test
  (let [input (day11/parse-input "day11-input.txt")]
    (testing "Part 1"
      (is (= 690 (day11/solve-part1 input))))
    (testing "Part 2"
      (is (= 557332758684000 (day11/solve-part2 input))))))

(deftest day12-test
  (let [input (day12/parse-input "day12-input.txt")]
    (testing "Part 1"
      (is (= 443 (day12/solve-part1 input))))))
