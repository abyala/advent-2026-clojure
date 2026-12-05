# Day 05: Rhythmic Factory

* [Problem statement](https://adventofcode.com/2026/day/5)
* [Solution code](https://github.com/abyala/advent-2026-clojure/blob/master/src/advent_2026_clojure/day05.clj)

## Intro

I enjoyed today's puzzle. It's the kind where part 1 looked like we were heading for a massive scaling problem, but
then it all just worked out nicely.

## Part One

We are given a "fancy microwave" that takes in instructions when you press different buttons. Our goal is to see how
many different values the display can show, given it starts from displaying a zero, after only three button presses.

To start off, let's figure out how to handle each key press. It turns out I don't need an abstract representation of
each button, as I usually might do. I could see myself, for instance, parsing `"[*4]"` into some map data, maybe like
`{:command :multiply :scalar 4}` but that just wasn't needed. Instead, we're just going to parse each command into a
lambda function.

```clojure
(defn parse-command [s]
  (letfn [(intchar [n] (c/parse-int-char (.charAt s n)))]
    (cond (re-matches #"\[\d\]" s) (fn [d] (+ (* d 10) (intchar 1)))
          (re-matches #"\[\*\d]" s) (fn [d] (* d (intchar 2)))
          (re-matches #"\[\/\d]" s) (fn [d] (quot d (intchar 2)))
          (str/includes? s "->") (fn [d] (parse-long (str/replace d (.charAt s 1) (.charAt s 4))))
          (= s "[oct]") (fn [d] (parse-long (Long/toOctalString d)))
          (= s "[bksp]") (fn [d] (quot d 10)))))
```

To start, I make a nested function called `intchar` that parses a single-digit numeric character from within the input
string. Both the sample puzzle and the actual puzzle only have single-digit numbers so we can make this simple. Then
for each button type, I use either a regular expression with `re-matches`, or some other string comparison to find the
right interpretation; there's deliberately no catch-all or `:else` block so the program fails with bad input.

The output for each button is a single-argument function, which takes in the current display value (a number, not a
string), and produces the next display number. Most of these are pretty straightforward; for instance, `[*3]` maps to
a function that multiplies the current display value `d` by `3`. The string replace function is different in that we use
pull out single characters using `.charAt` instead of a numeric value from `intchar`, since we're doing string
manipulation instead of numeric calculations.

Then we can implement the `part1` function to do all the calculation work.

```clojure
(defn part1 [input]
  (let [commands (map parse-command (str/split input #" "))]
    (loop [[[display presses] & xs] (list [0 1]), seen #{}]
      (if-not display
        (c/sum (set (map first seen)))
        (let [options' (set/difference (set (map #(vector (% display) (inc presses)) commands)) seen)]
          (recur (if (= presses 3) xs (apply conj xs options'))
                 (set/union seen options')))))))
```

Because we're exploring a growing search space, we'll need a `loop-recur` instead of a `reduce` for the solution. The
loop will explore the unseen options as tuples of `[display presses]`, where `presses` is which key press we're next
going to do, and a set of all `[display presses]` tuples we've already seen, to avoid duplicate processing. If the loop
doesn't find a next value, then we pull out all the unique `display` values from the `seen` set and add them up.
Otherwise, we use `(map #(vector (% display) (inc presses)) commands)` on the new display value to create new tuples of
the display we'd get from applying each possible command, while incrementing the key press value. To avoid duplicates,
we'll put these results into a new set, and use `set/difference` to remove any combinations already in the `seen` map.
Finally, we recurse the loop by putting the new options into the first argument only if the new key presses is less
than the max of 3, but we always add the new processed values into the `seen` set using `set/union`.

## Predictions - All Wrong!

There's only one prediction here, because it's so obvious.

### Option 1: Lots of button presses

This is Advent, so obviously they're going to punish us for using brute force by making us press thousands or maybe
millions of key presses. So it won't be enough to look for duplicates, but maybe we'll need to mathematically calculate
some sequence of key presses, or maybe we'll have to filter out certain combinations, such as `[3]` and `[bksp]` to
reduce the search space. And I don't really know how I'll account for this.

## Part Two

So of course I can't predict squat, and that one and only option wasn't the part 2 puzzle. Yay!

This time, we can press as many buttons as we want to, but we need to sum together all values possible, completely
ignoring any time we find a display that's more than 4 digits long. This is actually quite simple; we just copy-paste
`part1` and make a few small modifications.

```clojure
(defn part2 [input]
  (let [commands (map parse-command (str/split input #" "))]
    (loop [[display & xs] (list 0), seen #{}]                                                                       #1
      (if-not display
        (c/sum seen)                                                                                                #2
        (let [options' (set/difference (set (keep (fn [f] (c/only-when #(< % 10000) (f display))) commands)) seen)] #3
          (recur (apply conj xs options')                                                                           #4
                 (set/union seen options')))))))
```

This function has a few changes from `part1`, since we no longer care about key presses. So let's look at the four
differences:
1. The looping search values are just the display values, not `[display presses]`, so it has a different initializer
2. Since the `seen` set only contains display values, and they're already unique, `(c/sum seen)` is our simple
aggregator at the end.
3. Finding new options is slightly more complicated. We still map each command onto the display value, but instead of
transforming it into a new vector, we use `c/only-when` to only keep values less than 10000 (max of 5 digits), and
use `keep` instead of `map` to remove the `nil` values. Coercing it into a set and calling `set/difference` is
unchanged.
4. Our tradeoff is that we always put the new values back into the loop, so there's no `(if (= presses 3))` check
before calling `conj` with the new options.

## Refactoring

So it is possible to make a unified `solve` function. I'm not 100% sure this is better than the copy-paste job, but as
it gets rid of some duplicate logic, I suppose we might as well do it.

To start, let's look at what the `solve` function will be.

```clojure
(defn solve [init next-fn sum-fn input]
  (let [commands (map parse-command (str/split input #" "))]
    (loop [[x & xs] [init], seen #{}]
      (if-not x
        (sum-fn seen)
        (let [options' (set/difference (set (next-fn x commands)) seen)]
          (recur (apply conj xs options') (set/union seen options')))))))
```

The function takes in three arguments before the input - the initialization value, the function to compute the next
values, and the final summing function. So `solve` parses out the commands, initializes with the single value passed
in and an empty `seen` set, and then loops through the options. When it finishes, it calls the `sum-fn` on the `seen`
set. Otherwise, it calls `next-fn` on the looping value and the collection of `commands`, removes duplicates, and
coordinates the `recur` call. So what are these values?

```clojure
(defn part1-press [[display presses] commands]
  (when (<= presses 3)
    (map #(vector (% display) (inc presses)) commands)))

(defn- part2-press [display commands]
  (keep (fn [f] (c/only-when #(< % 10000) (f display))) commands))

(defn part1 [input] (solve [0 1] part1-press #(c/sum (set (map first %))) input))
(defn part2 [input] (solve 0 part2-press c/sum input))
```

For readability, I've made helper functions for the two `next-fn` calls. `part1-press` takes in the `[display presses]`
tuple and the commands, but only while there are no more than 3 key presses. This means we'll do a tiny bit more work
to short-circuit those `3` values, but there's no impact on performance. For `part2-press`, we use the same `keep` plus
`c/only-when` call we saw before.

Finally, `part1` and `part2` now call `solve` with their initial values (either `[0 1]` or `0`), their key press
functions, and the respective summing functions we saw before. I don't know that I love this version, but I did the
work so I'm sticking to it!