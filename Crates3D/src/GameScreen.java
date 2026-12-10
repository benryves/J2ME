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

class GameScreen extends Canvas {

	Image[] crate;
	Image[] mover;


	int scrWidth;
	int scrHeight;
	int scrXCentre;
	int scrYCentre;

	int blockX;
	int blockY;
	int blockZ;

	int endX;
	int endY;
	int endZ;
	
	private CommandListener listener;

	boolean useLargeImages;

	boolean heldPush = false;

	int viewAngle = 0;

	static final int WORLD_WIDTH = 32;
	static final int WORLD_HEIGHT = 8;
	
	static final int LEVEL_SIZE_X = 24;
	static final int LEVEL_SIZE_Y = 32;
	static final int LEVEL_SIZE_Z = 8;
	
	int[][][] crateWorld;
	int renderMinX = 0;
	int renderMaxX = LEVEL_SIZE_X - 1;
	int renderMinY = 0;
	int renderMaxY = LEVEL_SIZE_Y - 1;


	Form gameForm;

	public GameScreen() {
		scrWidth = this.getWidth();
		scrHeight = this.getHeight();
		scrXCentre = scrWidth/2;
		scrYCentre = scrHeight/2;
		loadImages((scrXCentre + scrYCentre) > 100);
	}

	public void setCommandListener(CommandListener l) {
		super.setCommandListener(l);
		listener = l;
	}

	void loadImages(boolean large) {
		useLargeImages = large;
		String s;
		if (large) {
			s = "b";
		} else {
			s = "s";
		}

		try {
			crate = new Image[4];
			mover = new Image[4];
			for (int i=0;i<4;i++) {
				crate[i] = Image.createImage("/images/crate"+i+s+".png");
				mover[i] = Image.createImage("/images/mover"+i+s+".png");
			}

		} catch (java.io.IOException ex) { }

	}
	
	void toggleImageSize() {
		loadImages(!useLargeImages);
	}
	
	void loadLevel(String name) {
		
		// Clear the old level
		crateWorld = new int[WORLD_WIDTH][WORLD_WIDTH][WORLD_HEIGHT+1];
		try {
			InputStream levelData = getClass().getResourceAsStream("/levels/" + name + ".c3d");
			
			// Start/end coordinates
			// For some reason, X and Y are reversed...
			blockY = levelData.read();
			blockX = (LEVEL_SIZE_X-1) - levelData.read();
			blockZ = levelData.read();
			endY = levelData.read();
			endX = (LEVEL_SIZE_X-1) - levelData.read();
			endZ = levelData.read();
			
			// Data is RLE compressed, so decompress into a flat array
			byte[] uncompressed = new byte[768];
			for (int p = 0; p < 768; ) {
				int rB = levelData.read();
				if (rB==0x91) {
					// Compressed run
					byte b = (byte)levelData.read();
					int l = levelData.read();
					if (l == 0) l = 256;
					while (l-- > 0) {
						uncompressed[p++] = b;
					}
				} else {
					// Plain byte
					uncompressed[p++] = (byte)rB;
				}
			}
			
			// Expand the level data bytes into the world array
			for (int o=0, x=(LEVEL_SIZE_X-1); x>=0; x--) {
				for (int y=0; y<LEVEL_SIZE_Y; y++, o++) {
					for (int z=0, checkFactor=1; z<LEVEL_SIZE_Z; z++, checkFactor<<=1) {
						int levelFactor = uncompressed[o];	
						if ((checkFactor&levelFactor)!=0) {
							crateWorld[x][y][z] = 1;
						} else {
							crateWorld[x][y][z] = 0;
						}
					}
				}
			}
		
			// Mark the start and end blocks in the world
			crateWorld[blockX][blockY][blockZ] = 2;
			crateWorld[endX][endY][endZ] = 2;
			
			// Reset the viewing angle
			viewAngle = 0;
			rotateLevel(0);
			
			levelData.close();
		} catch (IOException ex) { }
	}
	
	void loadLevel(int number) {
		loadLevel("level" + (1 + number));
	}

