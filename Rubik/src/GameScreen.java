import java.util.Random;
import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;

public final class GameScreen extends Canvas implements Runnable {
	
	int scrWidth = getWidth();
	int scrHeight = getHeight();
	
	int scrXCentre = this.scrWidth / 2;
	int scrYCentre = this.scrHeight / 2;
	
	int rotateY = 0;
	int rotateX = 0;
	
	int rotateDY = 0;
	int rotateDX = 0;
	
	Graphics buffer;
	Image bufferImage;
	
	int selectedFace;
	int selectedStickerX;	
	int selectedStickerY;
	int cursorVisible;
	
	int cameraDistance = 350;
	
	int sliceRotateAxis = 0;
	int sliceRotateIndex = 0;
	int sliceRotateAmount = 0;
	
	boolean fillTriangles = true;
	
	boolean fireHeld = false;
	
	int[] trigTableQuarter = new int[] { 
		  0,   6,  13,  19,  25,  31,  38,  44,  50,  56,  62,  69,  75,  81,  87,  92,
		 98, 104, 110, 116, 121, 127, 132, 137, 143, 148, 153, 158, 163, 168, 172, 177,
		182, 186, 190, 194, 198, 202, 206, 210, 213, 217, 220, 223, 226, 229, 232, 235,
		237, 239, 241, 243, 245, 247, 249, 250, 251, 252, 253, 254, 255, 255, 256, 256
	};
	
	int[] trigTable = new int[256];
	
	int viewportSize;
	
	final static int FACE_RIGHT = 0;
	final static int FACE_LEFT = 1;
	final static int FACE_BOTTOM = 2;
	final static int FACE_TOP = 3;
	final static int FACE_BACK = 4;
	final static int FACE_FRONT = 5;
	
	long[][] faceNormals = new long[][] {
		{ -256L,    0L,    0L },
		{  256L,    0L,    0L },
		{    0L, -256L,    0L },
		{    0L,  256L,    0L },
		{    0L,    0L, -256L },
		{    0L,    0L,  256L }
	};
	
	// Maps the axis of each face (for placing stickers) to an x-z index (0-2) and direction (-1 or +1)
	int[][][] faceAxes = new int[][][] {
		{ { 2, -1 }, { 1, +1 }, { 0, -1 }, },
		{ { 2, +1 }, { 1, +1 }, { 0, +1 }, },
		{ { 0, +1 }, { 2, -1 }, { 1, -1 }, },
		{ { 0, +1 }, { 2, +1 }, { 1, +1 }, },
		{ { 0, +1 }, { 1, +1 }, { 2, -1 }, },
		{ { 0, -1 }, { 1, +1 }, { 2, +1 }, }
	};
	
	long[] rotatedNormal = new long[3];
	
	long[][] cubeRotateMatrix = new long[3][3];
	long[][] sliceRotateMatrix = new long[3][3];
	
	long[][] rotateYMatrix = new long[3][3];
	long[][] rotateXMatrix = new long[3][3];
	long[][] rotateSMatrix = new long[3][3];
	
	int[][][] cubeStickers = new int[6][3][3];
	int[][][][] cubeLocations = new int[6][3][3][3];
	
	int[] faceFromAngleRY = new int[] { FACE_FRONT, FACE_LEFT, FACE_BACK, FACE_RIGHT };
	int[] faceFromAngleRX = new int[] { -1, FACE_BOTTOM, -1, FACE_TOP };
	
	int[] stickerPalette = new int[] {
		0x009B48, // RIGHT (Green)
		0x0046AD, // LEFT (Blue)
		0xFFFFFF, // BOTTOM (White)
		0xFFD500, // TOP (Yellow)
		0xFF5800, // BACK (Orange)
		0xB71234  // FRONT (Red)
	};
	
	int maxQuadCount = 64;
	
	int[][] zBuffer = new int[this.maxQuadCount][2];
	int[][] quadList = new int[this.maxQuadCount][9];
	int quadListIndex = 0;
	
	long[][] quadVertices = new long[4][3];
	long[][] quadVerticesTransformed = new long[4][3];
	
	public GameScreen() {
		if (this.scrWidth < this.scrHeight) {
			this.viewportSize = this.scrWidth * 256;
		} else {
			this.viewportSize = this.scrHeight * 256;
		}
		
		this.bufferImage = Image.createImage(this.scrWidth, this.scrHeight);
		this.buffer = this.bufferImage.getGraphics();
		
		// Unpack trig table
		for (int angle = 0; angle < 64; angle++) {
			this.trigTable[angle] = this.trigTableQuarter[angle];
			this.trigTable[angle + 64] = this.trigTableQuarter[63 - angle];
			this.trigTable[angle + 128] = -this.trigTableQuarter[angle];
			this.trigTable[angle + 192] = -this.trigTableQuarter[63 - angle];
		}
		
		// Turn face axes into cube locations for quick lookup later
		for (int faceIndex = 0; faceIndex < 6; ++faceIndex) {
			
			// Target axes for the vertices based on which side of the cube we're drawing
			int x = faceAxes[faceIndex][0][0];
			int y = faceAxes[faceIndex][1][0];
			int z = faceAxes[faceIndex][2][0];
			
			int xd = faceAxes[faceIndex][0][1];
			int yd = faceAxes[faceIndex][1][1];
			int zd = faceAxes[faceIndex][2][1];
			
			int stickerZ = -1;
    		
			for (int stickerX = -1; stickerX <= +1; stickerX++) {
				for (int stickerY = -1; stickerY <= +1; stickerY++) {
					
					// Set the default sticker colour
					this.cubeStickers[faceIndex][stickerX + 1][stickerY + 1] = faceIndex;
					
					// Set the cube locations
					this.cubeLocations[faceIndex][stickerX + 1][stickerY + 1][x] = stickerX * xd;
					this.cubeLocations[faceIndex][stickerX + 1][stickerY + 1][y] = stickerY * yd;
					this.cubeLocations[faceIndex][stickerX + 1][stickerY + 1][z] = stickerZ * zd;
				}
			}
		}
	}
	
