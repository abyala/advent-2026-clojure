(ns advent-2026-clojure.day05-test
  (:require [clojure.test :refer :all]
            [advent-2026-clojure.day05 :as d]))

(def test-data "[9] [*9] [/2] [1->9] [oct] [bksp]")
(def puzzle-data (slurp "resources/day05-puzzle.txt"))

(deftest part1-test
  (are [expected input] (= expected (d/part1 input))
                        4268 test-data
                        22743 puzzle-data))

(deftest part2-test
  (are [expected input] (= expected (d/part2 input))
                        35332647 test-data
                        42939414 puzzle-data))
