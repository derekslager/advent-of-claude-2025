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
  (let [numbers (atom [])
        operator (atom nil)]
    (doseq [line problem-lines]
      (let [stripped (str/trim line)]
        (cond
          (= stripped "+") (reset! operator :+)
          (= stripped "*") (reset! operator :*)
          (not (str/blank? stripped))
          (let [num-str (apply str (filter #(Character/isDigit %) stripped))]
            (when (seq num-str)
              (swap! numbers conj (parse-long num-str)))))))
    (if (or (empty? @numbers) (nil? @operator))
      0
      (case @operator
        :+ (reduce + @numbers)
        :* (reduce * @numbers)))))

(defn solve-problem-part2 [problem-lines]
  (when (seq problem-lines)
    (let [width (count (first problem-lines))
          num-rows (dec (count problem-lines))
          last-line (str/trim (last problem-lines))
          operator (cond
                     (= last-line "+") :+
                     (= last-line "*") :*
                     :else (some (fn [line]
                                   (some (fn [c]
                                           (cond (= c \+) :+
                                                 (= c \*) :*
                                                 :else nil))
                                         line))
                                 problem-lines))
          numbers (for [col (range (dec width) -1 -1)
                        :let [num-str (apply str
                                             (for [row (range num-rows)
                                                   :let [ch (get (nth problem-lines row) col)]
                                                   :when (and ch (Character/isDigit ch))]
                                               ch))]
                        :when (seq num-str)]
                    (parse-long num-str))]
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