	Thread thread;
	boolean threadRunning = true;
	long lastTickTime;
	
	protected void showNotify() {
		this.lastTickTime = System.currentTimeMillis();
		this.threadRunning = true;
		this.thread = new Thread(this);
		this.thread.start();
	}
	
	protected void hideNotify() {
		this.threadRunning = false;
	}
	
	public final void run() {
		while (this.threadRunning) {
			
			// Basic update and repaint
			tick(System.currentTimeMillis());
			repaint();
			
			// Is there a shuffle pending?
			if (this.shufflesPending > 0 && this.sliceRotateAmount == 0) {
				serviceRepaints();
				shuffleSlice();
				--this.shufflesPending;
			}
			
			try {
				Thread.sleep(10);
			} catch (InterruptedException interruptedException) {}
		}
	}
	
	void rotateFaceStickers(int face, int amount) {
		// Rotate the stickers on a face
		int swap;
		
		while (amount > 0) {
			// Corners
			swap = this.cubeStickers[face][0][0];
			this.cubeStickers[face][0][0] = this.cubeStickers[face][0][2];
			this.cubeStickers[face][0][2] = this.cubeStickers[face][2][2];
			this.cubeStickers[face][2][2] = this.cubeStickers[face][2][0];
			this.cubeStickers[face][2][0] = swap;
			// Edges
			swap = this.cubeStickers[face][1][0];
			this.cubeStickers[face][1][0] = this.cubeStickers[face][0][1];
			this.cubeStickers[face][0][1] = this.cubeStickers[face][1][2];
			this.cubeStickers[face][1][2] = this.cubeStickers[face][2][1];
			this.cubeStickers[face][2][1] = swap;
			--amount;
		}
		
		while (amount < 0) {
			// Corners
			swap = this.cubeStickers[face][0][0];
			this.cubeStickers[face][0][0] = this.cubeStickers[face][2][0];
			this.cubeStickers[face][2][0] = this.cubeStickers[face][2][2];
			this.cubeStickers[face][2][2] = this.cubeStickers[face][0][2];
			this.cubeStickers[face][0][2] = swap;
			// Edges
			swap = this.cubeStickers[face][1][0];
			this.cubeStickers[face][1][0] = this.cubeStickers[face][2][1];
			this.cubeStickers[face][2][1] = this.cubeStickers[face][1][2];
			this.cubeStickers[face][1][2] = this.cubeStickers[face][0][1];
			this.cubeStickers[face][0][1] = swap;
			++amount;
		}
	}
	
	void rotateStickers(int axis, int index, int amount) {
		// Do we need to rotate the face stickers?
		if (index != 0) {
			switch (axis) {
				case 0: // X
					if (index < 0) {
						rotateFaceStickers(FACE_LEFT, +amount);
					} else if (index > 0) {
						rotateFaceStickers(FACE_RIGHT, -amount);
					}
					break;
				case 1: // Y
					if (index < 0) {
						rotateFaceStickers(FACE_TOP, +amount);
					} else if (index > 0) {
						rotateFaceStickers(FACE_BOTTOM, -amount);
					}
					break;
				case 2: // Z
					if (index < 0) {
						rotateFaceStickers(FACE_FRONT, +amount);
					} else if (index > 0) {
						rotateFaceStickers(FACE_BACK, -amount);
					}
					break;
			}
		}
		// Now move the edge stickers
		int swap;
		switch (axis) {
			case 0: // X
				while (amount > 0) {
					for (int i = 0; i < 3; ++i) {
						swap = this.cubeStickers[FACE_FRONT][1 - index][2 - i];
						this.cubeStickers[FACE_FRONT][1 - index][2 - i] = this.cubeStickers[FACE_BOTTOM][index + 1][i];
						this.cubeStickers[FACE_BOTTOM][index + 1][i] = this.cubeStickers[FACE_BACK][index + 1][i];
						this.cubeStickers[FACE_BACK][index + 1][i] = this.cubeStickers[FACE_TOP][index + 1][i];
						this.cubeStickers[FACE_TOP][index + 1][i] = swap;
					}
					--amount;
				}
				while (amount < 0) {
					for (int i = 0; i < 3; ++i) {
						swap = this.cubeStickers[FACE_FRONT][1 - index][2 - i];
						this.cubeStickers[FACE_FRONT][1 - index][2 - i] = this.cubeStickers[FACE_TOP][index + 1][i];
						this.cubeStickers[FACE_TOP][index + 1][i] = this.cubeStickers[FACE_BACK][index + 1][i];
						this.cubeStickers[FACE_BACK][index + 1][i] = this.cubeStickers[FACE_BOTTOM][index + 1][i];
						this.cubeStickers[FACE_BOTTOM][index + 1][i] = swap;
					}
					++amount;
				}
				break;
			case 1: // Y
				while (amount > 0) {
					for (int i = 0; i < 3; ++i) {
						swap = this.cubeStickers[FACE_FRONT][i][index + 1];
						this.cubeStickers[FACE_FRONT][i][index + 1] = this.cubeStickers[FACE_LEFT][i][index + 1];
						this.cubeStickers[FACE_LEFT][i][index + 1] = this.cubeStickers[FACE_BACK][i][index + 1];
						this.cubeStickers[FACE_BACK][i][index + 1] = this.cubeStickers[FACE_RIGHT][i][index + 1];
						this.cubeStickers[FACE_RIGHT][i][index + 1] = swap;
					}
					--amount;
				}
				while (amount < 0) {
					for (int i = 0; i < 3; ++i) {
						swap = this.cubeStickers[FACE_FRONT][i][index + 1];
						this.cubeStickers[FACE_FRONT][i][index + 1] = this.cubeStickers[FACE_RIGHT][i][index + 1];
						this.cubeStickers[FACE_RIGHT][i][index + 1] = this.cubeStickers[FACE_BACK][i][index + 1];
						this.cubeStickers[FACE_BACK][i][index + 1] = this.cubeStickers[FACE_LEFT][i][index + 1];
						this.cubeStickers[FACE_LEFT][i][index + 1] = swap;
					}
					++amount;
				}
				break;
			case 2: // Z
				while (amount > 0) {
					for (int i = 0; i < 3; ++i) {
						swap = this.cubeStickers[FACE_RIGHT][1 - index][i];
						this.cubeStickers[FACE_RIGHT][1 - index][i] = this.cubeStickers[FACE_BOTTOM][2 - i][1 - index];
						this.cubeStickers[FACE_BOTTOM][2 - i][1 - index] = this.cubeStickers[FACE_LEFT][index + 1][2 - i];
						this.cubeStickers[FACE_LEFT][index + 1][2 - i] = this.cubeStickers[FACE_TOP][i][index + 1];
						this.cubeStickers[FACE_TOP][i][index + 1] = swap;
					}
					--amount;
				}
				while (amount < 0) {
					for (int i = 0; i < 3; ++i) {
						swap = this.cubeStickers[FACE_RIGHT][1 - index][i];
						this.cubeStickers[FACE_RIGHT][1 - index][i] = this.cubeStickers[FACE_TOP][i][index + 1];
						this.cubeStickers[FACE_TOP][i][index + 1] = this.cubeStickers[FACE_LEFT][index + 1][2 - i];
						this.cubeStickers[FACE_LEFT][index + 1][2 - i] = this.cubeStickers[FACE_BOTTOM][2 - i][1 - index];
						this.cubeStickers[FACE_BOTTOM][2 - i][1 - index] = swap;
					}
					++amount;
				}
				break;
		}
	}
	
