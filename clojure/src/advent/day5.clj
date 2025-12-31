(ns advent.day5
  (:require [clojure.string :as str]
            [clojure.java.io :as io]))

(defn parse-input [filename]
  (let [content (slurp (io/resource filename))
        parts (str/split content #"\n\n")
        ranges (->> (str/split-lines (first parts))
                    (filter #(str/includes? % "-"))
                    (map (fn [line]
                           (let [[a b] (str/split line #"-")]
                             [(parse-long a) (parse-long b)]))))
        ids (if (> (count parts) 1)
              (->> (str/split-lines (second parts))
                   (remove str/blank?)
                   (map #(parse-long (str/trim %))))
              [])]
    {:ranges ranges :ids ids}))

(defn solve-part1 [{:keys [ranges ids]}]
  (count
   (filter (fn [id]
             (some (fn [[start end]]
                     (and (>= id start) (<= id end)))
                   ranges))
           ids)))

(defn solve-part2 [{:keys [ranges]}]
  (let [sorted (sort-by first ranges)
        merged (reduce (fn [acc [start end]]
                         (if (empty? acc)
                           [[start end]]
                           (let [[ls le] (last acc)]
                             (if (<= start (inc le))
                               (conj (vec (butlast acc)) [ls (max le end)])
                               (conj acc [start end])))))
                       []
                       sorted)]
    (reduce + (map (fn [[s e]] (inc (- e s))) merged))))

(defn -main [& _]
  (let [input (parse-input "day5-input.txt")]
    (println "Part 1:" (solve-part1 input))
    (println "Part 2:" (solve-part2 input))))
