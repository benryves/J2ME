# Crates 3D

A puzzle game for J2ME phones based on [Badja's TI-83 game of the same name](https://www.ticalc.org/archives/files/fileinfo/192/19267.html).
This should run on just about any handset supporting J2ME applications.

[![](img/still.png)](img/animated.gif)

The idea is to navigate from one end of the course to the other - from one green block to the other.
Gaps, drops and climbs make this a tricky job - fortunately you can shunt other blocks around!
You can also rotate the view in 90° increments.

## In-Game Help

The aim of the game is to try and get your crate from one end of the course to sit on top of the crate at the other end.

You can move around with the `Up`, `Down`, `Left` and `Right` keys. You can only move up and down one crate at a time.

By holding the `Fire` key and moving towards another crate you can push crates around the level.
Crates will only move if they are on top of something else.
Use the `A` and `B` keys to rotate the view.

On a phone, the movement keys are usually `2`, `4`, `6` and `8` and the `A` and `B` keys are either `1` and `3` or `7` and `9`.
`Fire` is typically `5`.

## Changes in 1.1

* You can no longer move diagonally through a "ceiling".
* The target crate can no longer be pushed around like other moveable crates.
* When crates drop into pits or off the world they animate rather than instantly snapping into position or disappearing.
* Lighting angle is properly reset between levels.
* New title screen.
