(ns advent.day8
  (:require [clojure.string :as str]
            [clojure.java.io :as io]))

(set! *unchecked-math* :warn-on-boxed)

(defn parse-input [filename]
  (->> (slurp (io/resource filename))
       str/split-lines
       (remove str/blank?)
       (mapv (fn [line]
               (let [[x y z] (map parse-long (str/split line #","))]
                 (long-array [x y z]))))))

(defn dist-sq ^long [^longs p1 ^longs p2]
  (let [dx (- (aget p1 0) (aget p2 0))
        dy (- (aget p1 1) (aget p2 1))
        dz (- (aget p1 2) (aget p2 2))]
    (+ (* dx dx) (* dy dy) (* dz dz))))

(defn uf-find ^long [^ints parent ^long x]
  (loop [x x]
    (let [p (aget parent x)]
      (if (= p x)
        x
        (let [gp (aget parent p)]
          (aset parent x gp)  ;; path compression
          (recur p))))))

(defn uf-unite [^ints parent ^ints rank ^ints size x y]
  (let [px (long (uf-find parent (long x)))
        py (long (uf-find parent (long y)))]
    (if (= px py)
      false
      (let [rx (aget rank px)
            ry (aget rank py)
            [px py] (if (< rx ry) [py px] [px py])]
        (aset parent py (int px))
        (aset size px (int (+ (aget size px) (aget size py))))
        (when (= rx ry)
          (aset rank px (int (inc (aget rank px)))))
        true))))

(defn solve-part1 [points]
  (let [n (int (count points))
        ;; Build edges array for sorting
        edges (java.util.ArrayList.)]
    (dotimes [i n]
      (loop [j (inc i)]
        (when (< j n)
          (.add edges (long-array [(dist-sq (points i) (points j)) i j]))
          (recur (inc j)))))
    (.sort edges (fn [^longs a ^longs b]
                   (Long/compare (aget a 0) (aget b 0))))

    (let [parent (int-array n)
          rank (int-array n)
          size (int-array n)]
      ;; Initialize union-find
      (dotimes [i n]
        (aset parent i i)
        (aset size i 1))

      ;; Process first 1000 connections (unique edges)
      (loop [i 0 connections 0]
        (when (and (< i (.size edges)) (< connections 1000))
          (let [^longs edge (.get edges i)
                ei (aget edge 1)
                ej (aget edge 2)
                root-i (uf-find parent ei)
                root-j (uf-find parent ej)]
            (if (not= root-i root-j)
              (do (uf-unite parent rank size ei ej)
                  (recur (inc i) (inc connections)))
              (recur (inc i) (inc connections))))))

      ;; Get component sizes
      (let [roots (java.util.HashMap.)]
        (dotimes [i n]
          (let [root (uf-find parent i)]
            (.put roots root (aget size root))))
        (let [sizes (sort > (vals roots))]
          (cond
            (>= (count sizes) 3) (* (long (nth sizes 0))
                                    (long (nth sizes 1))
                                    (long (nth sizes 2)))
            (= (count sizes) 2) (* (long (nth sizes 0))
                                   (long (nth sizes 1)))
            (= (count sizes) 1) (long (first sizes))
            :else 0))))))

(defn solve-part2 [points]
  (let [n (int (count points))
        ;; Build edges array for sorting
        edges (java.util.ArrayList.)]
    (dotimes [i n]
      (loop [j (inc i)]
        (when (< j n)
          (.add edges (long-array [(dist-sq (points i) (points j)) i j]))
          (recur (inc j)))))
    (.sort edges (fn [^longs a ^longs b]
                   (Long/compare (aget a 0) (aget b 0))))

    (let [parent (int-array n)
          rank (int-array n)
          size (int-array n)]
      ;; Initialize union-find
      (dotimes [i n]
        (aset parent i i)
        (aset size i 1))

      ;; Find last edge that connects all components
      (loop [i 0 last-i 0 last-j 0]
        (if (>= i (.size edges))
          (* (aget ^longs (points last-i) 0)
             (aget ^longs (points last-j) 0))
          (let [^longs edge (.get edges i)
                ei (aget edge 1)
                ej (aget edge 2)
                root-i (uf-find parent ei)
                root-j (uf-find parent ej)]
            (if (not= root-i root-j)
              (do (uf-unite parent rank size ei ej)
                  (let [new-size (aget size (uf-find parent ei))]
                    (if (= new-size n)
                      (* (aget ^longs (points ei) 0)
                         (aget ^longs (points ej) 0))
                      (recur (inc i) (int ei) (int ej)))))
              (recur (inc i) last-i last-j))))))))

(defn -main [& _]
  (let [input (parse-input "day8-input.txt")]
    (println "Part 1:" (solve-part1 input))
    (println "Part 2:" (solve-part2 input))))
