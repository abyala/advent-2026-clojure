# Day 11: Sprawling Warehouse

* [Problem statement](https://adventofcode.com/2026/day/11)
* [Solution code](https://github.com/abyala/advent-2026-clojure/blob/master/src/advent_2026_clojure/day11.clj)

## Intro

Today's puzzle was an interesting one, both because I need to keep updating the algorithm for correctness, and because
my part 2 solution is quite inefficient but works. I'm interested in seeing how others solved it more efficiently!

## Part One

To start, we're given a list of instructions to follow, given a starting input of 2026. This is really mostly an
exercise in parsing, so there wasn't much to do. So let's start with building the function `run-op` to take in an 
accumulated value (starting at 2026), the operation to execute, the values before and after it (`v1` and `v2`).

```clojure
(defn acc-or [acc s]
  (if (= s "acc") acc (parse-long s)))

(defn run-op [acc op v1 v2]
  ((if (= op "+") + -) (acc-or acc v1) (acc-or acc v2)))
```

First we'll make a helper function called `acc-or` to help us figure out whether the instruction is referencing the
accumulator or a constant value. It's pretty self-explanatory but will be used a few times going forward.

`run-op` starts by calling `(if (= op "+") + -)` to convert the operator string into either the `+` or `-` function.
It then runs that on the two values, which `acc-or` converts into either the accumulator itself or the literal argument.
The function returns the result of applying the operation to the two numbers.

Now we'll do something with the optional conditional arguments:

```clojure
(defn valid-instruction? [acc op v]
  (or (not-any? some? [op v])
      ((if (= op "<") < >) acc (parse-long v))))
```

`valid-instruction?` checks whether we should even execute the instruction, based on whether there's an `if` condition
or not. If we're missing the conditional operation or value (we should only ever have both or neither), then there is
no condition so we should follow the instruction. Otherwise we use the same trick to translate the comparison operator
string into either the `<` or `>` function, and apply that to the accumulator and constant value. We note from skimming
the data files that the accumulator always comes first in the condition.

Now we can assemble our logic into the `apply-instruction` to run an accumulated value through an instruction line.

```clojure
(defn apply-instruction [acc instruction]
  (let [[_ _ v1 op v2 _ _ if-op if-v] (str/split instruction #" ")]
    (if (valid-instruction? acc if-op if-v)
      (run-op acc op v1 v2)
      acc)))
```

We start by splitting the instruction into spaces using `(str/split instruction #" ")`, and immediately destructure the
tokens into potentially-nullable values for the two values, the operator, the conditional operator, and the conditional
value. Then we either run the operation if the instruction is valid for the accumulated value, or else we just return
the accumulated value without modification.

```clojure
(defn part1 [input]
  (reduce apply-instruction 2026 (str/split-lines input)))
```

And now we can finish! We split the input into each instructional line and feed it with the starting value of `2026`
into the `apply-instruction` to determine our final value.

## Predictions - All Wrong!

This was hard to come up with predictions, since the logic was so deterministic.

### Option 1: Exploding operators

Sometimes we find that input instructions aren't as clear as we thought, so it's possible that `+` could mean any 
one of addition, multiplication, exponentiation, etc., while `-` could mean subtraction, division, modulo arithemetic,
etc. Then the goal would be to run all possibilities for each instruction to calculate the largest value, or smallest,
or some other form of aggregation.

### Option 2: Looping instruction

Similarly, there might be an instruction like `"restart if acc < 1000"` that we need to insert in a certain location
to restart the instructions with the current accumulator. Then perhaps we would need to find the terminating value, but
the brute force approach would take forever so we'd need to do some annoying algebraic calculation to figure out the
point without computing it programmatically.

## Part Two

Wrong again!

Now we need to find the number of possible inputs that could make the final value, not the starting value, equal to
`2026`. The search space is all integers, so brute force will never work.

We've seen similar problems in the past, and the trick it to start from the end and work our way backwards, figuring
out possible input values as a range instead of a single value. So let's see how to do this, albeit inefficiently.

```clojure
(defn split-by-predicate [acc op v]
  (let [[low hi] acc
        pivot (and v (parse-long v))
        ranged (fn [a b] (when (<= a b) [a b]))]
    (case op nil {:pass acc}
             ">" {:pass (ranged (max low (inc pivot)) hi) :fail (ranged low (min hi pivot))}
             "<" {:pass (ranged low (min hi (dec pivot))) :fail (ranged (max low pivot) hi)})))
```

To start, we'll need a new function called `split-by-predicate`, that will look at a range of values, an operator, and a
literal value, and return a map of `{:pass [low high], :fail [low high]}` to show which subvalues within that range
pass the predicate. We destructure `acc` into `[low hi]` for easier manipulation, and then define parse the literal
value into a long if it's present; `(and v (parse-long v))` checks that the value isn't `nil` before attempting to
parse it. Finally, `ranged` is a helper function that returns a vector of two values so long as the first isn't larger
than the second; this will help us trim down invalid values in a moment.

To do the splitting, we check what the conditional operator is. If there is none, then all input values are fine, so we
return `{:pass acc}`. Otherwise we make up to two ranges based on the comparison. For `>`, we take the larger value of
the input `low` and the value above the pivot, and go until the `hi` value; so for `"acc > 50"` and an `acc` of
`[0 100]` (inclusive on both ends), it returns `[51 100]` for the matching values. We use similar values for the `fail`
logic, and their equivalents for `<`. Because there could be invalid ranges, like an acc of `[0 25]` for the above
example, `(ranged 51 25)` returns `nil` because the range is negative.

We'll need one more helper function until we make the new `apply-instruction` function.

```clojure
(defn collapse [ranges]
  (reduce (fn [acc [low' hi']]
            (let [[_ hi] (last acc)] (if (and hi (<= low' (inc hi)))
                                       (update-in acc [(dec (count acc)) 1] max hi')
                                       (conj acc [low' hi']))))
          []
          (sort ranges)))
```

This function takes in a sequence of ranges and combines adjacent or overlapping ranges. For instance, if previous
calculations created ranges of `[[0 10] [4 5] [11 13]]`, this could all be combined into `[[0 13]]` because `[4 5]` is
within `[0 10]` and `[11 13]` is directly beside it. This should reduce the number of calculations to conduct later.

All we're doing here is a single `reduce` over the sorted collection of ranges; because each range is a 2-element
vector, `sort` uses their natural order. If they were lists instead of vectors, it would fail on them not being
comparable.  But for each value, if the next sorted range is within or beside the first, we use `update-in` to use the
greater of the two ranges' max values. If it's the first range or non-adjacent, we use `conj` to attach it to the end
of the resulting vector.

So let's go over the algorithm we'll use. Since the target is `2026`, we'll start with the last instruction and a
starting range of `[2026 2026]` (low and high, inclusive), and see which inputs to the last instruction would give us
values in that range. To do that, we'll need `run-op-reversed` to determine which `acc` values will provide us with our
current range.

```clojure
(defn run-op-reversed [acc op v1 v2]
  (cond (= op "+") (- acc (if (= v1 "acc") (parse-long v2) (parse-long v1)))
        (= v1 "acc") (+ acc (parse-long v2))
        :else (- (parse-long v1) acc)))
```

There are three operations to reverse. In these I'll call the new accumulated value `out` and the input accumulated
value `in`, so we will need to change these functions from solving for `out` to solving for `in`:
1. `out = in + b` and `out = b + in` becomes `in = out - b`
2. `out = in - b` becomes `in = out + b`
3. `out = b - in` becomes `in = b - out`

Now we can do the most complex part, the new `apply-instruction-reversed` function.

```clojure
(defn apply-instruction-reversed [ranges instruction]
  (collapse (mapcat (fn [acc]
                      (let [[_ _ v1 op v2 _ _ if-op if-v] (str/split instruction #" ")
                            undone (vec (sort (map #(run-op-reversed % op v1 v2) acc)))] ; This was reversed
                        (filter seq [(:pass (split-by-predicate undone if-op if-v))
                                     (:fail (split-by-predicate acc if-op if-v))])))
                    ranges)))
```

To start off, we're going to do a `mapcat` over the collection of `ranges`, and using `collapse` at the end to
consolidate the ranges. Then for each range, we use the same `str/split` and destructuring we saw in the original
`apply-instruction-reversed` function. For each instruction, we'll call `run-op-reversed` on each range, computing the
incoming high and low values; subtraction can bring them back out of order, so we `sort` the two values and then use
`vec` to make them sortable again. I call the inputs that may have executed the instruction `undone` because we undid
the calculation. Now the conversion of this range depends on taking the undone values that pass the predicate (they
were large or small enough to execute the operation), as well as the _original_ range that _failed` the predicate and
would has passed through. So we'll use the `:pass` output of `split-by-predicate` with the `undone` range, and the
`:fail` output with the original `acc` range. `(filter seq)` gets rid of any empty vector from the output. The end
result is taking all the known ranges for the instruction, the many input ranges that could have been fed in to get to
these ranges, and then collapsing them into the smallest sequence of ranges that represents the data.

We're ready to finish.

```clojure
(defn part2 [input]
  (c/sum (fn [[low hi]] (inc (- hi low)))
         (reduce apply-instruction-reversed
                 [[2026 2026]]
                 (reverse (str/split-lines input)))))
```

We start by reversing the order of the input lines, and call `apply-instruction-reversed` with a collection of the
single range of `[2026 2026]`. Once we process them all and have the final sequence of ranges, we count the number of
values in each range with `(fn [[low hi]] (inc (- hi low)))` and add the sums together with `c/sum`.

My puzzle data takes about 2 minutes to compute the answers, but that's fine with me for now.

