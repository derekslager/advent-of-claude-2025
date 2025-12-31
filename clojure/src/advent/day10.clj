(ns advent.day10
  (:require [clojure.string :as str]
            [clojure.java.io :as io]))

(defn parse-input [filename]
  (->> (slurp (io/resource filename))
       str/split-lines
       (remove str/blank?)
       (mapv (fn [line]
               (let [lights-match (re-find #"\[([.#]+)\]" line)
                     lights (mapv #(if (= % \#) 1 0) (second lights-match))
                     buttons (->> (re-seq #"\(([0-9,]+)\)" line)
                                  (mapv (fn [[_ nums]]
                                          (mapv parse-long (str/split nums #",")))))
                     jolt-match (re-find #"\{([0-9,]+)\}" line)
                     joltage (mapv parse-long (str/split (second jolt-match) #","))]
                 {:lights lights :buttons buttons :joltage joltage})))))

(defn gcd [a b]
  (let [a (abs a) b (abs b)]
    (if (zero? b) a (recur b (mod a b)))))

(defn solve-gf2 [target buttons]
  (let [n-lights (count target)
        n-buttons (count buttons)]
    (if (zero? n-buttons)
      (if (every? zero? target) 0 -1)
      (let [;; Build augmented matrix [A | target]
            matrix (atom
                    (vec (for [light (range n-lights)]
                           (vec (concat
                                 (for [btn buttons]
                                   (if (some #(= % light) btn) 1 0))
                                 [(.intValue ^Long (target light))])))))
            pivot-cols (atom [])
            pivot-row (atom 0)]
        ;; Gaussian elimination over GF(2)
        (doseq [col (range n-buttons)
                :while (< @pivot-row n-lights)]
          (let [found (first (filter #(= 1 (get-in @matrix [% col]))
                                     (range @pivot-row n-lights)))]
            (when found
              ;; Swap rows
              (let [temp (get @matrix @pivot-row)]
                (swap! matrix assoc @pivot-row (get @matrix found))
                (swap! matrix assoc found temp))
              (swap! pivot-cols conj col)
              ;; Eliminate
              (doseq [row (range n-lights)
                      :when (and (not= row @pivot-row)
                                 (= 1 (get-in @matrix [row col])))]
                (swap! matrix update row
                       (fn [r]
                         (mapv bit-xor r (get @matrix @pivot-row)))))
              (swap! pivot-row inc))))
        ;; Check for inconsistency
        (if (some (fn [row]
                    (and (every? zero? (take n-buttons (get @matrix row)))
                         (= 1 (get-in @matrix [row n-buttons]))))
                  (range n-lights))
          -1
          ;; Find free variables and enumerate
          (let [pivot-set (set @pivot-cols)
                free-cols (vec (remove pivot-set (range n-buttons)))
                final-matrix @matrix
                final-pivot-cols @pivot-cols]
            (reduce
             min
             Integer/MAX_VALUE
             (for [mask (range (bit-shift-left 1 (count free-cols)))]
               (let [solution (atom (vec (repeat n-buttons 0)))]
                 ;; Set free variables
                 (doseq [i (range (count free-cols))]
                   (swap! solution assoc (free-cols i) (bit-and (bit-shift-right mask i) 1)))
                 ;; Back substitute
                 (doseq [i (reverse (range (count final-pivot-cols)))]
                   (let [col (final-pivot-cols i)
                         val (reduce bit-xor
                                     (get-in final-matrix [i n-buttons])
                                     (for [c (range (inc col) n-buttons)]
                                       (* (get-in final-matrix [i c]) (@solution c))))]
                     (swap! solution assoc col val)))
                 (reduce + @solution))))))))))

(defn solve-integer-system [target buttons]
  (let [n-counters (count target)
        n-buttons (count buttons)]
    (cond
      (zero? n-buttons)
      (if (every? zero? target) 0 -1)

      (every? zero? target)
      0

      :else
      (let [;; Build augmented matrix [A | target]
            augmented (atom
                       (vec (for [counter (range n-counters)]
                              (vec (concat
                                    (for [btn buttons]
                                      (if (some #(= % counter) btn) 1 0))
                                    [(target counter)])))))
            pivot-cols (atom [])
            pivot-row (atom 0)]
        ;; Gaussian elimination with integer arithmetic
        (doseq [col (range n-buttons)
                :while (< @pivot-row n-counters)]
          (let [found (first (filter #(not= 0 (get-in @augmented [% col]))
                                     (range @pivot-row n-counters)))]
            (when found
              ;; Swap rows
              (let [temp (get @augmented @pivot-row)]
                (swap! augmented assoc @pivot-row (get @augmented found))
                (swap! augmented assoc found temp))
              (swap! pivot-cols conj col)
              ;; Eliminate
              (doseq [row (range n-counters)
                      :when (and (not= row @pivot-row)
                                 (not= 0 (get-in @augmented [row col])))]
                (let [a (get-in @augmented [@pivot-row col])
                      b (get-in @augmented [row col])]
                  (swap! augmented update row
                         (fn [r]
                           (let [new-row (mapv (fn [i]
                                                 (- (* (r i) a)
                                                    (* (get-in @augmented [@pivot-row i]) b)))
                                               (range (inc n-buttons)))
                                 g (reduce gcd 0 new-row)]
                             (if (> g 1)
                               (mapv #(quot % g) new-row)
                               new-row))))))
              (swap! pivot-row inc))))

        ;; Check for inconsistency
        (if (some (fn [row]
                    (and (every? zero? (take n-buttons (get @augmented row)))
                         (not= 0 (get-in @augmented [row n-buttons]))))
                  (range n-counters))
          -1
          (let [pivot-set (set @pivot-cols)
                free-cols (vec (remove pivot-set (range n-buttons)))
                final-aug @augmented
                final-pivot-cols @pivot-cols
                max-free (+ 10 (apply max target))]
            (if (<= (count free-cols) 4)
              ;; Enumerate free variables
              (let [best (atom Long/MAX_VALUE)]
                (letfn [(try-free [idx free-vals current-sum]
                          (when (< current-sum @best)
                            (if (= idx (count free-cols))
                              (let [solution (atom (vec (repeat n-buttons 0)))]
                                ;; Set free variables
                                (doseq [i (range (count free-cols))]
                                  (swap! solution assoc (free-cols i) (free-vals i)))
                                ;; Back substitute
                                (let [valid (atom true)]
                                  (doseq [i (reverse (range (count final-pivot-cols)))
                                          :while @valid]
                                    (let [col (final-pivot-cols i)
                                          rhs (- (get-in final-aug [i n-buttons])
                                                 (reduce + (for [c (range (inc col) n-buttons)]
                                                             (* (get-in final-aug [i c]) (@solution c)))))
                                          pivot (get-in final-aug [i col])]
                                      (if (or (not= 0 (mod rhs pivot))
                                              (< (quot rhs pivot) 0))
                                        (reset! valid false)
                                        (swap! solution assoc col (quot rhs pivot)))))
                                  (when @valid
                                    (swap! best min (reduce + @solution)))))
                              (doseq [v (range (inc max-free))
                                      :while (< (+ v current-sum) @best)]
                                (try-free (inc idx) (assoc free-vals idx v) (+ current-sum v))))))]
                  (try-free 0 (vec (repeat (count free-cols) 0)) 0))
                (if (= @best Long/MAX_VALUE) -1 @best))
              (if (empty? free-cols)
                ;; Unique solution
                (let [solution (atom (vec (repeat n-buttons 0)))
                      valid (atom true)]
                  (doseq [i (reverse (range (count final-pivot-cols)))
                          :while @valid]
                    (let [col (final-pivot-cols i)
                          rhs (- (get-in final-aug [i n-buttons])
                                 (reduce + (for [c (range (inc col) n-buttons)]
                                             (* (get-in final-aug [i c]) (@solution c)))))
                          pivot (get-in final-aug [i col])]
                      (if (or (not= 0 (mod rhs pivot))
                              (< (quot rhs pivot) 0))
                        (reset! valid false)
                        (swap! solution assoc col (quot rhs pivot)))))
                  (if @valid (reduce + @solution) -1))
                ;; Random search for many free variables
                (let [best (atom Long/MAX_VALUE)]
                  (doseq [attempt (range 10000)
                          :while (= @best Long/MAX_VALUE)]
                    (let [free-vals (vec (for [i (range (count free-cols))]
                                           (mod (* attempt (inc i) 17) 50)))
                          solution (atom (vec (repeat n-buttons 0)))]
                      (doseq [i (range (count free-cols))]
                        (swap! solution assoc (free-cols i) (free-vals i)))
                      (let [valid (atom true)]
                        (doseq [i (reverse (range (count final-pivot-cols)))
                                :while @valid]
                          (let [col (final-pivot-cols i)
                                rhs (- (get-in final-aug [i n-buttons])
                                       (reduce + (for [c (range (inc col) n-buttons)]
                                                   (* (get-in final-aug [i c]) (@solution c)))))
                                pivot (get-in final-aug [i col])]
                            (if (or (not= 0 (mod rhs pivot))
                                    (< (quot rhs pivot) 0))
                              (reset! valid false)
                              (swap! solution assoc col (quot rhs pivot)))))
                        (when @valid
                          (swap! best min (reduce + @solution))))))
                  (if (= @best Long/MAX_VALUE) -1 @best))))))))))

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
