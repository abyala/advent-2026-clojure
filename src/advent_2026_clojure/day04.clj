(ns advent-2026-clojure.day04
  (:require [clojure.string :as str]
            [abyala.advent-utils-clojure.core :as c]))

(defn instruction-exists? [barcode len]
  (some? (reduce (fn [m p] (let [c (get barcode p)
                                 idx (rem p len)]
                             (cond (= c \?) m
                                   (not= (get m idx c) c) (reduced nil)
                                   :else (assoc m idx c))))
                 {}
                 (range (count barcode)))))

(defn min-instruction-len [barcode]
  (c/first-when (partial instruction-exists? barcode) (range 1 (inc (count barcode)))))

(defn part1 [input]
  (c/sum min-instruction-len (str/split-lines input)))

(defn part2 [input]
  (min-instruction-len (str/replace input "\n" "")))

