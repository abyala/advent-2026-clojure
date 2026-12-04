# Day 04: Perilous Pier 

* [Problem statement](https://adventofcode.com/2026/day/4)
* [Solution code](https://github.com/abyala/advent-2026-clojure/blob/master/src/advent_2026_clojure/day04.clj)

## Intro

This was one of those puzzles that looked like it would be really complicated at first, but then it turned out to be
quite simple in the end. I actually implemented it twice, but my second solution is super fast so I'm just going to
include that, since it's really easy to understand.

## Part One

We're given a list of barcodes that contain either letters or question marks. Our goal is to find the shortest string
(instruction) that could be repeated all the way through the barcode such that it matches everything, where any
character matches a question mark. Then we add up the results for the final score.

The bulk of the work comes from a single function called `instruction-exists?`, which checks to see if an instruction
of a given length could exist within the barcode. The approach we're going to use is to look at every `n` characters
within the barcode to see if they're all either the same or are wildcards (question marks). If that's true for every
value within the length `len`, then there's a matching instruction. The thinking is that if we saw `abc???ad`, and we
grouped them using a length of 3, then we'd be looking at `(a ? a)`, `(b ? d)`, and `(c ?)`. The first group works
because an `a` would cover all three values, and likewise the third group works with a `c` even if it's only a length
of 2 and not 3. The second group can't possibly work because it needs to be both `b` and `d`, and that's impossible.
Once we get this, we're pretty much done.

```clojure
(defn instruction-exists? [barcode len]
  (some? (reduce (fn [m p] (let [c (get barcode p)
                                 idx (rem p len)]
                             (cond (= c \?) m
                                   (not= (get m idx c) c) (reduced nil)
                                   :else (assoc m idx c))))
                 {}
                 (range (count barcode)))))
```

I originally looked to see if Clojure has a windowing function, similar to its `partition` and `partition-all`
functions, and place those values into sets to see if there was more than one non-wildcard value in each set. But that
function doesn't exist; I assume that's because it wouldn't be overly lazy, and this solution works very nicely with
lazy functions.

Instead, out function is a single `reduce` function, going over every index of the `barcode`. For each index, we grab
the related character `c` from the barcode and the index value `(rem p len)`, to find the window/bucket index. If the
character is a wildcard, it matches everything so we ignore it. If there's a mismatched value already found for that
bucket, the instruction length fails and we short-circuit with `(reduced nil)`. Otherwise, that index is associated with
the target character, and we keep walking through the `reduce`. If we get to the end and `some?` returns `true`, then
there was no short-circuit and we found a matching instruction.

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
