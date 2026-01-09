(ns advent.day6
  (:require [clojure.string :as str]
            [clojure.java.io :as io]))

(defn parse-input [filename]
  (->> (slurp (io/resource filename))
       str/split-lines
       (remove str/blank?)))

(defn parse-problems [lines]
  (when (seq lines)
    (let [width (apply max (map count lines))
          padded (mapv #(format (str "%-" width "s") %) lines)]
      (loop [col 0
             problems []]
        (if (>= col width)
          problems
          (let [col (loop [c col]
                      (if (and (< c width)
                               (every? #(= \space (get % c)) padded))
                        (recur (inc c))
                        c))]
            (if (>= col width)
              problems
              (let [start-col col
                    col (loop [c col]
                          (if (and (< c width)
                                   (not (every? #(= \space (get % c)) padded)))
                            (recur (inc c))
                            c))
                    problem-lines (mapv #(subs % start-col col) padded)]
                (recur col (conj problems problem-lines))))))))))

(defn solve-problem-part1 [problem-lines]
  (let [{:keys [numbers operator]}
        (reduce
         (fn [state line]
           (let [^String stripped (str/trim line)]
             (cond
               (= stripped "+") (assoc state :operator :+)
               (= stripped "*") (assoc state :operator :*)
               (not (str/blank? stripped))
               (let [num-str (apply str (filter #(Character/isDigit ^char %) stripped))]
                 (if (seq num-str)
                   (update state :numbers conj (parse-long num-str))
                   state))
               :else state)))
         {:numbers [] :operator nil}
         problem-lines)]
    (if (or (empty? numbers) (nil? operator))
      0
      (case operator
        :+ (reduce + numbers)
        :* (reduce * numbers)))))

(defn solve-problem-part2 [problem-lines]
  (when (seq problem-lines)
    (let [^String first-line (first problem-lines)
          width (.length first-line)
          num-rows (dec (count problem-lines))
          ^String last-line (str/trim (last problem-lines))
          operator (cond
                     (= last-line "+") :+
                     (= last-line "*") :*
                     :else (loop [lines problem-lines]
                             (when (seq lines)
                               (let [^String line (first lines)]
                                 (or (loop [i 0]
                                       (when (< i (.length line))
                                         (let [c (.charAt line i)]
                                           (cond (= c \+) :+
                                                 (= c \*) :*
                                                 :else (recur (inc i))))))
                                     (recur (rest lines)))))))
          lines-vec (vec problem-lines)
          numbers (loop [col (dec width)
                         nums (transient [])]
                    (if (< col 0)
                      (persistent! nums)
                      (let [sb (StringBuilder.)]
                        (loop [row 0]
                          (when (< row num-rows)
                            (let [^String line (nth lines-vec row)
                                  ch (.charAt line col)]
                              (when (Character/isDigit ch)
                                (.append sb ch)))
                            (recur (inc row))))
                        (if (pos? (.length sb))
                          (recur (dec col) (conj! nums (parse-long (.toString sb))))
                          (recur (dec col) nums)))))]
      (if (or (empty? numbers) (nil? operator))
        0
        (case operator
          :+ (reduce + numbers)
          :* (reduce * numbers))))))

(defn solve-part1 [lines]
  (reduce + (map solve-problem-part1 (parse-problems lines))))

(defn solve-part2 [lines]
  (reduce + (map solve-problem-part2 (parse-problems lines))))

(defn -main [& _]
  (let [input (parse-input "day6-input.txt")]
    (println "Part 1:" (solve-part1 input))
    (println "Part 2:" (solve-part2 input))))
