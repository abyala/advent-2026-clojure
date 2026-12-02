(ns advent-2026-clojure.day02
  (:require [abyala.advent-utils-clojure.core :as c]))

(def start-loc \r)
(def pattern "roygbv")
(def waypoint-indexes (zipmap pattern (range)))

(defn travel [from to]
  (if (= from to)
    (count pattern)
    (mod (- (waypoint-indexes to) (waypoint-indexes from))
         (count pattern))))

(defn longest-path [freqs loc total]
  (let [total' (+ total (* (count pattern) (freqs loc)))
        freqs' (dissoc freqs loc)]
    (if-not (seq freqs')
      total'
      (let [loc' (apply max-key #(travel loc %) (keys freqs'))]
        (recur (update freqs' loc' dec) loc' (+ total' (travel loc loc')))))))

(defn part1 [input]
  (c/sum #(apply travel %)
         (partition 2 1 (str start-loc input))))

(defn part2 [input]
  (longest-path (frequencies input) start-loc 0))
