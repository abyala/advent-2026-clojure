# Day 02: Fulminating Farmland

* [Problem statement](https://adventofcode.com/2026/day/2)
* [Solution code](https://github.com/abyala/advent-2026-clojure/blob/master/src/advent_2026_clojure/day02.clj)

## Intro

Not much to say for today's puzzle; it was a classic Advent puzzle, just like I like it!

## Part One

We're working with a robot that's hanging out on an infinitely scrolling rainbow landscape of "waypoints," given 
instructions on which colors to walk up to next. Given a repeating length of red, yellow, orange, green, blue, violet
steps (sorry, indigo), we calculate how far it travels in total as it follows its instruction set.

To start off, let's get some helper definitions out of the way.

```clojure
(def start-loc \r)
(def pattern "roygbv")
(def waypoint-indexes (zipmap pattern (range)))
```

`start-loc` is a constant that shows we always begin on a red space. `pattern` is the list of characters for the rainbow
waypoints in order. And `waypoint-indexes` maps each of those characters in the pattern to their index values, so we
will have `{\r 0, \o 1, ...}`. `zipmap` creates a map where the first collection is the set of keys and the second is
the corresponding values. Since `pattern` is a String, which operates as a collection of characters, `pattern` makes
each key in the map correspond to the character for the waypoint, and `(range)` is a 0-indexed infinite sequence.

The most interesting work comes from the `travel` function, which shows how far it takes to get from one character to
the next one in the sequence.

```clojure
(defn travel [from to]
  (if (= from to)
    (count pattern)
    (mod (- (waypoint-indexes to) (waypoint-indexes from))
         (count pattern))))
```

First we have a check to see if we're traveling from the current space to the next waypoint of the same color; if so,
we go the full length of the pattern (in this case 6), so `(count pattern)`. Otherwise, we look up `to` and `from` from
the `waypoint-indexes` map, take the difference, and `mod` that by the number of waypoints to avoid negative numbers.

Now we can implement `day1`.

```clojure
(defn part1 [input]
  (c/sum #(apply travel %) 
         (partition 2 1 (str start-loc input))))
```

`c/sum` is just a helper function that here simply does `(apply + coll)` to the values in a collection, but it performs
a transformation function first. The data it works on is `(partition 2 1 (str start-loc input))`, which provides
tuples of every pair of characters in the input, including the implied starting space of `start-loc`. Then each pair
gets transformed with the `travel` function to find the distance, and those distances are added together.

## Predictions - All Wrong!

I don't know that I'll do this everyday, but I think it might be fun to predict what Part 2 will be after only seeing
Part 1. Let's see if any of my predictions come true.

### Option 1: Forward and Back

In this version, the robot decides it can go both forward and backward. So the odd steps will have the robot to forward,
and the even steps will have it go backward. We need to calculate the total number of steps taken, or maybe multiply
the total number of steps by the final net distance traveled.

### Option 2: 3-Dimensional Fields

The robot discovers that the fields are 3-dimensional, and that the field pattern isn't roygbv, but rather a repetition
of them. So maybe rrrrroooooyyyyygggggbbbbbvvvvv, such that two identical successive waypoints in a row disrupt the
calculation to the next waypoint; there's a different distance to the orange waypoint based on whether you're starting
on the first or second red waypoint.

### Option 3: Accelerator

I rather like this possibility. The robot's brakes go out and it can never slow down. So assume it starts on red and
then goes to green and blue. Moving to green is 3 steps away. Moving to blue should only need 1 more step, but since it
can't slow down, it has to move 7 steps. Then that just keeps progressively increasing. I hope this one is right!

## Part Two

Nope, my predictions were all incorrect. Frankly I like my ideas a little bit more, but I don't get to set the rules!

We're told now we want to rearrange the robot's instructions to maximize the total distance traveled. So each of the
waypoints must be reached the same number of times, but we get to reorder them. There are a bunch of ways to optimize
this, but the dataset is really small so we don't have to go nuts with refactorings. In fact, all of our work goes into
a single function.

```clojure
(defn longest-path [freqs loc total]
  (let [total' (+ total (* (count pattern) (freqs loc)))                        #1
        freqs' (dissoc freqs loc)]                                              #2
    (if-not (seq freqs')                                                        #3
      total'
      (let [loc' (apply max-key #(travel loc %) (keys freqs'))]                 #4
        (recur (update freqs' loc' dec) loc' (+ total' (travel loc loc')))))))
```

`longest-path` takes in a map of character frequencies (how many times we need to go to each waypoint), the current
waypoint location, and the total distance accumulated so far. It then goes through a few steps.
1. Since the furthest distance the robot can travel each step is to the next waypoint of the same color, the first step
is to do just that. We increase `total` by multiplying the length of the `pattern` by the number of other times the
`freq` map says we need to go to that same location.
2. Having exhausted all of those waypoints, we remove that location from the `freqs` map using `dissoc`.
3. If there are no more waypoints to go to, where `(seq freqs')` returns a `nil`, we're done; return the total.
4. Otherwise we need to find the next waypoint that has the longest path from the current location. `max-key` does just
that, using a function (in this case, `travel` from `loc`) onto each of the keys in the map and returning the one with
the largest mapped value. Then we simply `recur` back into this function with the new location, but first we need to
account for traveling from the current location to the chosen one. For that, we `travel` from `loc` to `loc'`, and then
we decrement the target location from the revised `freqs'` map since we will have already traveled there once.

```clojure
(defn part2 [input]
  (longest-path (frequencies input) start-loc 0))
```

And then the rest is history - `part2` uses `frequencies` on the input string to initialize the `longest-path` call
with the red starting location and an initial total of 0.