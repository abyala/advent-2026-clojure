(ns advent-2026-clojure.day02-test
  (:require [clojure.test :refer :all]
            [advent-2026-clojure.day02 :as d]))

(def puzzle-data (slurp "resources/day02-puzzle.txt"))

(deftest part1-test
  (are [expected input] (= expected (d/part1 input))
                        16 "obbvb"
                        11 "roygbv"
                        30 "vbgyor"
                        35 "vvvvvv"
                        3315 puzzle-data))

(deftest part2-test
  (are [expected input] (= expected (d/part2 input))
                        32 "rybryb"
                        33 "vrvbvg"
                        55 "groovyyoyo"
                        103 "roygbvroygbvroygbv"
                        5407 puzzle-data))