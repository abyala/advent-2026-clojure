# Day 03: Foggy Forest

* [Problem statement](https://adventofcode.com/2026/day/3)
* [Solution code](https://github.com/abyala/advent-2026-clojure/blob/master/src/advent_2026_clojure/day03.clj)

## Intro

I don't know that I have the cleanest solution here, but it worked and it's fast enough, and I'm happy with it.

## Part One

We're given a 2-dimensional grid that represents a number of trees on a map, and we need to count the number of squares
that we find. Seems simple enough.

First, let's parse.

```clojure
(defn parse-trees [input]
  (set (keep (fn [[c v]] (when (= v \#) c))
             (p/parse-to-char-coords input))))
```

For this puzzle, I use my `points` namespace within my
[Advent core utility library](https://github.com/abyala/advent-utils-clojure). The `parse-to-char-coords` function 
returns a sequence of tuples of form `[[x y] v]` where `[x y]` are the coordinates of each point and `v` is the
character value found there. We don't need paths in this puzzle, just the coordinates of the points, so we use `keep`
to extract the coordinates `c` when `v` is a `#`, and then we convert the resulting sequence into a `set` for easy
access later.

Now we just need to count the squares, which we'll do with brute force since the data size allows it.

```clojure
(defn num-normal-squares [trees]
  (c/sum (fn [[x y]] (c/count-when (fn [[x' y']] (and (< x x')
                                                      (< y y')
                                                      (= (- x' x) (- y' y))
                                                      (trees [x y'])
                                                      (trees [x' y])))
                                   trees))
         trees))

(defn part1 [input]
  (num-normal-squares (parse-trees input)))
```

Let's start from the outside. We call `c/sum` over the set of `trees`, using a transformation function on each tree that
we inspect. For each tree, we use `c/count-when` over the other trees again, with one big honking filter. We're looking
for the tree to find a diagonal point, where not only are the `x` and `y` values greater but also equally spaced from
the initial point. If we find such a diagonal, we check if the `trees` has the remaining points to fill in the square,
one to the right (`[x' y]`) and one below (`[x y']`). The sum of those counts gives us our answer for part 1.

## Predictions - All Wrong!

This one doesn't have any obvious part 2 options, but I can come up with a few if I try.

### Option 1: Nested squares

Maybe we need to look for squares within squares, and that could be recursively done. So if square A is within square
B within square C, then we'd have 3 "contains-within" relationships to count up: A-B, A-C, and B-C. Or maybe we need
to find perfectly nested squares, so a square contained within another one with an equal gap around all four sides.

### Option 2: Square gaps

Advent puzzles don't often fully flip upside-down, but maybe we have to look for all squares of spaces (not trees) on
the map. Again this could be tough because a 3x3 open space could be considered 14 squares (nine 1x1s, four 2x2s, and a
single 3x3). 

## Part Two

Once again, my predictions are way off, and the actual puzzle is much simpler.

We now need to count all squares, whether they are straight up-down or they're skewed. So we just need to count the
number of skewed squares and then add those to the existing `num-normal-squares` function we had in part 1. Turns out,
it's not that bad if we just look at the slopes of the lines.

```clojure
(defn num-skewed-squares [trees]
  (c/sum (fn [[x y]] (c/count-when (fn [[x' y']] (and (< x x')
                                                      (< y y')
                                                      (trees [(- x (- y' y)) (+ y (- x' x))])
                                                      (trees [(- x' (- y' y)) (+ y' (- x' x))])))
                                   trees))
         trees))

(defn part2 [input]
  (let [trees (parse-trees input)]
    (+ (num-normal-squares trees) (num-skewed-squares trees))))
```

`num-skewed-squares` looks very similar to `num-normal-squares`: we use the same nested `c/sum` and `c/count-when`, but
now we need to find different pairs of points. To start, we find an adjacent point with larger `x` and `y` values from
the source point, but they don't have to be on the diagonal anymore. To find the other two points, we start from both
the source and neighbor `x` coordinates and subtract the `y-slope`, and then start from their `y` coordinates and add
the `x-slope` to fill in the square. Then `part2` adds together both sums.

## Refactoring

The `num-normal-squares` and `num-skewed-squares` functions are clearly similar, as are the `part1` and `part2`
functions, so let's combine them.  First of all, we can make a unified `count-trees` function that finds the number of
tree pairs that pass some predicate.

```clojure
(defn count-trees [f trees]
  (c/sum (fn [[x y :as tree]] (c/count-when (fn [[x' y' :as tree']] (and (< x x')
                                                                         (< y y')
                                                                         (f tree tree' trees)))
                                            trees))
         trees))
```

Once again we have a `c/sum` and a nested `c/count-when` to make a double loop over the set of `trees`. Note that this
time we destructure each tree, using `[x y :as tree]` and `[x' y' :as tree']` so we get both the object and its
components all at once. We do that because in the `count-when` filter, we can always make sure that the second point
has greater `x` and `y` coordinates than the first. Then we have to apply the filter passed in as an argument to
achieve the correct count.

But what are those filters, you ask?

```clojure
(defn normal-square-filter [[x y] [x' y'] trees]
  (and (= (- x' x) (- y' y))
       (trees [x y'])
       (trees [x' y])))

(defn skewed-square-filter [[x y] [x' y'] trees]
  (and (trees [(- x (- y' y)) (+ y (- x' x))])
       (trees [(- x' (- y' y)) (+ y' (- x' x))])))
```

We don't need a whole lot of detail here. `normal-square-filter` checks that the two points are on the diagonal and
looks for the neighbors. `skewed-square-filter` just looks for the neighbors. So now we can wrap up.

```clojure
(defn solve [filters input]
  (let [trees (parse-trees input)]
    (c/sum #(count-trees % trees) filters)))

(defn part1 [input] (solve [normal-square-filter] input))
(defn part2 [input] (solve [normal-square-filter skewed-square-filter] input))
```

The unified `solve` function takes in the different filters to be calculated upon, plus the input. It parses the data
and then calls `c/sum` over all of the `filters` passed in, applying `count-trees` for each filter. `part1` only uses
the `normal-square-filter` while `part2` also uses the `skewed-square-filter`. That's it!
