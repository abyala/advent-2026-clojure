(ns advent-2026-clojure.day11-test
  (:require [clojure.test :refer :all]
            [advent-2026-clojure.day11 :as d]))

(def test-data (slurp "resources/day11-test.txt"))
(def puzzle-data (slurp "resources/day11-puzzle.txt"))

(deftest part1-test
  (are [expected input] (= expected (d/part1 input))
                        3545 test-data
                        15492093 puzzle-data))

(deftest split-by-predicate-test
  (are [expected-pass expected-fail op v] (= {:pass expected-pass :fail expected-fail} (d/split-by-predicate [0 100] op v))
                                          [0 100] nil "<" "150"
                                          [0 100] nil "<" "101"
                                          [0 99] [100 100] "<" "100"
                                          [0 24] [25 100] "<" "25"
                                          [0 0] [1 100] "<" "1"
                                          nil [0 100] "<" "0"
                                          [0 100] nil ">" "-100"
                                          [0 100] nil ">" "-1"
                                          [1 100] [0 0] ">" "0"
                                          [26 100] [0 25] ">" "25"
                                          [100 100] [0 99] ">" "99"
                                          nil [0 100] ">" "100"
                                          nil [0 100] ">" "150"))

(deftest part2-test
    (are [expected input] (= expected (d/part2 input))
                          40 test-data
                          199818374450364 puzzle-data))
