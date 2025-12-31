(ns advent.day11
  (:require [clojure.string :as str]
            [clojure.java.io :as io]))

(defn parse-input [filename]
  (->> (slurp (io/resource filename))
       str/split-lines
       (remove str/blank?)
       (reduce (fn [graph line]
                 (let [[source targets-str] (str/split line #":")
                       targets (str/split (str/trim targets-str) #"\s+")]
                   (assoc graph (str/trim source) targets)))
               {})))

(defn count-paths [graph start end]
  (let [memo (atom {})]
    (letfn [(dfs [node]
              (cond
                (= node end) 1
                (contains? @memo node) (@memo node)
                (not (contains? graph node)) 0
                :else
                (let [count (reduce + (map dfs (graph node)))]
                  (swap! memo assoc node count)
                  count)))]
      (dfs start))))

(defn solve-part1 [graph]
  (count-paths graph "you" "out"))

(defn solve-part2 [graph]
  ;; Count paths from svr to out that visit both dac and fft
  ;; Two possible orderings: svr->dac->fft->out or svr->fft->dac->out
  (let [;; Path 1: svr -> ... -> dac -> ... -> fft -> ... -> out
        svr-to-dac (count-paths graph "svr" "dac")
        dac-to-fft (count-paths graph "dac" "fft")
        fft-to-out (count-paths graph "fft" "out")
        path1 (* svr-to-dac dac-to-fft fft-to-out)
        ;; Path 2: svr -> ... -> fft -> ... -> dac -> ... -> out
        svr-to-fft (count-paths graph "svr" "fft")
        fft-to-dac (count-paths graph "fft" "dac")
        dac-to-out (count-paths graph "dac" "out")
        path2 (* svr-to-fft fft-to-dac dac-to-out)]
    (+ path1 path2)))

(defn -main [& _]
  (let [input (parse-input "day11-input.txt")]
    (println "Part 1:" (solve-part1 input))
    (println "Part 2:" (solve-part2 input))))
