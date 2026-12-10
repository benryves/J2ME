/* -------------------------------------------------
 * CRATES 3D
 * -------------------------------------------------
 * A J2ME game for MIDP1 Devices.
 * (c) Benjamin Ryves 2004 for Greenfire Productions
 * Based on an original game by Badja.
 * -------------------------------------------------
 */

/* ADDED DETAILS: 2005 RELEASE
 * e: benryves@benryves.com
 * w: www.benryves.com
 * You use this source at your own risk!
 * If you use any of it in your own projects, give credit where it's due...
 * but I can't enforce that, and frankly I don't care.
 */


import java.io.*;
import javax.microedition.lcdui.*;
import javax.microedition.midlet.*;
import java.util.*;

class TitleScreen extends Canvas {
	
	GameScreen game;
	
	public TitleScreen() {
		game = new GameScreen();
		game.loadLevel("title");
		game.crateWorld[game.endX][game.endY][game.endZ] = 1;
		game.crateWorld[game.blockX][game.blockY][game.blockZ] = 0;
	}

	protected void paint(Graphics g) {		
		game.paint(g);
	}
}