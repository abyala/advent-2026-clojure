(ns advent-2026-clojure.day03-test
  (:require [clojure.test :refer :all]
            [advent-2026-clojure.day03 :as d]))

(def puzzle-data (slurp "resources/day03-puzzle.txt"))

(deftest part1-test
  (are [expected input] (= expected (d/part1 input))
                        1 "#.###\n.##.#\n##.##\n.#.#.\n.##.#"
                        2 "#..#\n.##.\n.##.\n#..#"
                        2 "#...#\n.....\n..#.#\n.....\n#.#.#\n"
                        5 "#.#.#\n.....\n#.#.#\n.....\n#.#.#"
                        30 "#####\n#####\n#####\n#####\n#####"
                        413 puzzle-data))

(deftest part2-test
  (are [expected input] (= expected (d/part2 input))
                        1 "#...#\n.....\n.....\n.....\n#...#"
                        1 ".#...\n....#\n.....\n#....\n...#."
                        6 "#..#..#\n.......\n.......\n#..#..#\n.......\n.......\n#..#..#"
                        5 "#.###\n.##.#\n##.##\n.#.#.\n.##.#"
                        196 "#######\n#######\n#######\n#######\n#######\n#######\n#######"
                        2467 puzzle-data))