	void rotatePoleH(int direction) {
		if (this.sliceRotateAmount != 0) return;
		this.sliceRotateAxis = -1;
		this.sliceRotateIndex = 0;
		int poleFrontFace = this.faceFromAngleRY[((((this.rotateY + 32) & 255)) / 64) & 3];
		switch (poleFrontFace) {
			case FACE_FRONT:
			case FACE_BACK:
				this.sliceRotateAxis = 2; // Rotate around Z
				this.sliceRotateIndex = this.selectedStickerY * this.faceAxes[this.selectedFace][2][1];
				break;
			case FACE_LEFT:
			case FACE_RIGHT:
				this.sliceRotateAxis = 0; // Rotate around X
				this.sliceRotateIndex = this.selectedStickerX;
				break;
		}
		if (this.sliceRotateAxis >= 0) {
			direction *= this.faceAxes[poleFrontFace][this.sliceRotateAxis][1];
			rotateStickers(this.sliceRotateAxis, this.sliceRotateIndex, direction);
			this.sliceRotateAmount = -63 * direction;
		}
	}
	
	void rotateSelectedStickerH(int direction) {
		if (this.sliceRotateAmount != 0) return;
		this.sliceRotateAxis = 1; // Rotate around Y
		switch (this.selectedFace) {
			case FACE_FRONT:
			case FACE_BACK:
			case FACE_LEFT:
			case FACE_RIGHT:
				this.sliceRotateIndex = this.selectedStickerY;
				break;
			case FACE_TOP:
				// Special case for the pole
				if (this.selectedStickerX == 0 || this.selectedStickerY == 0) {
					rotatePoleH(-direction);
					return;
				}
				this.sliceRotateIndex = -1;
				break;
			case FACE_BOTTOM:
				// Special case for the pole
				if (this.selectedStickerX == 0 || this.selectedStickerY == 0) {
					rotatePoleH(+direction);
					return;
				}
				this.sliceRotateIndex = +1;
				break;
		}
		rotateStickers(this.sliceRotateAxis, this.sliceRotateIndex, direction);
		this.sliceRotateAmount = -63 * direction;
	}
	
	void rotatePolV(int direction) {
		if (this.sliceRotateAmount != 0) return;
		this.sliceRotateAxis = -1;
		this.sliceRotateIndex = 0;
		int poleFrontFace = this.faceFromAngleRY[((((this.rotateY + 32) & 255)) / 64) & 3];
		switch (poleFrontFace) {
			case FACE_FRONT:
			case FACE_BACK:
				this.sliceRotateAxis = 0; // Rotate around X
				break;
			case FACE_LEFT:
			case FACE_RIGHT:
				this.sliceRotateAxis = 2; // Rotate around Z
				break;
		}
		if (this.sliceRotateAxis >= 0) {
			direction *= this.faceAxes[poleFrontFace][this.sliceRotateAxis][1];
			rotateStickers(this.sliceRotateAxis, this.sliceRotateIndex, direction);
			this.sliceRotateAmount = -63 * direction;
		}
	}
	
