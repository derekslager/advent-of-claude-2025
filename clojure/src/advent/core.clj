(ns advent.core
  (:require [advent.day1 :as day1]
            [advent.day2 :as day2]
            [advent.day3 :as day3]))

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
    (printf "Part 2: %d (%.2fms)%n" p2 t2)))