	protected void keyPressed(int keyCode) {
		crateWorld[blockX][blockY][blockZ] = 0;

		int keyAction = getGameAction(keyCode);
		int blockXTest = 0;
		int blockYTest = 0;

		if (keyAction == Canvas.RIGHT) {
			blockYTest=1;
		} else if (keyAction == Canvas.LEFT) {
			blockYTest=-1;
		} else if (keyAction == Canvas.UP) {
			blockXTest=1;
		} else if (keyAction == Canvas.DOWN) {
			blockXTest=-1;
		} else if (keyAction == Canvas.GAME_A) {
			rotateLevel(-1);
		} else if (keyAction == Canvas.GAME_B) {
			rotateLevel(+1);
		} else if (keyAction == Canvas.FIRE) {
			heldPush = true;
		}


		if (heldPush && pushableBlockExists(blockX+blockXTest,blockY+blockYTest,blockZ)) {
			int moveStatus = canBeMoved(blockX+blockXTest,blockY+blockYTest,blockZ,blockXTest,blockYTest,true);
			if ((moveStatus&1)!=0) {
				int moveX;
				int moveY;
				int moveZ;
				moveX = blockX+2*blockXTest;
				moveY = blockY+2*blockYTest;
				moveZ = blockZ;

				if ((moveStatus&2)!=0) {
					moveZ++;
				}
				if ((moveStatus&4)!=0) {
					moveZ--;
				}

				crateWorld[moveX][moveY][moveZ]=1;
				crateWorld[blockX+blockXTest][blockY+blockYTest][blockZ]=0;

				// Make crate drift away downwards
				if (moveZ>0 && crateWorld[moveX][moveY][moveZ-1]==0) {
					
					// Temporarily move us into the final position
					blockX += blockXTest;
					blockY += blockYTest;
					if (crateWorld[blockX][blockY][blockZ] == 0) {
						crateWorld[blockX][blockY][blockZ] = 2;
					}
					
					// Animate dropping the block
					do {
						crateWorld[moveX][moveY][moveZ]=0;
						moveZ--;
						crateWorld[moveX][moveY][moveZ]=1;
						repaint();
						if (moveZ==0) {
							crateWorld[moveX][moveY][moveZ]=0;	// Destroy block that has fallen off the world
							break;
						} else {
							serviceRepaints();
							try {
								Thread.sleep(100L);
							} catch (InterruptedException interruptedException) { }
						}
					} while (moveZ>0 && crateWorld[moveX][moveY][moveZ-1]==0);
					
					// Remove us from the world again
					if (crateWorld[blockX][blockY][blockZ] == 2) {
						crateWorld[blockX][blockY][blockZ] = 0;
					}
					blockX -= blockXTest;
					blockY -= blockYTest;
				}
			}
		}

		int moveStatus = canBeMoved(blockX,blockY,blockZ,blockXTest,blockYTest,false);

		if ((moveStatus&1)!=0) {
			blockX+=blockXTest;
			blockY+=blockYTest;
			if ((moveStatus&2)!=0) {
				blockZ++;
			}
			if ((moveStatus&4)!=0) {
				blockZ--;
			}
		}

		crateWorld[blockX][blockY][blockZ] = 2;
		
		repaint();
		
		if (blockX==endX && blockY==endY && blockZ==(endZ+1)) {
			serviceRepaints();
			try {
				Thread.sleep(500L);
			} catch (InterruptedException interruptedException) { }
			listener.commandAction(List.SELECT_COMMAND, this);
		}
	}


	protected void keyReleased(int keyCode) {
		int keyAction = getGameAction(keyCode);
		if (keyAction == Canvas.FIRE) {
			heldPush = false;
		}
	}

	private boolean pushableBlockExists(int x,int y,int z) {
		if (x>=0 && x<WORLD_WIDTH && y>=0 && y<WORLD_WIDTH && z>=0 && z<WORLD_HEIGHT) {
			if (crateWorld[x][y][z]==1) {
				return true;
			} else {
				return false;
			}
		} else {
			return false;
		}
	}

