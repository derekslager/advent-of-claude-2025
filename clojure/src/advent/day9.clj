(ns advent.day9
  (:require [clojure.string :as str]
            [clojure.java.io :as io]))

(defn parse-input [filename]
  (->> (slurp (io/resource filename))
       str/split-lines
       (remove str/blank?)
       (mapv (fn [line]
               (let [[x y] (map parse-long (str/split line #","))]
                 {:x x :y y})))))

(defn solve-part1 [points]
  (let [n (count points)]
    (reduce max 0
            (for [i (range n)
                  j (range (inc i) n)
                  :let [p1 (points i)
                        p2 (points j)
                        area (* (inc (abs (- (:x p2) (:x p1))))
                                (inc (abs (- (:y p2) (:y p1)))))]]
              area))))

(defn build-vertical-segments [points]
  (let [n (count points)]
    (->> (for [i (range n)
               :let [p1 (points i)
                     p2 (points (mod (inc i) n))]
               :when (= (:x p1) (:x p2))]
           [(:x p1) (min (:y p1) (:y p2)) (max (:y p1) (:y p2))])
         (sort-by first)
         vec)))

(defn point-inside? [px py vertical-segments]
  (let [crossings (count
                   (filter (fn [[x y-min y-max]]
                             (and (> x px)
                                  (< y-min py)
                                  (< py y-max)))
                           vertical-segments))]
    (odd? crossings)))

(defn point-on-boundary? [px py points]
  (let [n (count points)]
    (some (fn [i]
            (let [p1 (points i)
                  p2 (points (mod (inc i) n))]
              (if (= (:x p1) (:x p2))
                (and (= px (:x p1))
                     (>= py (min (:y p1) (:y p2)))
                     (<= py (max (:y p1) (:y p2))))
                (and (= py (:y p1))
                     (>= px (min (:x p1) (:x p2)))
                     (<= px (max (:x p1) (:x p2)))))))
          (range n))))

(defn point-inside-or-boundary? [px py points vertical-segments]
  (or (point-on-boundary? px py points)
      (point-inside? px py vertical-segments)))

(defn rect-inside? [x-min y-min x-max y-max points vertical-segments]
  (and (point-inside-or-boundary? x-min y-min points vertical-segments)
       (point-inside-or-boundary? x-max y-min points vertical-segments)
       (point-inside-or-boundary? x-min y-max points vertical-segments)
       (point-inside-or-boundary? x-max y-max points vertical-segments)
       ;; Check vertical segments don't cross through rectangle
       (not-any? (fn [[x seg-y-min seg-y-max]]
                   (and (< x-min x) (< x x-max)
                        (or (and (< seg-y-min y-min) (< y-min seg-y-max))
                            (and (< seg-y-min y-max) (< y-max seg-y-max))
                            (and (< y-min seg-y-min) (< seg-y-max y-max)))))
                 vertical-segments)
       ;; Check horizontal segments don't cross through rectangle
       (let [n (count points)]
         (not-any? (fn [i]
                     (let [p1 (points i)
                           p2 (points (mod (inc i) n))]
                       (when (= (:y p1) (:y p2))
                         (let [seg-x-min (min (:x p1) (:x p2))
                               seg-x-max (max (:x p1) (:x p2))
                               y (:y p1)]
                           (and (< y-min y) (< y y-max)
                                (or (and (< seg-x-min x-min) (< x-min seg-x-max))
                                    (and (< seg-x-min x-max) (< x-max seg-x-max))
                                    (and (< x-min seg-x-min) (< seg-x-max x-max))))))))
                   (range n)))))

(defn solve-part2 [points]
  (let [n (count points)
        vertical-segments (build-vertical-segments points)]
    (reduce max 0
            (for [i (range n)
                  j (range (inc i) n)
                  :let [p1 (points i)
                        p2 (points j)
                        x-min (min (:x p1) (:x p2))
                        x-max (max (:x p1) (:x p2))
                        y-min (min (:y p1) (:y p2))
                        y-max (max (:y p1) (:y p2))]
                  :when (rect-inside? x-min y-min x-max y-max points vertical-segments)]
              (* (inc (- x-max x-min)) (inc (- y-max y-min)))))))

(defn -main [& _]
  (let [input (parse-input "day9-input.txt")]
    (println "Part 1:" (solve-part1 input))
    (println "Part 2:" (solve-part2 input))))
