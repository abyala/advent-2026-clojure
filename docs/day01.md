# Day 01: Dusty Shed

* [Problem statement](https://adventofcode.com/2026/day/1)
* [Solution code](https://github.com/abyala/advent-2026-clojure/blob/master/src/advent_2026_clojure/day01.clj)

## Intro

It's been another year without coding, but I'm back and ready to flex my parenthetical muscles! And no, I'm not using
any AI nonsense unless/until we get to one of the non-coding puzzles. So let's get to it.

## Part One

We start off with a simple list of numeric strings, one per line. All we have to do is multiply the value of the three
most commonly-found values. Thankfully, this can be done in a single, simple function.

```clojure
(defn part1 [input]
  (->> (c/split-longs input)
       frequencies
       (sort-by second)
       (take-last 3)
       (map first)
       c/product))
```

As always, I make use of my [Advent core utility library](https://github.com/abyala/advent-utils-clojure) of little
helper functions I've picked up over the years. `c/split-longs` simply reads out all of the `long` values from a string,
since we don't care about newlines. `frequencies` is a Clojure native file that takes in a collection and returns a map
of `{value num-instances}`, so we use `(sort-by second)` to order them from least frequent to most frequent, converting
the map into a sequence of `[value num-instances]` tuples. Then `(take-last 3)` gets us the last three values,
`(map first)` extracts the `value` out of the tuple, and `c/product` multiplies them together.

## Part Two

Now we need to multiply the three least common values, rather than the three most common ones. Sounds like a job for
copy-paste!

```clojure
(defn part2 [input]
  (->> (c/split-longs input)
       frequencies
       (sort-by second)
       (take 3)                 # The only different line
       (map first)
       c/product))
```

`part2` is the same as `part1` except that we call `(take 3)` instead of `(take-last 3)`. So clearly we're going to
refactor this into a common `solve` function, as I always try to do.

```clojure
(defn solve [take-fn input]
  (->> (c/split-longs input)
       frequencies
       (sort-by second)
       (take-fn 3)
       (map first)
       c/product))

(defn part1 [input] (solve take-last input))
(defn part2 [input] (solve take input))
```

Now our `solve` function takes in both the `input` value and the `take-fn` to instruct the program whether we want to
take from the front or the back (or some other selector function). `part1` calls it with `take-last`, while `part2`
calls it with `take`. Alternatively, we could have had the `solve` function take in the sort comparator and then always
call `(take 3)`, but passing in `take-last` and `take` looks cleaner than passing in `second` and `(comp - second)`.

## Tiny Refactoring

This was too easy, so let's add a little function in there that might be reusable, because it makes things prettier.

```clojure
(defn sort-by-frequency [coll]
  (->> coll frequencies (sort-by second) (map first)))
```

`sort-by-frequency` takes in a collection and returns them in order from least to most frequent. I'd imagine that in
most cases you'd probably want to get the most frequent values rather than the least frequent ones, but
`sort-by-most-frequent` is unpleasant. Anyway, this does what much of the `solve` function did - grab the `frequencies`
of an input collection, sort the results by their `second` value (the frequency count), and then map those tuples by
their `first` values to get back to the actual values from the original collection.

That leaves us with a clean `solve` function.

```clojure
(defn solve [take-fn input]
  (->> (c/split-longs input)
       sort-by-frequency
       (take-fn 3)
       c/product))
```

Split the input into a collection of longs, sort them by frequency, apply the `take-fn` windowing function, and compute
the product of those values. Very easy to read.
