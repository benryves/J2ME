# Laser Mayhem

A conversion of [_LaserStrike_ by Kevin Ng](https://www.lavasurfer.com/kevin-ng/games.html#laser)
with the levels from [Badja's TI-83 version](https://www.ticalc.org/archives/files/fileinfo/63/6390.html).

[![](img/still.png)](img/animated.gif)

The aim of the game is to shoot the yellow iris twice - once to open it, once to complete the level.

## Gameplay

Move around the game grid with the direction keys.
Press fire when hovering over a laser tank or button to use it.

The following block descriptions come from the readme for [Badja's TI-83 game](https://www.ticalc.org/archives/files/fileinfo/63/6389.html).

### ![](img/tiles/iris.png) Iris
Shoot this twice to complete the level.

### ![](img/tiles/track_tank.png) Track Tank
Fire these by moving your cursor onto them and pressing fire.  
They can be moved back and forward along a track using Arrows (see below).  
If one of these is hit it will be destroyed.

### ![](img/tiles/pod_tank.png) Pod Tank
Fire these in the same way as Track Tanks.  
They cannot be moved, but will rotate 90 degrees clockwise when hit by a laser.

### ![](img/tiles/arrow.png) Arrow
Move your cursor onto these and press fire to move a Track Tank along the track.

### ![](img/tiles/track.png) Track
This is what Tank Tracks move along. If it is hit by a laser it will be destroyed.

### ![](img/tiles/mirror.png) Mirror
These reflect lasers by 90 degrees when hit on the slanted side.  
They will move when hit from behind.

### ![](img/tiles/movable_block.png) Movable Block
These move when hit by a laser.

### ![](img/tiles/steel.png) Steel
These block the path of lasers.

### ![](img/tiles/brick.png) Brick
These are destroyed after two shots.

### ![](img/tiles/gate.png) Gate
These let one laser beam pass through before they close up.

### ![](img/tiles/acid.png) Acid
Acid can eat through everything except more acid.  
If there is nothing in its path, acid will move and not be used up.

### ![](img/tiles/rotating_gate.png) Rotating Gate
When fired through the gap, these will rotate 90 degrees.  
When hit on the side, the laser will be blocked.

## Changes in 1.1

* Mirror blocks can now be shot into each other and will combine into a single movable mirror block.
* Alternate tile sets (20×20, 8×8, 8×7) to complement default 10×10 set and better fit devices with different screen sizes.
* New title screen graphic and better level selection screen.
