(ns advent.day9
  (:require [clojure.string :as str]
            [clojure.java.io :as io]))

(defn parse-input [filename]
  (->> (slurp (io/resource filename))
       str/split-lines
       (remove str/blank?)
       (mapv (fn [line]
               (mapv parse-long (str/split line #","))))))

(defn solve-part1 [points]
  (let [n (count points)]
    (reduce max 0
            (for [i (range n)
                  j (range (inc i) n)
                  :let [[x1 y1] (points i)
                        [x2 y2] (points j)
                        area (* (inc (abs (- x2 x1)))
                                (inc (abs (- y2 y1))))]]
              area))))

(defn build-segments [points]
  (let [n (count points)
        vertical (java.util.ArrayList.)
        horizontal (java.util.ArrayList.)
        boundary (java.util.HashSet.)]
    (dotimes [i n]
      (let [[x1 y1] (points i)
            [x2 y2] (points (mod (inc i) n))]
        (if (= x1 x2)
          (let [y-min (min y1 y2) y-max (max y1 y2)]
            (.add vertical (long-array [x1 y-min y-max]))
            (doseq [y (range y-min (inc y-max))]
              (.add boundary (+ (* (long x1) 1000000) (long y)))))
          (let [x-min (min x1 x2) x-max (max x1 x2)]
            (.add horizontal (long-array [y1 x-min x-max]))
            (doseq [x (range x-min (inc x-max))]
              (.add boundary (+ (* (long x) 1000000) (long y1))))))))
    {:vertical (vec (sort-by #(aget ^longs % 0) vertical))
     :horizontal (vec (sort-by #(aget ^longs % 0) horizontal))
     :boundary boundary}))

(defn point-inside? ^Boolean [^long px ^long py vertical-segs]
  (let [n (count vertical-segs)]
    (loop [i 0 crossings 0]
      (if (>= i n)
        (odd? crossings)
        (let [^longs seg (vertical-segs i)
              x (aget seg 0)]
          (if (<= x px)
            (recur (inc i) crossings)
            (let [y-min (aget seg 1)
                  y-max (aget seg 2)]
              (if (and (< y-min py) (< py y-max))
                (recur (inc i) (inc crossings))
                (recur (inc i) crossings)))))))))

(defn point-inside-or-boundary? [^long px ^long py ^java.util.HashSet boundary vertical-segs]
  (or (.contains boundary (+ (* px 1000000) py))
      (point-inside? px py vertical-segs)))

(defn rect-inside? [x-min y-min x-max y-max
                    ^java.util.HashSet boundary vertical-segs horizontal-segs]
  (and (point-inside-or-boundary? x-min y-min boundary vertical-segs)
       (point-inside-or-boundary? x-max y-min boundary vertical-segs)
       (point-inside-or-boundary? x-min y-max boundary vertical-segs)
       (point-inside-or-boundary? x-max y-max boundary vertical-segs)
       ;; Check vertical segments don't cross through rectangle
       (loop [i 0]
         (if (>= i (count vertical-segs))
           true
           (let [^longs seg (vertical-segs i)
                 x (aget seg 0)]
             (cond
               (<= x x-min) (recur (inc i))
               (>= x x-max) true
               :else
               (let [seg-y-min (aget seg 1)
                     seg-y-max (aget seg 2)]
                 (if (or (and (< seg-y-min y-min) (< y-min seg-y-max))
                         (and (< seg-y-min y-max) (< y-max seg-y-max))
                         (and (< y-min seg-y-min) (< seg-y-max y-max)))
                   false
                   (recur (inc i))))))))
       ;; Check horizontal segments don't cross through rectangle
       (loop [i 0]
         (if (>= i (count horizontal-segs))
           true
           (let [^longs seg (horizontal-segs i)
                 y (aget seg 0)]
             (cond
               (<= y y-min) (recur (inc i))
               (>= y y-max) true
               :else
               (let [seg-x-min (aget seg 1)
                     seg-x-max (aget seg 2)]
                 (if (or (and (< seg-x-min x-min) (< x-min seg-x-max))
                         (and (< seg-x-min x-max) (< x-max seg-x-max))
                         (and (< x-min seg-x-min) (< seg-x-max x-max)))
                   false
                   (recur (inc i))))))))))

(defn solve-part2 [points]
  (let [n (count points)
        {:keys [vertical horizontal boundary]} (build-segments points)]
    (loop [i 0 max-area 0]
      (if (>= i n)
        max-area
        (let [[x1 y1] (points i)]
          (recur (inc i)
                 (loop [j (inc i) max-area max-area]
                   (if (>= j n)
                     max-area
                     (let [[x2 y2] (points j)
                           x-min (min x1 x2)
                           x-max (max x1 x2)
                           y-min (min y1 y2)
                           y-max (max y1 y2)]
                       (if (rect-inside? x-min y-min x-max y-max boundary vertical horizontal)
                         (recur (inc j) (max max-area (* (inc (- x-max x-min)) (inc (- y-max y-min)))))
                         (recur (inc j) max-area)))))))))))

(defn -main [& _]
  (let [input (parse-input "day9-input.txt")]
    (println "Part 1:" (solve-part1 input))
    (println "Part 2:" (solve-part2 input))))
