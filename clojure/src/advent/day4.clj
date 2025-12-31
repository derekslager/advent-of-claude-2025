(ns advent.day4
  (:require [clojure.string :as str]
            [clojure.java.io :as io]))

(defn parse-input [filename]
  (->> (slurp (io/resource filename))
       str/split-lines
       (remove str/blank?)
       (mapv vec)))

(defn count-neighbors [grid row col]
  (let [rows (count grid)
        cols (count (first grid))]
    (count
     (for [dr [-1 0 1]
           dc [-1 0 1]
           :when (not (and (zero? dr) (zero? dc)))
           :let [nr (+ row dr)
                 nc (+ col dc)]
           :when (and (>= nr 0) (< nr rows)
                      (>= nc 0) (< nc cols)
                      (= \@ (get-in grid [nr nc])))]
       1))))

(defn find-accessible [grid]
  (let [rows (count grid)
        cols (count (first grid))]
    (set
     (for [r (range rows)
           c (range cols)
           :when (and (= \@ (get-in grid [r c]))
                      (< (count-neighbors grid r c) 4))]
       [r c]))))

(defn solve-part1 [grid]
  (count (find-accessible grid)))

(defn solve-part2 [grid]
  (loop [grid grid
         total 0]
    (let [accessible (find-accessible grid)]
      (if (empty? accessible)
        total
        (recur (reduce (fn [g [r c]] (assoc-in g [r c] \.))
                       grid
                       accessible)
               (+ total (count accessible)))))))

(defn -main [& _]
  (let [input (parse-input "day4-input.txt")]
    (println "Part 1:" (solve-part1 input))
    (println "Part 2:" (solve-part2 input))))
