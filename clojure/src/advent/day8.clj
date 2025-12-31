(ns advent.day8
  (:require [clojure.string :as str]
            [clojure.java.io :as io]))

(defn parse-input [filename]
  (->> (slurp (io/resource filename))
       str/split-lines
       (remove str/blank?)
       (mapv (fn [line]
               (let [[x y z] (map parse-long (str/split line #","))]
                 {:x x :y y :z z})))))

(defn dist-sq [p1 p2]
  (let [dx (- (:x p1) (:x p2))
        dy (- (:y p1) (:y p2))
        dz (- (:z p1) (:z p2))]
    (+ (* dx dx) (* dy dy) (* dz dz))))

(defn make-union-find [n]
  {:parent (vec (range n))
   :rank (vec (repeat n 0))
   :size (vec (repeat n 1))})

(defn uf-find [uf x]
  (let [parent (:parent uf)]
    (if (= (parent x) x)
      [uf x]
      (let [[uf' root] (uf-find uf (parent x))]
        [(assoc-in uf' [:parent x] root) root]))))

(defn uf-unite [uf x y]
  (let [[uf px] (uf-find uf x)
        [uf py] (uf-find uf y)]
    (if (= px py)
      [uf false]
      (let [[px py] (if (< (get-in uf [:rank px]) (get-in uf [:rank py]))
                      [py px]
                      [px py])
            new-size (+ (get-in uf [:size px]) (get-in uf [:size py]))
            uf (-> uf
                   (assoc-in [:parent py] px)
                   (assoc-in [:size px] new-size))
            uf (if (= (get-in uf [:rank px]) (get-in uf [:rank py]))
                 (update-in uf [:rank px] inc)
                 uf)]
        [uf true]))))

(defn uf-get-size [uf x]
  (let [[uf root] (uf-find uf x)]
    [(get-in uf [:size root]) uf]))

(defn solve-part1 [points]
  (let [n (count points)
        edges (->> (for [i (range n)
                         j (range (inc i) n)]
                     [(dist-sq (points i) (points j)) i j])
                   (sort-by first))
        [uf _] (reduce
                (fn [[uf connections] [_ i j]]
                  (if (>= connections 1000)
                    (reduced [uf connections])
                    (let [[uf' root-i] (uf-find uf i)
                          [uf'' root-j] (uf-find uf' j)]
                      (if (not= root-i root-j)
                        (let [[uf''' _] (uf-unite uf'' i j)]
                          [uf''' (inc connections)])
                        [uf'' (inc connections)]))))
                [(make-union-find n) 0]
                edges)
        circuit-sizes (->> (range n)
                           (reduce
                            (fn [[sizes uf] i]
                              (let [[size uf'] (uf-get-size uf i)
                                    [uf'' root] (uf-find uf' i)]
                                [(assoc sizes root size) uf'']))
                            [{} uf])
                           first
                           vals
                           (sort >))]
    (cond
      (>= (count circuit-sizes) 3) (* (nth circuit-sizes 0)
                                      (nth circuit-sizes 1)
                                      (nth circuit-sizes 2))
      (= (count circuit-sizes) 2) (* (nth circuit-sizes 0)
                                     (nth circuit-sizes 1))
      (= (count circuit-sizes) 1) (first circuit-sizes)
      :else 0)))

(defn solve-part2 [points]
  (let [n (count points)
        edges (->> (for [i (range n)
                         j (range (inc i) n)]
                     [(dist-sq (points i) (points j)) i j])
                   (sort-by first))
        [_ last-i last-j] (reduce
                           (fn [[uf li lj] [_ i j]]
                             (let [[uf' root-i] (uf-find uf i)
                                   [uf'' root-j] (uf-find uf' j)]
                               (if (not= root-i root-j)
                                 (let [[uf''' _] (uf-unite uf'' i j)
                                       [size _] (uf-get-size uf''' i)]
                                   (if (= size n)
                                     (reduced [uf''' i j])
                                     [uf''' i j]))
                                 [uf'' li lj])))
                           [(make-union-find n) 0 0]
                           edges)]
    (* (:x (points last-i)) (:x (points last-j)))))

(defn -main [& _]
  (let [input (parse-input "day8-input.txt")]
    (println "Part 1:" (solve-part1 input))
    (println "Part 2:" (solve-part2 input))))
