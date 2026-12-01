(ns advent-2026-clojure.day01-test
  (:require [clojure.test :refer :all]
            [advent-2026-clojure.day01 :as d]))

(def test-data (slurp "resources/day01-test.txt"))
(def puzzle-data (slurp "resources/day01-puzzle.txt"))

(deftest part1-test
  (are [expected input] (= expected (d/part1 input))
                        186276 test-data
                        208811148 puzzle-data))

(deftest part2-test
  (are [expected input] (= expected (d/part2 input))
                        193050 test-data
                        36672000 puzzle-data))