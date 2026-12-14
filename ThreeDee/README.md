# Three Dee

This was my first J2ME (or, indeed, Java) program.
It's a simple 3D engine that uses basic MIDP 1.0 level functionality, so should run on any J2ME-application supporting handset.

[![](img/still.png)](img/animated.gif)

Its backface culling and depth-sorting are quite inaccurate, probably due to the poor use of fixed-point arithmetic.
(No floating point available).

## Keys

|Keys          |Function                     |
|--------------|-----------------------------|
|`Left`/`Right`|Look left or right.          |
|`Up`/`Down`   |Walk forwards or backwards.  |
|`Fire`        |Cycle triangle filling modes.|
|`A`/`B`       |Look up or down.             |
|`C`           |Toggle backface culling.     |
|`D`           |Toggle statistics display.   |

## Changes in 1.1

* No longer crashes on devices with large screens.
* Framerate is capped so it doesn't run too fast on anything but the lowest-end phones.