	void rotateLevel(int direction) {
		
		renderMinX = WORLD_WIDTH - 1;
		renderMaxX = 0;
		renderMinY = WORLD_WIDTH - 1;
		renderMaxY = 0;
		
		int[][] rotateLevel;
		rotateLevel = new int[WORLD_WIDTH][WORLD_WIDTH];
		for (int z=0;z<8;z++) {
			for (int x=0;x<WORLD_WIDTH;x++) {
				for (int y=0;y<WORLD_WIDTH;y++) {
					rotateLevel[x][y]=crateWorld[x][y][z];
				}
			}
			for (int x=0;x<WORLD_WIDTH;x++) { for (int y=0;y<WORLD_WIDTH;y++) {
				if (direction < 0) {
					crateWorld[x][y][z]=rotateLevel[(WORLD_WIDTH-1)-y][x];
				} else if (direction > 0) {
					crateWorld[x][y][z]=rotateLevel[y][(WORLD_WIDTH-1)-x];
				} else {
					crateWorld[x][y][z]=rotateLevel[x][y];
				}
				if (crateWorld[x][y][z] != 0) {
					if (x < renderMinX) renderMinX = x;
					if (x > renderMaxX) renderMaxX = x;
					if (y < renderMinY) renderMinY = y;
					if (y > renderMaxY) renderMaxY = y;
				}
			}}
		}
		if (direction < 0) {
			int tempY = blockY;
			blockY = (WORLD_WIDTH-1)-blockX;
			blockX = tempY;
			tempY = endY;
			endY = (WORLD_WIDTH-1)-endX;
			endX = tempY;
			viewAngle++;
		} else if (direction > 0) {
			int tempX = blockX;
			blockX = (WORLD_WIDTH-1)-blockY;
			blockY = tempX;
			tempX = endX;
			endX = (WORLD_WIDTH-1)-endY;
			endY = tempX;
			viewAngle--;
		}
		viewAngle &= 3;
		
		// Pad the rendered area by one block to allow blocks pushed off the world to be drawn
		if (renderMinX > 0) --renderMinX;
		if (renderMaxX < WORLD_WIDTH - 1) ++renderMaxX;
		if (renderMinY > 0) --renderMinY;
		if (renderMaxY < WORLD_WIDTH - 1) ++renderMaxY;
	}
	

	protected int canBeMoved(int oldX, int oldY, int oldZ, int dX, int dY, boolean isMover) {
		int oldXTest = oldX+dX;
		int oldYTest = oldY+dY;
		int oldZTest = oldZ;
		int canMove = 0;
		int shiftZ = 0;

		if (oldXTest>=0 && oldXTest<WORLD_WIDTH && oldYTest>=0 && oldYTest<WORLD_WIDTH && oldZTest>=0 && oldZTest<=8) {
			if (crateWorld[oldXTest][oldYTest][oldZTest]==0) {
				if (oldZTest>0) {
					if (crateWorld[oldXTest][oldYTest][oldZTest-1]!=0 || isMover) {
						canMove=1;
					} else {
						if (oldZTest>1) {
							if (crateWorld[oldXTest][oldYTest][oldZTest-2]!=0) {
								canMove = 1;
								shiftZ = 4; // Fall down
							}
						}
					}
				} else {
					canMove=1;
				}
			} else if (crateWorld[oldX][oldY][oldZTest+1]==0 && crateWorld[oldXTest][oldYTest][oldZTest+1]==0 && !isMover) {
				canMove = 1;
				shiftZ = 2; // Move up
			}

		}

		if (isMover && crateWorld[oldX][oldY][oldZ-1]==0) {
			canMove = 0;
		}

		return canMove+shiftZ;

	}


	protected void paint(Graphics g) {
		g.setColor(0);
		g.fillRect(0,0,scrWidth,scrHeight);
		for (int z=0; z<=8; z++) {
			for (int x=renderMaxX; x>=renderMinX; x--) {
				for (int y=renderMaxY; y>=renderMinY; y--) {
					

					if (crateWorld[x][y][z]!=0) {

						int oX = blockX - x;
						int oY = blockY - y;
						int oZ = blockZ - z;
						int realX, realY;
						
						if (useLargeImages) {
							realX = scrXCentre + oX * 6 + oY * -6;
							realY = scrYCentre + oX * 3 + oY * 3 + oZ * 7;
						} else {
							realX = scrXCentre + oX * 4 + oY * -4;
							realY = scrYCentre + oX * 2 + oY * 2 + oZ * 4;
						}
					
						if (realX>-6 && realX<scrWidth+6 && realY>-6 && realY<scrHeight+6) {


						if (crateWorld[x][y][z]==1) {
							g.drawImage(crate[viewAngle], realX, realY, Graphics.VCENTER | Graphics.HCENTER);
						} else if (crateWorld[x][y][z]==2) {
							g.drawImage(mover[viewAngle], realX, realY, Graphics.VCENTER | Graphics.HCENTER);
						}
						
						}

						
					}
				}
			}
		}
	}
}