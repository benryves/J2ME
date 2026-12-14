# Rubik

A virtual 3D [Rubik's cube](https://en.wikipedia.org/wiki/Rubik%27s_Cube) for J2ME handseets.

[![](img/still.png)](img/animated.gif)

Shuffle the layers of the cube then try to get it back to its original configuration where each face is a single colour.

## Controls

Use the direction controls (`Up`, `Down`, `Left` and `Right`) to rotate the 3D view of the cube.

To rotate a layer independently of the 3D view, position the view so that the facelet you wish to grab is in the middle of the screen.
Hold `Fire` and then press a direction (`Up`, `Down`, `Left` or `Right`) to rotate the slice.
When `Fire` is held a cursor will briefly appear on the screen to indicate which facelet is currently selected.

Instead of holding `Fire` you can also choose "Select" from the menu to toggle holding the facelet.
When toggled on pressing a direction key will rotate the slice as if `Fire` was held.
Choose "Select" from the menu again to deselect the current facelet.

Pressing `A` or `B` will rotate the face that the selected facelet is on clockwise or anticlockwise.
