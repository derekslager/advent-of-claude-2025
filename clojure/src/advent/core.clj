(ns advent.core
  (:require [advent.day1 :as day1]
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

(defn timed [f]
  (let [start (System/nanoTime)
        result (f)
        elapsed (/ (- (System/nanoTime) start) 1e6)]
    [result elapsed]))

(defn -main [& _]
  (println "=== Day 1 ===")
  (let [input (day1/parse-input "day1-input.txt")
        [p1 t1] (timed #(day1/solve-part1 input))
        [p2 t2] (timed #(day1/solve-part2 input))]
    (printf "Part 1: %d (%.2fms)%n" p1 t1)
    (printf "Part 2: %d (%.2fms)%n" p2 t2))

  (println "\n=== Day 2 ===")
  (let [input (day2/parse-input "day2-input.txt")
        [p1 t1] (timed #(day2/solve-part1 input))
        [p2 t2] (timed #(day2/solve-part2 input))]
    (printf "Part 1: %d (%.2fms)%n" p1 t1)
    (printf "Part 2: %d (%.2fms)%n" p2 t2))

  (println "\n=== Day 3 ===")
  (let [input (day3/parse-input "day3-input.txt")
        [p1 t1] (timed #(day3/solve-part1 input))
        [p2 t2] (timed #(day3/solve-part2 input))]
    (printf "Part 1: %d (%.2fms)%n" p1 t1)
    (printf "Part 2: %d (%.2fms)%n" p2 t2))

  (println "\n=== Day 4 ===")
  (let [input (day4/parse-input "day4-input.txt")
        [p1 t1] (timed #(day4/solve-part1 input))
        [p2 t2] (timed #(day4/solve-part2 input))]
    (printf "Part 1: %d (%.2fms)%n" p1 t1)
    (printf "Part 2: %d (%.2fms)%n" p2 t2))

  (println "\n=== Day 5 ===")
  (let [input (day5/parse-input "day5-input.txt")
        [p1 t1] (timed #(day5/solve-part1 input))
        [p2 t2] (timed #(day5/solve-part2 input))]
    (printf "Part 1: %d (%.2fms)%n" p1 t1)
    (printf "Part 2: %d (%.2fms)%n" p2 t2))

  (println "\n=== Day 6 ===")
  (let [input (day6/parse-input "day6-input.txt")
        [p1 t1] (timed #(day6/solve-part1 input))
        [p2 t2] (timed #(day6/solve-part2 input))]
    (printf "Part 1: %d (%.2fms)%n" p1 t1)
    (printf "Part 2: %d (%.2fms)%n" p2 t2))

  (println "\n=== Day 7 ===")
  (let [input (day7/parse-input "day7-input.txt")
        [p1 t1] (timed #(day7/solve-part1 input))
        [p2 t2] (timed #(day7/solve-part2 input))]
    (printf "Part 1: %d (%.2fms)%n" p1 t1)
    (printf "Part 2: %d (%.2fms)%n" p2 t2))

  (println "\n=== Day 8 ===")
  (let [input (day8/parse-input "day8-input.txt")
        [p1 t1] (timed #(day8/solve-part1 input))
        [p2 t2] (timed #(day8/solve-part2 input))]
    (printf "Part 1: %d (%.2fms)%n" p1 t1)
    (printf "Part 2: %d (%.2fms)%n" p2 t2))

  (println "\n=== Day 9 ===")
  (let [input (day9/parse-input "day9-input.txt")
        [p1 t1] (timed #(day9/solve-part1 input))
        [p2 t2] (timed #(day9/solve-part2 input))]
    (printf "Part 1: %d (%.2fms)%n" p1 t1)
    (printf "Part 2: %d (%.2fms)%n" p2 t2))

  (println "\n=== Day 10 ===")
  (let [input (day10/parse-input "day10-input.txt")
        [p1 t1] (timed #(day10/solve-part1 input))
        [p2 t2] (timed #(day10/solve-part2 input))]
    (printf "Part 1: %d (%.2fms)%n" p1 t1)
    (printf "Part 2: %d (%.2fms)%n" p2 t2))

  (println "\n=== Day 11 ===")
  (let [input (day11/parse-input "day11-input.txt")
        [p1 t1] (timed #(day11/solve-part1 input))
        [p2 t2] (timed #(day11/solve-part2 input))]
    (printf "Part 1: %d (%.2fms)%n" p1 t1)
    (printf "Part 2: %d (%.2fms)%n" p2 t2))

  (println "\n=== Day 12 ===")
  (let [input (day12/parse-input "day12-input.txt")
        [p1 t1] (timed #(day12/solve-part1 input))]
    (printf "Part 1: %d (%.2fms)%n" p1 t1)))