	void rotateSelectedStickerV(int direction) {
		if (this.sliceRotateAmount != 0) return;
		this.sliceRotateAxis = -1;
		switch (this.selectedFace) {
			case FACE_FRONT:
			case FACE_BACK:
				this.sliceRotateAxis = 0; // Rotate around X
				break;
			case FACE_LEFT:
			case FACE_RIGHT:
				this.sliceRotateAxis = 2; // Rotate around Z
				break;
			case FACE_TOP:
			case FACE_BOTTOM:
				if (this.selectedStickerX == 0 || this.selectedStickerY == 0) {
					rotatePolV(direction);
					return;
				}
				break;
		}
		if (this.sliceRotateAxis >= 0) {
			// Look up the index of what to rotate based on the sticker location
			this.sliceRotateIndex = this.cubeLocations[this.selectedFace][this.selectedStickerX + 1][this.selectedStickerY + 1][this.sliceRotateAxis];
			direction *= this.faceAxes[this.selectedFace][this.sliceRotateAxis][1];
			rotateStickers(this.sliceRotateAxis, this.sliceRotateIndex, direction);
			this.sliceRotateAmount = -63 * direction;
		}
	}
	
	void rotateSelectedStickerR(int direction) {
		if (this.sliceRotateAmount != 0) return;
		this.sliceRotateAxis = -1;
		switch (this.selectedFace) {
			case FACE_LEFT:
			case FACE_RIGHT:
				this.sliceRotateAxis = 0;
				break;
			case FACE_TOP:
			case FACE_BOTTOM:
				this.sliceRotateAxis = 1;
				break;
			case FACE_FRONT:
			case FACE_BACK:
				this.sliceRotateAxis = 2;
				break;			
		}
		if (this.sliceRotateAxis >= 0) {
			switch (this.selectedFace) {
				case FACE_LEFT:
				case FACE_TOP:
				case FACE_FRONT:
					this.sliceRotateIndex = -1;
					break;
				case FACE_RIGHT:
				case FACE_BOTTOM:
				case FACE_BACK:
					direction *= -1;
					this.sliceRotateIndex = +1;
					break;
			}
			rotateStickers(this.sliceRotateAxis, this.sliceRotateIndex, direction);
			this.sliceRotateAmount = -63 * direction;
		}
	}
	
	final void tick(long currentTime) {
		
		if (this.fireHeld && this.cursorVisible == 0) this.cursorVisible = 1;
		
		// Update rotation amount
		for (; this.lastTickTime < currentTime; this.lastTickTime += 10L) {
			
			// Freely rotate around the Y axis
			this.rotateY = (this.rotateY + this.rotateDY) & 255;
			
			// Limit rotation around the X axis
			if (this.rotateDX != 0) {
				int rX = (this.rotateX + this.rotateDX);
				if (rX > 127) rX -= 256;
				if (rX >= -64 && rX < 64) {
					this.rotateX = rX & 255;
				}
			}
			
			if (this.sliceRotateAmount > 0) this.sliceRotateAmount--;
			if (this.sliceRotateAmount < 0) this.sliceRotateAmount++;
			
			// Speed up slice rotation when shuffling
			if (this.shufflesPending > 0) {
				for (int i = 0; i <= this.shufflesPending / 10; ++i) {
					if (this.sliceRotateAmount > 0) this.sliceRotateAmount--;
					if (this.sliceRotateAmount < 0) this.sliceRotateAmount++;
				}
			}
			
			if (this.cursorVisible > 0 && !this.fireHeld) this.cursorVisible--;
		}
		
		// Handle face selection
		this.selectedFace = this.faceFromAngleRX[((((this.rotateX + 32) & 255)) / 64) & 3];
		if (this.selectedFace == -1) {
			// Not the top or bottom
			this.selectedFace = this.faceFromAngleRY[((((this.rotateY + 32) & 255)) / 64) & 3];
			this.selectedStickerX = ((this.rotateY - 32) & 63) / 24 - 1;
			this.selectedStickerY = ((this.rotateX - 32) & 63) / 24 - 1;
		} else {
			// Either top or bottom
			switch (selectedFace) {
				case FACE_TOP:
					if (sin(this.rotateX) < -240) {
						// Tilted too far, select the midpoint
						this.selectedStickerX = 0;
						this.selectedStickerY = 0;
					} else {
						// Select the sticker closest to the screen
						this.selectedStickerX = -sin(this.rotateY);
						this.selectedStickerY = -cos(this.rotateY);
					}
					break;
				case FACE_BOTTOM:
					if (sin(this.rotateX) > +240) {
						// Tilted too far, select the midpoint
						this.selectedStickerX = 0;
						this.selectedStickerY = 0;
					} else {
						// Select the sticker closest to the screen
						this.selectedStickerX = sin(-this.rotateY);
						this.selectedStickerY = cos(-this.rotateY);
					}
					break;
				default:
					this.selectedStickerX = 0;
					this.selectedStickerY = 0;
					break;
			}
			this.selectedStickerX /= 128;
			this.selectedStickerY /= 128;
			if (this.selectedStickerX < 0) this.selectedStickerX = -1;
			if (this.selectedStickerX > 0) this.selectedStickerX = +1;
			if (this.selectedStickerY < 0) this.selectedStickerY = -1;
			if (this.selectedStickerY > 0) this.selectedStickerY = +1;
		}
	}
	
	final int sin(int angle) {
		return this.trigTable[angle & 255];
	}
	
	final int cos(int angle) {
		return sin(angle + 64);
	}
	
	void quicksort (int[][] a, int lo, int hi) {
		int i=lo, j=hi, h;
		int x=a[(lo+hi)/2][1];
		do {
			while (a[i][1]<x) i++;
			while (a[j][1]>x) j--;
			if (i<=j) {
				for (int s=0; s<2; s++) {
					h=a[i][s]; a[i][s]=a[j][s]; a[j][s]=h;
				}
				i++; j--;
			}
		} while (i<=j);

		if (lo<j) quicksort(a, lo, j);
		if (i<hi) quicksort(a, i, hi);
	}
	
