(ns advent.core-test
  (:require [clojure.test :refer [deftest is testing]]
            [advent.day1 :as day1]
            [advent.day2 :as day2]
            [advent.day3 :as day3]))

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
