(ns advent.day7
  (:require [clojure.string :as str]
            [clojure.java.io :as io]))

(defn parse-input [filename]
  (->> (slurp (io/resource filename))
       str/split-lines
       (remove str/blank?)
       vec))

(defn find-start [grid]
  (first
   (for [r (range (count grid))
         c (range (count (get grid r)))
         :when (= \S (get-in grid [r c]))]
     [r c])))

(defn solve-part1 [grid]
  (let [rows (count grid)
        cols (if (pos? rows) (count (first grid)) 0)
        [start-r start-c] (find-start grid)]
    (when start-r
      (loop [r start-r
             beam-positions #{start-c}
             splits 0]
        (if (or (>= (inc r) rows) (empty? beam-positions))
          splits
          (let [next-r (inc r)
                result (reduce
                        (fn [[new-pos new-splits] c]
                          (if (or (neg? c) (>= c cols))
                            [new-pos new-splits]
                            (if (= \^ (get-in grid [next-r c]))
                              [(-> new-pos
                                   (conj (dec c))
                                   (conj (inc c)))
                               (inc new-splits)]
                              [(conj new-pos c) new-splits])))
                        [#{} splits]
                        beam-positions)
                [next-positions next-splits] result]
            (recur next-r next-positions next-splits)))))))

(defn solve-part2 [grid]
  (let [rows (count grid)
        cols (if (pos? rows) (count (first grid)) 0)
        [start-r start-c] (find-start grid)]
    (when start-r
      (loop [r start-r
             timeline-counts {start-c 1}]
        (if (or (>= (inc r) rows) (empty? timeline-counts))
          (reduce + (vals timeline-counts))
          (let [next-r (inc r)
                next-counts (reduce
                             (fn [acc [c cnt]]
                               (if (or (neg? c) (>= c cols))
                                 acc
                                 (if (= \^ (get-in grid [next-r c]))
                                   (-> acc
                                       (update (dec c) (fnil + 0) cnt)
                                       (update (inc c) (fnil + 0) cnt))
                                   (update acc c (fnil + 0) cnt))))
                             {}
                             timeline-counts)]
            (recur next-r next-counts)))))))

(defn -main [& _]
  (let [input (parse-input "day7-input.txt")]
    (println "Part 1:" (solve-part1 input))
    (println "Part 2:" (solve-part2 input))))
