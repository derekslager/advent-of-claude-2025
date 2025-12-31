(ns advent.day10
  (:require [clojure.string :as str]
            [clojure.java.io :as io]))

(set! *unchecked-math* :warn-on-boxed)

(defn parse-input [filename]
  (->> (slurp (io/resource filename))
       str/split-lines
       (remove str/blank?)
       (mapv (fn [line]
               (let [lights-match (re-find #"\[([.#]+)\]" line)
                     lights (int-array (map #(if (= % \#) 1 0) (second lights-match)))
                     buttons (->> (re-seq #"\(([0-9,]+)\)" line)
                                  (mapv (fn [[_ nums]]
                                          (int-array (map parse-long (str/split nums #","))))))
                     jolt-match (re-find #"\{([0-9,]+)\}" line)
                     joltage (int-array (map parse-long (str/split (second jolt-match) #",")))]
                 {:lights lights :buttons buttons :joltage joltage})))))

(defn gcd ^long [^long a ^long b]
  (let [a (long (Math/abs a)) b (long (Math/abs b))]
    (if (zero? b) a (recur b (rem a b)))))

(defn btn-affects? [^ints btn ^long light]
  (let [n (alength btn)]
    (loop [i 0]
      (if (>= i n)
        false
        (if (= (aget btn i) light)
          true
          (recur (inc i)))))))

(defn solve-gf2 [^ints target buttons]
  (let [n-lights (long (alength target))
        n-buttons (long (count buttons))]
    (if (zero? n-buttons)
      (if (loop [i 0]
            (if (>= i n-lights) true
                (if (zero? (aget target i)) (recur (inc i)) false)))
        0 -1)
      (let [;; Build augmented matrix as 2D int array
            matrix (make-array Integer/TYPE n-lights (inc n-buttons))]
        ;; Initialize matrix
        (dotimes [light n-lights]
          (let [row ^ints (aget ^"[[I" matrix light)]
            (dotimes [b n-buttons]
              (aset row b (if (btn-affects? (buttons b) light) (int 1) (int 0))))
            (aset row n-buttons (aget target light))))

        (let [pivot-cols (java.util.ArrayList.)
              pivot-row (volatile! 0)]
          ;; Gaussian elimination over GF(2)
          (dotimes [col n-buttons]
            (when (< @pivot-row n-lights)
              (let [pr @pivot-row
                    found (loop [r pr]
                            (if (>= r n-lights) -1
                                (if (= 1 (aget ^ints (aget ^"[[I" matrix r) col))
                                  r (recur (inc r)))))]
                (when (>= found 0)
                  ;; Swap rows
                  (let [temp (aget ^"[[I" matrix pr)]
                    (aset ^"[[I" matrix pr (aget ^"[[I" matrix found))
                    (aset ^"[[I" matrix found temp))
                  (.add pivot-cols (Integer. (int col)))
                  ;; Eliminate
                  (let [pivot-r ^ints (aget ^"[[I" matrix pr)]
                    (dotimes [row n-lights]
                      (when (and (not= row pr) (= 1 (aget ^ints (aget ^"[[I" matrix row) col)))
                        (let [target-row ^ints (aget ^"[[I" matrix row)]
                          (dotimes [c (inc n-buttons)]
                            (aset target-row c (int (bit-xor (aget target-row c) (aget pivot-r c)))))))))
                  (vreset! pivot-row (inc pr))))))

          ;; Check for inconsistency
          (let [inconsistent (loop [row 0]
                               (if (>= row n-lights) false
                                   (let [r ^ints (aget ^"[[I" matrix row)
                                         all-zero (loop [c 0]
                                                    (if (>= c n-buttons) true
                                                        (if (zero? (aget r c)) (recur (inc c)) false)))]
                                     (if (and all-zero (= 1 (aget r n-buttons)))
                                       true (recur (inc row))))))]
            (if inconsistent
              -1
              ;; Find free variables and enumerate
              (let [n-pivots (.size pivot-cols)
                    pivot-set (loop [i 0 s #{}]
                                (if (>= i n-pivots) s
                                    (recur (inc i) (conj s (.intValue ^Integer (.get pivot-cols i))))))
                    free-cols (int-array (for [c (range n-buttons) :when (not (pivot-set c))] c))
                    n-free (alength free-cols)
                    pivot-arr (int-array n-pivots)]
                (dotimes [i n-pivots]
                  (aset pivot-arr i (.intValue ^Integer (.get pivot-cols i))))
                (loop [mask 0 min-presses (long Integer/MAX_VALUE)]
                  (if (>= mask (bit-shift-left 1 n-free))
                    min-presses
                    (let [solution (int-array n-buttons)]
                      ;; Set free variables
                      (dotimes [i n-free]
                        (aset solution (aget free-cols i) (int (bit-and (bit-shift-right mask i) 1))))
                      ;; Back substitute
                      (loop [i (dec n-pivots)]
                        (when (>= i 0)
                          (let [col (aget pivot-arr i)
                                row ^ints (aget ^"[[I" matrix i)
                                val (loop [c (inc col) v (long (aget row n-buttons))]
                                      (if (>= c n-buttons) v
                                          (recur (inc c) (bit-xor v (* (aget row c) (aget solution c))))))]
                            (aset solution col (int val))
                            (recur (dec i)))))
                      ;; Sum
                      (let [s (loop [i 0 sum 0]
                                (if (>= i n-buttons) sum
                                    (recur (inc i) (+ sum (aget solution i)))))]
                        (recur (inc mask) (min min-presses s))))))))))))))

(defn solve-integer-system [^ints target buttons]
  (let [n-counters (long (alength target))
        n-buttons (long (count buttons))]
    (cond
      (zero? n-buttons)
      (if (loop [i 0]
            (if (>= i n-counters) true
                (if (zero? (aget target i)) (recur (inc i)) false)))
        0 -1)

      (loop [i 0]
        (if (>= i n-counters) true
            (if (zero? (aget target i)) (recur (inc i)) false)))
      0

      :else
      (let [;; Build augmented matrix as 2D long array for integer arithmetic
            matrix (make-array Long/TYPE n-counters (inc n-buttons))]
        ;; Initialize matrix
        (dotimes [counter n-counters]
          (let [row ^longs (aget ^"[[J" matrix counter)]
            (dotimes [b n-buttons]
              (aset row b (if (btn-affects? (buttons b) counter) 1 0)))
            (aset row n-buttons (long (aget target counter)))))

        (let [pivot-cols (java.util.ArrayList.)
              pivot-row (volatile! 0)]
          ;; Gaussian elimination with integer arithmetic
          (dotimes [col n-buttons]
            (when (< @pivot-row n-counters)
              (let [pr @pivot-row
                    found (loop [r pr]
                            (if (>= r n-counters) -1
                                (if (not= 0 (aget ^longs (aget ^"[[J" matrix r) col))
                                  r (recur (inc r)))))]
                (when (>= found 0)
                  ;; Swap rows
                  (let [temp (aget ^"[[J" matrix pr)]
                    (aset ^"[[J" matrix pr (aget ^"[[J" matrix found))
                    (aset ^"[[J" matrix found temp))
                  (.add pivot-cols (Integer. (int col)))
                  ;; Eliminate
                  (let [pivot-r ^longs (aget ^"[[J" matrix pr)
                        a (aget pivot-r col)]
                    (dotimes [row n-counters]
                      (when (and (not= row pr) (not= 0 (aget ^longs (aget ^"[[J" matrix row) col)))
                        (let [target-row ^longs (aget ^"[[J" matrix row)
                              b (aget target-row col)]
                          ;; row = row * a - pivot_row * b
                          (dotimes [c (inc n-buttons)]
                            (aset target-row c (- (* (aget target-row c) a)
                                                  (* (aget pivot-r c) b))))
                          ;; Reduce by GCD
                          (let [g (loop [c 0 g 0]
                                    (if (>= c (inc n-buttons)) g
                                        (recur (inc c) (gcd g (aget target-row c)))))]
                            (when (> g 1)
                              (dotimes [c (inc n-buttons)]
                                (aset target-row c (quot (aget target-row c) g)))))))))
                  (vreset! pivot-row (inc pr))))))

          ;; Check for inconsistency
          (let [inconsistent (loop [row 0]
                               (if (>= row n-counters) false
                                   (let [r ^longs (aget ^"[[J" matrix row)
                                         all-zero (loop [c 0]
                                                    (if (>= c n-buttons) true
                                                        (if (zero? (aget r c)) (recur (inc c)) false)))]
                                     (if (and all-zero (not= 0 (aget r n-buttons)))
                                       true (recur (inc row))))))]
            (if inconsistent
              -1
              (let [n-pivots (.size pivot-cols)
                    pivot-set (loop [i 0 s #{}]
                                (if (>= i n-pivots) s
                                    (recur (inc i) (conj s (.intValue ^Integer (.get pivot-cols i))))))
                    free-cols (int-array (for [c (range n-buttons) :when (not (pivot-set c))] c))
                    n-free (alength free-cols)
                    pivot-arr (int-array n-pivots)
                    max-free (+ 10 (loop [i 0 mx 0]
                                     (if (>= i n-counters) mx
                                         (recur (inc i) (max mx (aget target i))))))]
                (dotimes [i n-pivots]
                  (aset pivot-arr i (.intValue ^Integer (.get pivot-cols i))))

                (if (<= n-free 4)
                  ;; Enumerate free variables
                  (let [best (volatile! Long/MAX_VALUE)]
                    (letfn [(try-free [^long idx free-vals ^long current-sum]
                              (when (< current-sum @best)
                                (if (= idx n-free)
                                  (let [solution (long-array n-buttons)
                                        valid (volatile! true)]
                                    ;; Set free variables
                                    (dotimes [i n-free]
                                      (aset solution (aget free-cols i) (aget ^longs free-vals i)))
                                    ;; Back substitute
                                    (loop [i (dec n-pivots)]
                                      (when (and (>= i 0) @valid)
                                        (let [col (aget pivot-arr i)
                                              row ^longs (aget ^"[[J" matrix i)
                                              rhs (loop [c (inc col) v (aget row n-buttons)]
                                                    (if (>= c n-buttons) v
                                                        (recur (inc c) (- v (* (aget row c) (aget solution c))))))
                                              pivot (aget row col)]
                                          (if (or (not= 0 (mod rhs pivot))
                                                  (< (quot rhs pivot) 0))
                                            (vreset! valid false)
                                            (aset solution col (quot rhs pivot))))
                                        (recur (dec i))))
                                    (when @valid
                                      (let [total (loop [i 0 s 0]
                                                    (if (>= i n-buttons) s
                                                        (recur (inc i) (+ s (aget solution i)))))]
                                        (vswap! best min total))))
                                  (loop [v 0]
                                    (when (< (+ v current-sum) @best)
                                      (when (<= v max-free)
                                        (aset ^longs free-vals idx v)
                                        (try-free (inc idx) free-vals (+ current-sum v))
                                        (recur (inc v))))))))]
                      (try-free 0 (long-array n-free) 0))
                    (if (= @best Long/MAX_VALUE) -1 @best))

                  (if (zero? n-free)
                    ;; Unique solution
                    (let [solution (long-array n-buttons)
                          valid (volatile! true)]
                      (loop [i (dec n-pivots)]
                        (when (and (>= i 0) @valid)
                          (let [col (aget pivot-arr i)
                                row ^longs (aget ^"[[J" matrix i)
                                rhs (loop [c (inc col) v (aget row n-buttons)]
                                      (if (>= c n-buttons) v
                                          (recur (inc c) (- v (* (aget row c) (aget solution c))))))
                                pivot (aget row col)]
                            (if (or (not= 0 (mod rhs pivot))
                                    (< (quot rhs pivot) 0))
                              (vreset! valid false)
                              (aset solution col (quot rhs pivot))))
                          (recur (dec i))))
                      (if @valid
                        (loop [i 0 s 0]
                          (if (>= i n-buttons) s
                              (recur (inc i) (+ s (aget solution i)))))
                        -1))

                    ;; Random search for many free variables
                    (let [best (volatile! Long/MAX_VALUE)
                          rng (java.util.Random.)]
                      (loop [attempt 0]
                        (when (and (< attempt 10000) (= @best Long/MAX_VALUE))
                          (let [solution (long-array n-buttons)]
                            ;; Set free variables randomly
                            (dotimes [i n-free]
                              (aset solution (aget free-cols i) (mod (* attempt (inc i) 17) 50)))
                            (let [valid (volatile! true)]
                              (loop [i (dec n-pivots)]
                                (when (and (>= i 0) @valid)
                                  (let [col (aget pivot-arr i)
                                        row ^longs (aget ^"[[J" matrix i)
                                        rhs (loop [c (inc col) v (aget row n-buttons)]
                                              (if (>= c n-buttons) v
                                                  (recur (inc c) (- v (* (aget row c) (aget solution c))))))
                                        pivot (aget row col)]
                                    (if (or (not= 0 (mod rhs pivot))
                                            (< (quot rhs pivot) 0))
                                      (vreset! valid false)
                                      (aset solution col (quot rhs pivot))))
                                  (recur (dec i))))
                              (when @valid
                                (let [total (loop [i 0 s 0]
                                              (if (>= i n-buttons) s
                                                  (recur (inc i) (+ s (aget solution i)))))]
                                  (vswap! best min total)))))
                          (recur (inc attempt))))
                      (if (= @best Long/MAX_VALUE) -1 @best))))))))))))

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
