(ns advent-2026-clojure.day05
  (:require [abyala.advent-utils-clojure.core :as c]
            [clojure.set :as set]
            [clojure.string :as str]))

(defn parse-command [s]
  (letfn [(intchar [n] (c/parse-int-char (.charAt s n)))]
    (cond (re-matches #"\[\d\]" s) (fn [d] (+ (* d 10) (intchar 1)))
          (re-matches #"\[\*\d]" s) (fn [d] (* d (intchar 2)))
          (re-matches #"\[\/\d]" s) (fn [d] (quot d (intchar 2)))
          (str/includes? s "->") (fn [d] (parse-long (str/replace d (.charAt s 1) (.charAt s 4))))
          (= s "[oct]") (fn [d] (parse-long (Long/toOctalString d)))
          (= s "[bksp]") (fn [d] (quot d 10)))))

(defn solve [init next-fn sum-fn input]
  (let [commands (map parse-command (str/split input #" "))]
    (loop [[x & xs] [init], seen #{}]
      (if-not x
        (sum-fn seen)
        (let [options' (set/difference (set (next-fn x commands)) seen)]
          (recur (apply conj xs options') (set/union seen options')))))))

(defn- part1-press [[display presses] commands]
  (when (<= presses 3)
    (map #(vector (% display) (inc presses)) commands)))

(defn- part2-press [display commands]
  (keep (fn [f] (c/only-when #(< % 10000) (f display))) commands))

(defn part1 [input] (solve [0 1] part1-press #(c/sum (set (map first %))) input))
(defn part2 [input] (solve 0 part2-press c/sum input))
