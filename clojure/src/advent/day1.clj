(ns advent.day1
  (:require [clojure.string :as str]
            [clojure.java.io :as io]))

(defn parse-input [filename]
  (->> (slurp (io/resource filename))
       str/split-lines
       (remove str/blank?)))

(defn parse-rotation [rot]
  (let [direction (first rot)
        amount (parse-long (subs rot 1))]
    [(if (= direction \R) 1 -1) amount]))

(defn solve-part1 [rotations]
  (loop [pos 50
         count 0
         [rot & rest] rotations]
    (if (nil? rot)
      count
      (let [[sign amount] (parse-rotation rot)
            new-pos (mod (+ pos (* sign amount)) 100)]
        (recur new-pos
               (if (zero? new-pos) (inc count) count)
               rest)))))

(defn solve-part2 [rotations]
  (loop [pos 50
         count 0
         [rot & rest] rotations]
    (if (nil? rot)
      count
      (let [[sign amount] (parse-rotation rot)
            [new-pos new-count]
            (loop [p pos c count i 0]
              (if (= i amount)
                [p c]
                (let [np (mod (+ p sign) 100)]
                  (recur np (if (zero? np) (inc c) c) (inc i)))))]
        (recur new-pos new-count rest)))))

(defn -main [& _]
  (let [input (parse-input "day1-input.txt")]
    (println "Part 1:" (solve-part1 input))
    (println "Part 2:" (solve-part2 input))))
