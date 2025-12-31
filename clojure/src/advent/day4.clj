(ns advent.day4
  (:require [clojure.string :as str]
            [clojure.java.io :as io]))

(def directions [[-1 -1] [-1 0] [-1 1] [0 -1] [0 1] [1 -1] [1 0] [1 1]])

(defn parse-input [filename]
  (->> (slurp (io/resource filename))
       str/split-lines
       (remove str/blank?)
       (mapv vec)))

(defn count-neighbors [grid row col rows cols]
  (count
   (for [[dr dc] directions
         :let [nr (+ row dr)
               nc (+ col dc)]
         :when (and (>= nr 0) (< nr rows)
                    (>= nc 0) (< nc cols)
                    (= \@ (get-in grid [nr nc])))]
     1)))

(defn find-accessible [grid]
  (let [rows (count grid)
        cols (count (first grid))]
    (set
     (for [r (range rows)
           c (range cols)
           :when (and (= \@ (get-in grid [r c]))
                      (< (count-neighbors grid r c rows cols) 4))]
       [r c]))))

(defn solve-part1 [grid]
  (count (find-accessible grid)))

(defn solve-part2 [grid]
  (let [rows (count grid)
        cols (count (first grid))
        ;; Build initial neighbor counts
        initial-counts (into {}
                             (for [r (range rows)
                                   c (range cols)
                                   :when (= \@ (get-in grid [r c]))]
                               [[r c] (count-neighbors grid r c rows cols)]))]
    (loop [grid grid
           neighbor-counts initial-counts
           total 0]
      (let [accessible (filterv #(< (neighbor-counts %) 4) (keys neighbor-counts))]
        (if (empty? accessible)
          total
          (let [new-grid (reduce (fn [g [r c]] (assoc-in g [r c] \.)) grid accessible)
                new-counts (reduce
                            (fn [counts [r c]]
                              (let [counts (dissoc counts [r c])]
                                (reduce
                                 (fn [cts [dr dc]]
                                   (let [nr (+ r dr) nc (+ c dc)]
                                     (if (contains? cts [nr nc])
                                       (update cts [nr nc] dec)
                                       cts)))
                                 counts
                                 directions)))
                            neighbor-counts
                            accessible)]
            (recur new-grid new-counts (+ total (count accessible)))))))))

(defn -main [& _]
  (let [input (parse-input "day4-input.txt")]
    (println "Part 1:" (solve-part1 input))
    (println "Part 2:" (solve-part2 input))))
