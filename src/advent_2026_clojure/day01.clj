(ns advent-2026-clojure.day01
  (:require [abyala.advent-utils-clojure.core :as c]))

(defn solve [take-fn input]
  (->> (c/split-longs input)
       frequencies
       (sort-by second)
       (take-fn 3)
       (map first)
       (c/product)))

(defn part1 [input] (solve take-last input))
(defn part2 [input] (solve take input))
