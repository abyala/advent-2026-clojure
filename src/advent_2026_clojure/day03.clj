(ns advent-2026-clojure.day03
  (:require [abyala.advent-utils-clojure.core :as c]
            [abyala.advent-utils-clojure.point :as p]))

(defn parse-trees [input]
  (set (keep (fn [[c v]] (when (= v \#) c))
             (p/parse-to-char-coords input))))

(defn normal-square-filter [[x y] [x' y'] trees]
  (and (= (- x' x) (- y' y))
       (trees [x y'])
       (trees [x' y])))

(defn skewed-square-filter [[x y] [x' y'] trees]
  (and (trees [(- x (- y' y)) (+ y (- x' x))])
       (trees [(- x' (- y' y)) (+ y' (- x' x))])))

(defn count-trees [f trees]
  (c/sum (fn [[x y :as tree]] (c/count-when (fn [[x' y' :as tree']] (and (< x x')
                                                                     (< y y')
                                                                     (f tree tree' trees)))
                                        trees))
           trees))

(defn solve [filters input]
  (let [trees (parse-trees input)]
    (c/sum #(count-trees % trees) filters)))

(defn part1 [input] (solve [normal-square-filter] input))
(defn part2 [input] (solve [normal-square-filter skewed-square-filter] input))
