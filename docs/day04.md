# Day 04: Perilous Pier 

* [Problem statement](https://adventofcode.com/2026/day/4)
* [Solution code](https://github.com/abyala/advent-2026-clojure/blob/master/src/advent_2026_clojure/day04.clj)

## Intro

This was one of those puzzles that looked like it would be really complicated at first, but then it turned out to be
quite simple in the end. 

## Part One

We're given a list of barcodes that contain either letters or question marks. Our goal is to find the shortest string
(instruction) that could be repeated all the way through the barcode such that it matches everything, where any
character matches a question mark. Then we add up the results for the final score.

I'll ignore parsing for right now, so instead let's make a function called `match-instruction` that will try its best
to see if the current instruction matches a repeated sequence of characters from the barcode.

```clojure
(defn match-instruction [instruction chars]
  (c/only-when (partial every? some?)
               (map (fn [a b] (cond (= a b) a
                                    (= b \?) a
                                    (= a \?) b
                                    :else nil))
                    instruction chars)))
```

I originally implemented this using a `reduce` function, but there's a simpler way. Looking from the inside-out, we
have a simple `map` function, comparing each character from the instruction to each character from the barcode. If they
match, preserve that character. If either is a wildcard, use the other value. Otherwise, the instruction and barcode
do not match, so return `nil`. With a `reduce` function we'd use `(reduced nil)` to exit and `conj` each value onto the
accumulator, but now we just get a collection of values. `c/only-when` returns that collection only if it passes the
predicate, which here checks `(every? some?)` to make sure there are no `nil` values.

Implementation note: if the barcode length isn't a multiple of the instruction length, we'll have an "overhang." So
instruction `abc` maps just fine onto barcode `ab`. Because this function maps the two values together, it would return
`(\a \b)` at the end instead of `(\a \b \c)`, but that's fine to truncate it at the end because we don't need it
preserved.

Now that we can compare an instruction with a substring of a barcode, we can check if there is any instruction of a
given length that could work with the barcode.

```clojure
(defn instruction-exists? [barcode len]
  (some? (reduce #(or (match-instruction %1 %2) (reduced nil))
                 (repeat len \?)
                 (partition-all len barcode))))
```

`instruction-exists?` takes in the barcode and the target length, and checks if each partition of characters can be
met with an instruction. To initialize the `reduce` function, we use `(repeat len \?)` to create a sequence of question
marks of the correct length; no need for an instruction to commit to any values until the barcode mandates it. Then
we feed that instruction and the barcode substring into `match-instruction` to see if it returns a new instruction;
if so, we use it, and if not, then we call `(reduced nil)` to short-circuit out. Then to make the function return a
boolean, we wrap the `reduce` in a `some?` check.

Now that we can see if a matching instruction of a given length exists, we can search for the smallest possible length
that can generate an instruction.

```clojure
(defn min-instruction-len [barcode]
  (c/first-when (partial instruction-exists? barcode) (range 1 (inc (count barcode)))))
```

`(range 1 (inc (count barcode)))` creates a sequence from 1 until the full length of the barcode, incrementing the
upper value because `(range n)` is exclusive on the top. Then `c/first-when` returns the first value in the range that
meets the predicate, which in this case is calling `instruction-exists?` with the `barcode`.

We're ready to wrap it up.

```clojure
(defn part1 [input]
  (c/sum min-instruction-len (str/split-lines input)))
```

`part1` takes each line of the input, and sum up the values found from calling each line with `min-instruction-len`.

## Predictions - All Wrong!

This one doesn't have any obvious part 2 options, but I can come up with a few if I try.

### Option 1: All patterns that match

Maybe we need to look at the number of distinct instructions that might work for all barcodes. I don't think this would
be too tough, since we just need to preserve wildcards and map them to 6s, rather than exploding every single possible
instruction.

### Option 2: Cheapest pattern

Maybe it's more expensive to convert certain wildcards to certain values. So if done fully, perhaps a 4-digit
instruction with only the letter r would be cheaper than a 3-digit instruction that includes the letter v, or something
like that. This seems like an extension of option 1, only with additional costing at the end.

## Part Two

Once again, my predictions are way off, and the actual puzzle is much simpler. We just have to read the entire input
as a single string without newlines, rather than as separate values. I suppose this is supposed to punish someone who
used a pure brute force algorithm, but ours is speedy already so there's nothing to do.

```clojure
(defn part2 [input]
  (min-instruction-len (str/replace input "\n" "")))
```

We just call `min-instruction-len` on the result of replacing all newline characters with empty strings. Easy peasy.