	protected final void paint(Graphics paramGraphics) {
		Graphics graphics = paramGraphics;
		(paramGraphics = this.buffer).setColor(0);
		paramGraphics.fillRect(0, 0, this.scrWidth, this.scrHeight);
		this.quadListIndex = 0;
		
		// Build the base cube rotation matrix
		buildMatrixRX(this.rotateX, this.rotateXMatrix);
		buildMatrixRY(this.rotateY, this.rotateYMatrix);
		multiplyMatrix(this.rotateYMatrix, this.rotateXMatrix, this.cubeRotateMatrix);
		
		// If there's a slice rotation happening, calculate its rotation matrix too
		if (this.sliceRotateAxis >= 0) {
			switch (sliceRotateAxis) {
				case 0:
					buildMatrixRX(this.sliceRotateAmount, this.rotateSMatrix);
					break;
				case 1:
					buildMatrixRY(this.sliceRotateAmount, this.rotateSMatrix);
					break;
				case 2:
					buildMatrixRZ(this.sliceRotateAmount, this.rotateSMatrix);
					break;
			}
			multiplyMatrix(this.rotateSMatrix, this.cubeRotateMatrix, this.sliceRotateMatrix);
		}
		
		int x = 0;
		int y = 0;
		int z = 0;
		int xd = 0;
		int yd = 0;
		int zd = 0;
		
		int cursorX = -1;
		int cursorY = -1;
		
		boolean sliceIsRotating = false;

		for (int faceIndex = 0; faceIndex < 6; ++faceIndex) {
			
			// Target axes for the vertices based on which side of the cube we're drawing
			x = faceAxes[faceIndex][0][0];
			y = faceAxes[faceIndex][1][0];
			z = faceAxes[faceIndex][2][0];
			
			xd = faceAxes[faceIndex][0][1];
			yd = faceAxes[faceIndex][1][1];
			zd = faceAxes[faceIndex][2][1];
			
			int stickerZ = -100;
			
			for (int stickerX = -1; stickerX <= +1; stickerX++) {
				
				int stickerLeft = stickerX * 64 - 26;
				int stickerRight = stickerX * 64 + 26;
				
				for (int stickerY = -1; stickerY <= +1; stickerY++) {
					
					int stickerBottom = stickerY * 64 - 26;
					int stickerTop = stickerY * 64 + 26;
					
					// Pre-generate the world coordinates
					this.quadVertices[0][x] = stickerLeft * xd;
					this.quadVertices[0][y] = stickerBottom * yd;
					this.quadVertices[0][z] = stickerZ * zd;
					
					this.quadVertices[1][x] = stickerLeft * xd;
					this.quadVertices[1][y] = stickerTop * yd;
					this.quadVertices[1][z] = stickerZ * zd;
					
					this.quadVertices[2][x] = stickerRight * xd;
					this.quadVertices[2][y] = stickerTop * yd;
					this.quadVertices[2][z] = stickerZ * zd;
					
					this.quadVertices[3][x] = stickerRight * xd;
					this.quadVertices[3][y] = stickerBottom * yd;
					this.quadVertices[3][z] = stickerZ * zd;
					
					// Is this sticker on a slice that's currently rotating?
					if (this.sliceRotateAxis >= 0 && this.sliceRotateAmount != 0) {
						sliceIsRotating = this.cubeLocations[faceIndex][stickerX + 1][stickerY + 1][this.sliceRotateAxis] == this.sliceRotateIndex;
					} else {
						sliceIsRotating = false;
					}
					
					for (int i = 0; i < 4; i++) {
						transformVertex(this.quadVertices[i], this.quadVerticesTransformed[i], sliceIsRotating ? this.sliceRotateMatrix : this.cubeRotateMatrix);
						this.quadVerticesTransformed[i][2] += this.cameraDistance;
					}
					
					transformVertex(this.faceNormals[faceIndex], this.rotatedNormal, sliceIsRotating ? this.sliceRotateMatrix : this.cubeRotateMatrix);
					
					int stickerColour = this.stickerPalette[this.cubeStickers[faceIndex][stickerX + 1][stickerY + 1]];
					{
						int shade = (int)((this.rotatedNormal[2] + 256) / 2);
						
						int b = ((stickerColour & 0xFF) * shade) / 256;
						stickerColour >>= 8;
						int g = ((stickerColour & 0xFF) * shade) / 256;
						stickerColour >>= 8;
						int r = ((stickerColour & 0xFF) * shade) / 256;
						
						if (r < 0) r = 0;
						if (g < 0) g = 0;
						if (b < 0) b = 0;
						if (r > 255) r = 255;
						if (g > 255) g = 255;
						if (b > 255) b = 255;
						
						stickerColour = (r << 16) + (g << 8) + b;
					}
					
					// Project to the screen and enqueue the quad
					if (quadVerticesTransformed[0][2] > 0 && quadVerticesTransformed[1][2] > 0 && quadVerticesTransformed[2][2] > 0 && quadVerticesTransformed[3][2] > 0) {
						
						int depth = 0;
						for (int i = 0; i < 4; i++) {
							long projectZ = quadVerticesTransformed[i][2] * 256L;
							quadVerticesTransformed[i][0] = this.scrXCentre + quadVerticesTransformed[i][0] * this.viewportSize / projectZ;
							quadVerticesTransformed[i][1] = this.scrYCentre + quadVerticesTransformed[i][1] * this.viewportSize / projectZ;
							depth += (int)quadVerticesTransformed[i][2];
						}
						
						int x0 = (int)quadVerticesTransformed[0][0];
						int y0 = (int)quadVerticesTransformed[0][1];
						int x1 = (int)quadVerticesTransformed[1][0];
						int y1 = (int)quadVerticesTransformed[1][1];
						int x2 = (int)quadVerticesTransformed[2][0];
						int y2 = (int)quadVerticesTransformed[2][1];
						int x3 = (int)quadVerticesTransformed[3][0];
						int y3 = (int)quadVerticesTransformed[3][1];
						
						// Store in the queue if the quad is front-facing
						if ((x1 - x0) * (y2 - y0) - (y1 - y0) * (x2 - x0) > 0) {
							this.quadList[this.quadListIndex][0] = x0;
							this.quadList[this.quadListIndex][1] = y0;
							this.quadList[this.quadListIndex][2] = x1;
							this.quadList[this.quadListIndex][3] = y1;
							this.quadList[this.quadListIndex][4] = x2;
							this.quadList[this.quadListIndex][5] = y2;
							this.quadList[this.quadListIndex][6] = x3;
							this.quadList[this.quadListIndex][7] = y3;
							this.quadList[this.quadListIndex][8] = stickerColour;
							this.zBuffer[this.quadListIndex][0] = this.quadListIndex;
							this.zBuffer[this.quadListIndex][1] = depth;
							this.quadListIndex++;
						}
						
						// Is it the selected sticker?
						if (cursorVisible > 0 && sliceRotateAmount == 0 && faceIndex == this.selectedFace && stickerX == this.selectedStickerX && stickerY == this.selectedStickerY) {
							this.quadVertices[0][x] = stickerX * 64 * xd;
							this.quadVertices[0][y] = stickerY * 64 * yd;
							this.quadVertices[0][z] = stickerZ * zd;
							transformVertex(this.quadVertices[0], this.quadVerticesTransformed[0], sliceIsRotating ? this.sliceRotateMatrix : this.cubeRotateMatrix);
							this.quadVerticesTransformed[0][2] += this.cameraDistance;
							long projectZ = quadVerticesTransformed[0][2] * 256L;
							cursorX = (int)(this.scrXCentre + quadVerticesTransformed[0][0] * this.viewportSize / projectZ);
							cursorY = (int)(this.scrYCentre + quadVerticesTransformed[0][1] * this.viewportSize / projectZ);
						}
					}
				}
			}
		}

		if (this.quadListIndex > 0) {
			quicksort(this.zBuffer, 0, this.quadListIndex - 1);
			
			for (int i = quadListIndex - 1; i >= 0; --i) {
				int j = this.zBuffer[i][0];
				paramGraphics.setColor(this.quadList[j][8]);
				drawQuad(paramGraphics, this.quadList[j][0], this.quadList[j][1], this.quadList[j][2], this.quadList[j][3], this.quadList[j][4], this.quadList[j][5], this.quadList[j][6], this.quadList[j][7]);
			}
		}
		
		if (cursorVisible > 0 && sliceRotateAmount == 0) {
			
			int cursorSize = viewportSize / 8192;
			if (cursorSize < 3) cursorSize = 3;
			if (cursorSize > 20) cursorSize = 20;
			
			paramGraphics.setColor(0);
			for (int i = -1; i <= +1; ++i) {
				paramGraphics.drawLine(cursorX - cursorSize - 1, cursorY + i, cursorX + cursorSize + 1, cursorY + i);
				paramGraphics.drawLine(cursorX + i, cursorY - cursorSize - 1, cursorX + i, cursorY + cursorSize + 1);
			}
			
			paramGraphics.setColor(this.stickerPalette[this.cubeStickers[this.selectedFace][this.selectedStickerX + 1][this.selectedStickerY + 1]]);
			paramGraphics.drawLine(cursorX - cursorSize, cursorY, cursorX + cursorSize, cursorY);
			paramGraphics.drawLine(cursorX, cursorY - cursorSize, cursorX, cursorY + cursorSize);
		}
		
		graphics.drawImage(this.bufferImage, 0, 0, 20);
	}
	
