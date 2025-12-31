(ns advent.day3
  (:require [clojure.string :as str]
            [clojure.java.io :as io]))

(defn parse-input [filename]
  (->> (slurp (io/resource filename))
       str/split-lines
       (remove str/blank?)))

(defn max-joltage-2 [bank]
  (let [n (count bank)]
    (apply max
           (for [i (range n)
                 j (range (inc i) n)]
             (+ (* 10 (- (int (nth bank i)) 48))
                (- (int (nth bank j)) 48))))))

(defn max-joltage-12 [bank]
  (let [n (count bank)]
    (loop [result []
           start 0
           picks-left 12]
      (if (zero? picks-left)
        (parse-long (apply str result))
        (let [remaining (dec picks-left)
              end (- n remaining)
              [best-digit best-idx]
              (reduce (fn [[bd bi] j]
                        (let [c (nth bank j)]
                          (if (pos? (compare c bd))
                            [c j]
                            [bd bi])))
                      [\0 start]
                      (range start end))]
          (recur (conj result best-digit)
                 (inc best-idx)
                 remaining))))))

(defn solve-part1 [banks]
  (reduce + (map max-joltage-2 banks)))

(defn solve-part2 [banks]
  (reduce + (map max-joltage-12 banks)))

(defn -main [& _]
  (let [input (parse-input "day3-input.txt")]
    (println "Part 1:" (solve-part1 input))
    (println "Part 2:" (solve-part2 input))))
