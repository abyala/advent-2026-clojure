(ns advent-2026-clojure.day04
  (:require [clojure.string :as str]
            [abyala.advent-utils-clojure.core :as c]))

(defn match-instruction [instruction chars]
  (c/only-when (partial every? some?)
               (map (fn [a b] (cond (= a b) a
                                    (= b \?) a
                                    (= a \?) b
                                    :else nil))
                    instruction chars)))

(defn instruction-exists? [barcode len]
  (some? (reduce #(or (match-instruction %1 %2) (reduced nil))
                 (repeat len \?)
                 (partition-all len barcode))))

(defn min-instruction-len [barcode]
  (c/first-when (partial instruction-exists? barcode) (range 1 (inc (count barcode)))))

(defn part1 [input]
  (c/sum min-instruction-len (str/split-lines input)))

(defn part2 [input]
  (min-instruction-len (str/replace input "\n" "")))