	final void transformVertex(long[] vertexIn, long[] vertexOut, long[][] matrix) {
		for (int b = 0; b < 3; b++) {
			vertexOut[b] = (vertexIn[0] * matrix[0][b] + vertexIn[1] * matrix[1][b] + vertexIn[2] * matrix[2][b]) / 256L;
		}
	}
	
	final void buildMatrixRX(int angle, long[][] matrix) {
		matrix[0][0] = 256;
		matrix[0][1] = 0;
		matrix[0][2] = 0;
		
		matrix[1][0] = 0;
		matrix[1][1] = cos(angle);
		matrix[1][2] = -sin(angle);
		
		matrix[2][0] = 0;
		matrix[2][1] = sin(angle);
		matrix[2][2] = cos(angle);
	}
	
	final void buildMatrixRY(int angle, long[][] matrix) {
		matrix[0][0] = cos(angle);
		matrix[0][1] = 0;
		matrix[0][2] = sin(angle);
		
		matrix[1][0] = 0;
		matrix[1][1] = 256;
		matrix[1][2] = 0;
		
		matrix[2][0] = -sin(angle);
		matrix[2][1] = 0;
		matrix[2][2] = cos(angle);
	}
	
	final void buildMatrixRZ(int angle, long[][] matrix) {
		matrix[0][0] = cos(angle);
		matrix[0][1] = -sin(angle);
		matrix[0][2] = 0;
		
		matrix[1][0] = sin(angle);
		matrix[1][1] = cos(angle);
		matrix[1][2] = 0;
		
		matrix[2][0] = 0;
		matrix[2][1] = 0;
		matrix[2][2] = 256;
	}
	
