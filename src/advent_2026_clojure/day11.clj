(ns advent-2026-clojure.day11
  (:require [abyala.advent-utils-clojure.core :as c]
            [clojure.string :as str]))

(defn acc-or [acc s]
  (if (= s "acc") acc (parse-long s)))

(defn run-op [acc op v1 v2]
  ((if (= op "+") + -) (acc-or acc v1) (acc-or acc v2)))

(defn valid-instruction? [acc op v]
  (or (not-any? some? [op v])
      ((if (= op "<") < >) acc (parse-long v))))

(defn apply-instruction [acc instruction]
  (let [[_ _ v1 op v2 _ _ if-op if-v] (str/split instruction #" ")]
    (if (valid-instruction? acc if-op if-v)
      (run-op acc op v1 v2)
      acc)))

(defn part1 [input]
  (reduce apply-instruction 2026 (str/split-lines input)))

(defn split-by-predicate [acc op v]
  (let [[low hi] acc
        pivot (and v (parse-long v))
        ranged (fn [a b] (when (<= a b) [a b]))]
    (case op nil {:pass acc}
             ">" {:pass (ranged (max low (inc pivot)) hi) :fail (ranged low (min hi pivot))}
             "<" {:pass (ranged low (min hi (dec pivot))) :fail (ranged (max low pivot) hi)})))

(defn collapse [ranges]
  (reduce (fn [acc [low' hi']]
            (let [[_ hi] (last acc)] (if (and hi (<= low' (inc hi)))
                                       (update-in acc [(dec (count acc)) 1] max hi')
                                       (conj acc [low' hi']))))
          []
          (sort ranges)))

(defn run-op-reversed [acc op v1 v2]
  (cond (= op "+") (- acc (if (= v1 "acc") (parse-long v2) (parse-long v1)))
        (= v1 "acc") (+ acc (parse-long v2))
        :else (- (parse-long v1) acc)))

(defn apply-instruction-reversed [ranges instruction]
  (collapse (mapcat (fn [acc]
                      (let [[_ _ v1 op v2 _ _ if-op if-v] (str/split instruction #" ")
                            undone (vec (sort (map #(run-op-reversed % op v1 v2) acc)))] ; This was reversed
                        (filter seq [(:pass (split-by-predicate undone if-op if-v))
                                     (:fail (split-by-predicate acc if-op if-v))])))
                    ranges)))

(defn part2 [input]
  (c/sum (fn [[low hi]] (inc (- hi low)))
         (reduce apply-instruction-reversed
                 [[2026 2026]]
                 (reverse (str/split-lines input)))))

