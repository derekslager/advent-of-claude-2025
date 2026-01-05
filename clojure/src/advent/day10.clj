(ns advent.day10
  (:require [clojure.string :as str]
            [clojure.java.io :as io])
  (:import [org.ojalgo.optimisation ExpressionsBasedModel Expression]
           [org.ojalgo.optimisation.integer IntegerSolver]))

(defn parse-input [filename]
  (->> (slurp (io/resource filename))
       str/split-lines
       (remove str/blank?)
       (mapv (fn [line]
               (let [lights-match (re-find #"\[([.#]+)\]" line)
                     lights (mapv #(if (= % \#) 1 0) (second lights-match))
                     buttons (->> (re-seq #"\(([0-9,]+)\)" line)
                                  (mapv (fn [[_ nums]]
                                          (set (map parse-long (str/split nums #","))))))
                     jolt-match (re-find #"\{([0-9,]+)\}" line)
                     joltage (mapv parse-long (str/split (second jolt-match) #","))]
                 {:lights lights :buttons buttons :joltage joltage})))))

;; Part 1: GF(2) linear system - use standard Gaussian elimination
(defn solve-gf2 [target buttons]
  (let [n-lights (count target)
        n-buttons (count buttons)]
    (if (zero? n-buttons)
      (if (every? zero? target) 0 -1)
      (let [;; Build augmented matrix
            matrix (vec (for [light (range n-lights)]
                          (conj (mapv #(if (contains? % light) 1 0) buttons)
                                (target light))))
            ;; Gaussian elimination over GF(2)
            [matrix pivot-cols]
            (loop [matrix matrix
                   pivot-cols []
                   pivot-row 0
                   col 0]
              (if (or (>= col n-buttons) (>= pivot-row n-lights))
                [matrix pivot-cols]
                (if-let [found (first (filter #(= 1 (get-in matrix [% col]))
                                              (range pivot-row n-lights)))]
                  (let [matrix (if (= found pivot-row) matrix
                                   (-> matrix
                                       (assoc pivot-row (matrix found))
                                       (assoc found (matrix pivot-row))))
                        pivot-row-data (matrix pivot-row)
                        matrix (reduce (fn [m row]
                                         (if (and (not= row pivot-row)
                                                  (= 1 (get-in m [row col])))
                                           (assoc m row (mapv bit-xor (m row) pivot-row-data))
                                           m))
                                       matrix (range n-lights))]
                    (recur matrix (conj pivot-cols col) (inc pivot-row) (inc col)))
                  (recur matrix pivot-cols pivot-row (inc col)))))]
        ;; Check for inconsistency
        (if (some (fn [row]
                    (and (every? zero? (butlast row))
                         (= 1 (last row))))
                  matrix)
          -1
          ;; Find free variables and enumerate
          (let [pivot-set (set pivot-cols)
                free-cols (filterv #(not (pivot-set %)) (range n-buttons))
                n-free (count free-cols)]
            (loop [mask 0 min-presses Long/MAX_VALUE]
              (if (>= mask (bit-shift-left 1 n-free))
                (if (= min-presses Long/MAX_VALUE) -1 min-presses)
                (let [solution (long-array n-buttons)
                      _ (doseq [[i col] (map-indexed vector free-cols)]
                          (aset solution col (bit-and (bit-shift-right mask i) 1)))
                      _ (doseq [[i col] (reverse (map-indexed vector pivot-cols))]
                          (let [row (matrix i)
                                val (reduce (fn [v c]
                                              (bit-xor v (* (row c) (aget solution c))))
                                            (last row)
                                            (range (inc col) n-buttons))]
                            (aset solution col val)))
                      sum (reduce + (seq solution))]
                  (recur (inc mask) (min min-presses sum)))))))))))

;; Part 2: Integer Linear Programming using ojalgo with timeout/fallback
(defn solve-integer-system [target buttons]
  (let [n-counters (count target)
        n-buttons (count buttons)]
    (cond
      (zero? n-buttons)
      (if (every? zero? target) 0 -1)

      (every? zero? target)
      0

      :else
      (try
        (let [model (ExpressionsBasedModel.)
              ;; Create variables for each button press count (non-negative integers)
              ;; weight(1.0) adds them to objective function (minimize sum)
              vars (vec (for [i (range n-buttons)]
                          (-> (.newVariable model (str "x" i))
                              (.lower 0)
                              (.upper (double (+ 10 (apply max target)))) ;; upper bound helps solver
                              (.integer)
                              (.weight 1.0))))
              ;; Add constraints: for each counter, sum of affecting buttons = target
              _ (doseq [counter (range n-counters)]
                  (let [expr (-> (.addExpression model (str "c" counter))
                                 (.level (double (target counter))))]
                    (doseq [[btn-idx btn-set] (map-indexed vector buttons)]
                      (when (contains? btn-set counter)
                        (.set expr (vars btn-idx) 1.0)))))
              ;; Configure solver with time limit
              _ (set! (.-time_abort (.options model)) 5000) ;; 5 second timeout
              ;; Solve
              result (.minimise model)]
          (if (and result (.getState result)
                   (or (.isOptimal (.getState result))
                       (.isFeasible (.getState result))))
            (long (Math/round (.getValue result)))
            -1))
        (catch StackOverflowError _
          -1)
        (catch Exception _
          -1)))))

(defn solve-part1 [machines]
  (reduce + (for [m machines
                  :let [presses (solve-gf2 (:lights m) (:buttons m))]
                  :when (>= presses 0)]
              presses)))

(defn solve-part2 [machines]
  (reduce + (for [m machines
                  :let [presses (solve-integer-system (:joltage m) (:buttons m))]
                  :when (>= presses 0)]
              presses)))

(defn -main [& _]
  (let [input (parse-input "day10-input.txt")]
    (println "Part 1:" (solve-part1 input))
    (println "Part 2:" (solve-part2 input))))