	/*final void buildMatrixRAxis(int angle, long x, long y, long z, long[][] matrix) {
		
		long s = sin(angle);
		long c = cos(angle);
		
		long ic = 256L - c;
		
		matrix[0][0] = ((x * x * ic) / 65536L) + c;
		matrix[0][1] = ((x * y * ic) / 65536L) - (z * s) / 256L;
		matrix[0][2] = ((x * z * ic) / 65536L) + (y * s) / 256L;
		
		matrix[1][0] = ((x * y * ic) / 65536L) + (z * s) / 256L;
		matrix[1][1] = ((y * y * ic) / 65536L) + c;
		matrix[1][2] = ((y * z * ic) / 65536L) - (x * s) / 256L;
		
		matrix[2][0] = ((x * z * ic) / 65536L) - (y * s) / 256L;
		matrix[2][1] = ((y * z * ic) / 65536L) + (x * s) / 256L;
		matrix[2][2] = ((z * z * ic) / 65536L) + c;
	}*/
	
	final void multiplyMatrix(long[][] matrixA, long[][] matrixB, long[][] matrixOut) {
		for (int b = 0; b < 3; b++) {
			for (int b1 = 0; b1 < 3; b1++) {
				matrixOut[b][b1] = (matrixA[b][0] * matrixB[0][b1] + matrixA[b][1] * matrixB[1][b1] + matrixA[b][2] * matrixB[2][b1]) / 256L;
			}
		}
	}
	
	protected final void keyPressed(int keyCode) {
		int gameAction = getGameAction(keyCode);
		if (gameAction == Canvas.LEFT) {
			if (this.fireHeld) {
				// Rotate slice
				rotateSelectedStickerH(-1);
			} else {
				this.rotateDY = -1;
			}
		}  else if (gameAction == Canvas.RIGHT) {
			if (this.fireHeld) {
				// Rotate slice
				rotateSelectedStickerH(+1);
			} else {
				this.rotateDY = +1;
			}
		} else if (gameAction == Canvas.UP) {
			if (this.fireHeld) {
				// Rotate slice
				rotateSelectedStickerV(-1);
			} else {
				this.rotateDX = +1;
			}
		} else if (gameAction == Canvas.DOWN) {
			if (this.fireHeld) {
				// Rotate slice
				rotateSelectedStickerV(+1);
			} else {
				this.rotateDX = -1;
			}
		} else if (gameAction == Canvas.FIRE) {
			this.fireHeld = true;
			this.cursorVisible = 1;
		} else if (gameAction == Canvas.GAME_A) {
			rotateSelectedStickerR(+1);
		} else if (gameAction == Canvas.GAME_B) {
			rotateSelectedStickerR(-1);
		}
		if (this.cursorVisible > 0) {
			if (this.shufflesPending > 0) {
				this.cursorVisible = 0;
			} else {
				this.cursorVisible = 500;
			}
		}
	}
	
	protected final void keyReleased(int keyCode) {
		int gameAction = getGameAction(keyCode);
		if (gameAction == Canvas.UP || gameAction == Canvas.DOWN) {
			this.rotateDX = 0;
		} else if (gameAction == Canvas.LEFT || gameAction == Canvas.RIGHT) {
			this.rotateDY = 0;
		} else if (gameAction == Canvas.FIRE) {
			this.fireHeld = false;
		}
	}
	
	/*protected final void drawTriangle(Graphics g, int x0, int y0, int x1, int y1, int x2, int y2) {
		
		g.drawLine(x0, y0, x1, y1);
		g.drawLine(x0, y0, x2, y2);
		g.drawLine(x2, y2, x1, y1);
		
		if (this.fillTriangles) {
			
			int s;
			if (y2 < y1) {
				s = x1; x1 = x2; x2 = s;
				s = y1; y1 = y2; y2 = s;
			}
			if (y2 < y0) {
				s = x0; x0 = x2; x2 = s;
				s = y0; y0 = y2; y2 = s;
			}
			if (y1 < y0) {
				s = x0; x0 = x1; x1 = s;
				s = y0; y0 = y1; y1 = s;
			}
			
			if (y2 != y0) {
			
				int dx02 = (x2 - x0) << 16;
				int dy02 = y2 - y0;
				int m02 = dx02 / dy02;
				
				int i02 = 0;
				if (y1 != y0) {
					
					int dx01 = (x1 - x0) << 16;
					int dy01 = y1 - y0;
					int m01 = dx01 / dy01;
					
					for (int y = y0; y < y1; y++) {
						if (y >= 0 && y < this.scrHeight) {
							int s0 = x0 + ((i02 * m01) >> 16);
							int s1 = x0 + ((i02 * m02) >> 16);
							g.drawLine(s0, y, s1, y);
						}
						i02++;
					}
				}
				
				int i12 = 0;
				if (y2 != y1) {
					
					int dx12 = (x2 - x1) << 16;
					int dy12 = y2 - y1;
					int m12 = dx12 / dy12;
					
					for (int y = y1; y < y2; y++) {
						if (y >= 0 && y < this.scrHeight) {
							int s0 = x1 + ((i12 * m12) >> 16);
							int s1 = x0 + ((i02 * m02) >> 16);
							g.drawLine(s0, y, s1, y);
						}
						i02++;
						i12++;
					}
				}
			}
		}
	}*/
	
