(ns advent-2026-clojure.day01
  (:require [abyala.advent-utils-clojure.core :as c]))

(defn sort-by-frequency [coll]
  (->> coll frequencies (sort-by second) (map first)))

(defn solve [take-fn input]
  (->> (c/split-longs input)
       sort-by-frequency
       (take-fn 3)
       c/product))

(defn part1 [input] (solve take-last input))
(defn part2 [input] (solve take input))
