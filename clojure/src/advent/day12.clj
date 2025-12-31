(ns advent.day12
  (:require [clojure.string :as str]
            [clojure.java.io :as io]))

(defn parse-input [filename]
  (let [content (slurp (io/resource filename))
        parts (str/split content #"\n\n")]
    (reduce
     (fn [{:keys [shape-sizes regions]} part]
       (let [lines (str/split-lines (str/trim part))
             first-line (first lines)]
         (if (and (Character/isDigit (first first-line))
                  (str/includes? first-line ":")
                  (not (str/includes? first-line "x")))
           ;; Shape definition
           (let [cells (for [[row line] (map-indexed vector (rest lines))
                             [col ch] (map-indexed vector line)
                             :when (= ch \#)]
                         [row col])]
             {:shape-sizes (conj shape-sizes (count cells))
              :regions regions})
           ;; Region definitions
           (let [new-regions
                 (for [line lines
                       :when (and (str/includes? line "x")
                                  (str/includes? line ":"))]
                   (let [[dims counts] (str/split line #":")
                         [w h] (map parse-long (str/split dims #"x"))
                         quantities (mapv parse-long (str/split (str/trim counts) #"\s+"))]
                     {:w w :h h :quantities quantities}))]
             {:shape-sizes shape-sizes
              :regions (into regions new-regions)}))))
     {:shape-sizes [] :regions []}
     parts)))

(defn solve-part1 [{:keys [shape-sizes regions]}]
  (count
   (filter
    (fn [{:keys [w h quantities]}]
      (let [total-cells (reduce + (map-indexed (fn [i q] (* q (nth shape-sizes i))) quantities))]
        (<= total-cells (* w h))))
    regions)))

(defn solve-part2 [input]
  (solve-part1 input))

(defn -main [& _]
  (let [input (parse-input "day12-input.txt")]
    (println "Part 1:" (solve-part1 input))))