	protected final void drawQuad(Graphics g, int x0, int y0, int x1, int y1, int x2, int y2, int x3, int y3) {
		
		// Stroke
		g.drawLine(x0, y0, x1, y1);
		g.drawLine(x1, y1, x2, y2);
		g.drawLine(x2, y2, x3, y3);
		g.drawLine(x3, y3, x0, y0);
		
		// If not filling, bail out
		if (!this.fillTriangles) return;
		
		// Rotate points so that (x0, y0) is at the top
		int s;
		for (int r = 0; r < 3 && (y1 < y0 || y2 < y0 || y3 < y0); ++r) {
			s = x0; x0 = x1; x1 = x2; x2 = x3; x3 = s;
			s = y0; y0 = y1; y1 = y2; y2 = y3; y3 = s;
		}
		
		// Calculate slopes of the four sides
		int dx01 = (x1 - x0) << 16;
		int dy01 = y1 - y0;
		int m01 = 0;
		if (dy01 != 0) m01 = dx01 / dy01;
		
		int dx03 = (x3 - x0) << 16;
		int dy03 = y3 - y0;
		int m03 = 0;
		if (dy03 != 0) m03 = dx03 / dy03;
		
		int dx12 = (x2 - x1) << 16;
		int dy12 = y2 - y1;
		int m12 = 0;
		if (dy12 != 0) m12 = dx12 / dy12;
		
		int dx23 = (x3 - x2) << 16;
		int dy23 = y3 - y2;
		int m23 = 0;
		if (dy23 != 0) m23 = dx23 / dy23;
		
		// Progress counters for the three portions of each quad
		int i0 = 0;
		int i1 = 0;
		int i2 = 0;
		
		// Position + left/right bounds of each scanline
		int y, a, b;
		
		// The points of the quad can lie in one of four orders from top to bottom:
		//     0, 1, 2, 3
		//     0, 1, 3, 2
		//     0, 3, 1, 2
		//     0, 3, 2, 1
		
		if (y3 > y1 || y3 > y2) {
			// 0, 1, ?, ?
			
			// 0->1
			for (y = y0; y < y1; y++, i0++) {
				if (y >= 0 && y < this.scrHeight) {
					a = x0 + ((i0 * m01) >> 16);
					b = x0 + ((i0 * m03) >> 16);
					g.drawLine(a, y, b, y);
				}
			}
			
			if (y2 < y3) {
				// 0, 1, 2, 3
				
				// 1->2
				for (y = y1; y < y2; y++, i0++, i1++) {
					if (y >= 0 && y < this.scrHeight) {
						a = x0 + ((i0 * m03) >> 16);
						b = x1 + ((i1 * m12) >> 16);
						g.drawLine(a, y, b, y);
					}
				}
				
				// 2->3
				for (y = y2; y < y3; y++, i0++, i2++) {
					if (y >= 0 && y < this.scrHeight) {
						a = x0 + ((i0 * m03) >> 16);
						b = x2 + ((i2 * m23) >> 16);
						g.drawLine(a, y, b, y);
					}
				}
				
			} else {
				// 0, 1, 3, 2
				
				// 1->3
				for (y = y1; y < y3; y++, i0++, i1++) {
					if (y >= 0 && y < this.scrHeight) {
						a = x0 + ((i0 * m03) >> 16);
						b = x1 + ((i1 * m12) >> 16);
						g.drawLine(a, y, b, y);
					}
				}
				
				// 3->2
				for (y = y3; y < y2; y++, i1++, i2++) {
					if (y >= 0 && y < this.scrHeight) {
						a = x1 + ((i1 * m12) >> 16);
						b = x3 + ((i2 * m23) >> 16);
						g.drawLine(a, y, b, y);
					}
				}
			}
			
		} else {
			// 0, 3, ?, ?
			
			// 0->3
			for (y = y0; y < y3; y++, i0++) {
				if (y >= 0 && y < this.scrHeight) {
					a = x0 + ((i0 * m01) >> 16);
					b = x0 + ((i0 * m03) >> 16);
					g.drawLine(a, y, b, y);
				}
			}
			
			if (y1 < y2) {
				// 0, 3, 1, 2
				
				// 3->1
				for (y = y3; y < y1; y++, i0++, i1++) {
					if (y >= 0 && y < this.scrHeight) {
						a = x0 + ((i0 * m01) >> 16);
						b = x3 + ((i1 * m23) >> 16);
						g.drawLine(a, y, b, y);
					}
				}
				
				// 1->2
				for (y = y1; y < y2; y++, i1++, i2++) {
					if (y >= 0 && y < this.scrHeight) {
						a = x3 + ((i1 * m23) >> 16);
						b = x1 + ((i2 * m12) >> 16);
						g.drawLine(a, y, b, y);
					}
				}
				
			} else {
				// 0, 3, 2, 1
				
				// 3->2
				for (y = y3; y < y2; y++, i0++, i1++) {
					if (y >= 0 && y < this.scrHeight) {
						a = x0 + ((i0 * m01) >> 16);
						b = x3 + ((i1 * m23) >> 16);
						g.drawLine(a, y, b, y);
					}
				}
				
				// 2->1
				for (y = y2; y < y1; y++, i0++, i2++) {
					if (y >= 0 && y < this.scrHeight) {
						a = x0 + ((i0 * m01) >> 16);
						b = x2 + ((i2 * m12) >> 16);
						g.drawLine(a, y, b, y);
					}
				}
			}
		}
	}
	
	Random shuffler;
	int shufflesPending = 0;
	
	void shuffle() {
		if (this.shufflesPending > 0) {
			this.shufflesPending = 0;
		} else {
			this.fireHeld = false;
			this.shufflesPending = 25;
			this.cursorVisible = 0;
		}
	}
	
	void shuffleSlice() {
		if (this.sliceRotateAmount == 0) {
			if (this.shuffler == null) {
				this.shuffler = new Random(System.currentTimeMillis());
			}
			this.sliceRotateAxis = (this.shuffler.nextInt() & 255) % 3;
			this.sliceRotateIndex = ((this.shuffler.nextInt() & 255) % 3) - 1;
			int direction = (this.shuffler.nextInt() & 2) - 1;
			rotateStickers(this.sliceRotateAxis, this.sliceRotateIndex, direction);
			this.sliceRotateAmount = -63 * direction;
		}
	}
	
	void select() {
		if (!this.fireHeld && this.shufflesPending == 0) {
			this.fireHeld = true;
			this.cursorVisible = 1;
		} else {
			this.fireHeld = false;
			this.cursorVisible = 0;
		}
	}
}
