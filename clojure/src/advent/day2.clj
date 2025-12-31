(ns advent.day2
  (:require [clojure.string :as str]
            [clojure.java.io :as io]))

(defn parse-input [filename]
  (->> (slurp (io/resource filename))
       str/trim
       (#(str/split % #","))
       (keep (fn [part]
               (let [parts (str/split part #"-")]
                 (when (= 2 (count parts))
                   (let [[a b] parts]
                     [(parse-long (str/trim a)) (parse-long (str/trim b))])))))))

(defn repeated-twice? [n]
  (let [s (str n)
        len (count s)]
    (and (even? len)
         (let [half (/ len 2)]
           (= (subs s 0 half) (subs s half))))))

(defn repeated-pattern? [n]
  (let [s (str n)
        len (count s)]
    (some (fn [pattern-len]
            (when (zero? (mod len pattern-len))
              (let [pattern (subs s 0 pattern-len)
                    reps (quot len pattern-len)]
                (= s (apply str (repeat reps pattern))))))
          (range 1 (inc (quot len 2))))))

(defn solve-part1 [ranges]
  (reduce + (for [[start end] ranges
                  n (range start (inc end))
                  :when (repeated-twice? n)]
              n)))

(defn solve-part2 [ranges]
  (reduce + (for [[start end] ranges
                  n (range start (inc end))
                  :when (repeated-pattern? n)]
              n)))

(defn -main [& _]
  (let [input (parse-input "day2-input.txt")]
    (println "Part 1:" (solve-part1 input))
    (println "Part 2:" (solve-part2 input))))
