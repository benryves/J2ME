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
	
	Thread thread;
	
	int cameraDistance = 350;
	
	int sliceRotateAmount = 0;
	int sliceRotateAxis = 0;
	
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
	
	long[][] faceNormals = new long[][] { { 0L, 0L, -256L }, { 0L, 0L, 256L }, { -256L, 0L, 0L }, { 256L, 0L, 0L }, { 0L, -256L, 0L }, { 0L, 256L, 0L } };
	long[] rotatedNormal = new long[3];
	
	long[][] cubeRotateMatrix = new long[3][3];
	long[][] sliceRotateMatrix = new long[3][3];
	
	long[][] rotateYMatrix = new long[3][3];
	long[][] rotateXMatrix = new long[3][3];
	
	long lastTickTime = System.currentTimeMillis();
	
	int[][][] cubeStickers = new int[6][3][3];
	
	int[] faceFromAngleRY = new int[] { 0, 2, 1, 3 };
	
	int[] stickerPalette = new int[] { 0xFFFFFF, 0x000099, 0x009900, 0xFFFF66, 0xFF6633, 0xCC0000 };
	
	int maxTriangleCount = 256;
	
	int[][] zBuffer = new int[this.maxTriangleCount][2];
	int[][] triangleList = new int[this.maxTriangleCount][7];	
	int triangleListIndex = 0;
	
	long[][] quadVertices = new long[4][3];
	long[][] quadVerticesTransformed = new long[4][3];
	
	long[][] triangleVertices = new long[3][3];
	
	public GameScreen() {
		if (this.scrWidth < this.scrHeight) {
			this.viewportSize = this.scrWidth * 256;
		} else {
			this.viewportSize = this.scrHeight * 256;
		} 
		this.bufferImage = Image.createImage(this.scrWidth, this.scrHeight);
		this.buffer = this.bufferImage.getGraphics();
		for (int b1 = 0; b1 < 64; b1++) {
			this.trigTable[b1] = this.trigTableQuarter[b1];
			this.trigTable[b1 + 64] = this.trigTableQuarter[63 - b1];
			this.trigTable[b1 + 128] = -this.trigTableQuarter[b1];
			this.trigTable[b1 + 192] = -this.trigTableQuarter[63 - b1];
		} 
		Random random = new Random();
		int b2;
		for (b2 = 1; b2 < 7; b2++) {
			for (int b = 0; b < 9; b++) {
				boolean bool = false;
				while (!bool) {
					int i = Math.abs(random.nextInt()) % 3;
					int j = Math.abs(random.nextInt()) % 3;
					int k = Math.abs(random.nextInt()) % 6;
					if (this.cubeStickers[k][i][j] == 0) {
						this.cubeStickers[k][i][j] = b2;
						bool = true;
					} 
				} 
			} 
		} 
		for (b2 = 0; b2 < 6; b2++) {
			for (int b = 0; b < 3; b++) {
				for (int b3 = 0; b3 < 3; b3++)
					this.cubeStickers[b2][b][b3] = this.cubeStickers[b2][b][b3] - 1; 
			} 
		} 
		this.thread = new Thread(this);
		this.thread.start();
	}
	
	public final void run() {
		while (true) {
			tick(System.currentTimeMillis());
			repaint();
			try {
				Thread.sleep(1L);
			} catch (InterruptedException interruptedException) {}
		} 
	}
	
	final void rotateSliceY(int paramInt) {
		int[] arrayOfInt = { this.cubeStickers[0][0][paramInt], this.cubeStickers[0][1][paramInt], this.cubeStickers[0][2][paramInt] };
		int b;
		for (b = 0; b < 3; b++) {
			for (int b1 = 0; b1 < 3; b1++)
				this.cubeStickers[this.faceFromAngleRY[b]][b1][paramInt] = this.cubeStickers[this.faceFromAngleRY[b + 1]][b1][paramInt]; 
		} 
		for (b = 0; b < 3; b++)
			this.cubeStickers[3][b][paramInt] = arrayOfInt[b]; 
		if (paramInt != 1) {
			b = 4;
			if (paramInt == 2)
				b = 5; 
			int[][] arrayOfInt1 = new int[3][3];
			for (int b1 = 0; b1 < 2; b1++) {
				for (int b2 = 0; b2 < 3; b2++) {
					for (int b3 = 0; b3 < 3; b3++) {
						if (b1 == 0) {
							arrayOfInt1[b2][b3] = this.cubeStickers[b][b2][b3];
						} else if (paramInt == 2) {
							this.cubeStickers[b][2 - b3][b2] = arrayOfInt1[b2][b3];
						} else {
							this.cubeStickers[b][b3][2 - b2] = arrayOfInt1[b2][b3];
						} 
					} 
				} 
			} 
		} 
	}
	
	final void tick(long currentTime) {
		for (long l = this.lastTickTime; l < currentTime; l += 15L) {
			
			// Allow unlimited rotation around the axes
			this.rotateY = (this.rotateY + this.rotateDY) & 255;
			this.rotateX = (this.rotateX + this.rotateDX) & 255;
			
			if (this.sliceRotateAmount > 0) this.sliceRotateAmount--;
			if (this.sliceRotateAmount < 0) this.sliceRotateAmount++;
		} 
		this.lastTickTime = currentTime;
	}
	
	final int sin(int angle) {
		return this.trigTable[angle & 255];
	}
	
	final int cos(int angle) {
		return sin(angle + 64);
	}
	
	final void queueSticker(long[][] vertices, int colour) {
		int b;
		for (b = 0; b < 3; b++) {
			for (int b1 = 0; b1 < 3; b1++) {
				this.triangleVertices[b][b1] = vertices[b][b1]; 
			}
		} 
		projectAndQueueTriangle(this.triangleVertices, colour);
		
		for (b = 0; b < 3; b++) {
			for (int b1 = 0; b1 < 3; b1++) {
				this.triangleVertices[b][b1] = vertices[(b + 1) % 4][b1]; 
			}
		} 
		for (b = 0; b < 3; b++) {
			long l = this.triangleVertices[1][b];
			this.triangleVertices[1][b] = this.triangleVertices[2][b];
			this.triangleVertices[2][b] = l;
		} 
		projectAndQueueTriangle(this.triangleVertices, colour);
	}
	
	protected final void queueTriangle(int x0, int y0, int x1, int y1, int x2, int y2, int depth, int colour) {
		if ((x1 - x0) * (y2 - y0) - (y1 - y0) * (x2 - x0) > 0) {
			this.triangleList[this.triangleListIndex][0] = x0;
			this.triangleList[this.triangleListIndex][1] = y0;
			this.triangleList[this.triangleListIndex][2] = x1;
			this.triangleList[this.triangleListIndex][3] = y1;
			this.triangleList[this.triangleListIndex][4] = x2;
			this.triangleList[this.triangleListIndex][5] = y2;
			this.triangleList[this.triangleListIndex][6] = colour;
			this.zBuffer[this.triangleListIndex][0] = this.triangleListIndex;
			this.zBuffer[this.triangleListIndex][1] = depth;
			this.triangleListIndex++;
		}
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
	
	protected final void projectAndQueueTriangle(long[][] vertices, int colour) {
		long l1 = vertices[1][0] - vertices[0][0];
		long l2 = vertices[1][1] - vertices[0][1];
		long l3 = vertices[2][0] - vertices[0][0];
		long l4 = vertices[2][1] - vertices[0][1];
		long dotProduct = l2 * l3 - l1 * l4;
		int depth = 0;
		if (vertices[0][2] > 0L && vertices[1][2] > 0L && vertices[2][2] > 0L) {
			for (int i = 0; i < 3; i++) {
				long z = vertices[i][2] * 256L;
				vertices[i][0] = this.scrXCentre - vertices[i][0] * this.viewportSize / z;
				vertices[i][1] = this.scrYCentre - vertices[i][1] * this.viewportSize / z;
				depth += (int)vertices[i][2];
			} 
			queueTriangle((int)vertices[0][0], (int)vertices[0][1], (int)vertices[1][0], (int)vertices[1][1], (int)vertices[2][0], (int)vertices[2][1], depth, colour);
		} 
	}
	
	protected final void paint(Graphics paramGraphics) {
		Graphics graphics = paramGraphics;
		(paramGraphics = this.buffer).setColor(0);
		paramGraphics.fillRect(0, 0, this.scrWidth, this.scrHeight);
		this.triangleListIndex = 0;
		
		
		buildMatrixRX(this.rotateX, this.rotateXMatrix);
		buildMatrixRY(this.rotateY, this.rotateYMatrix);
		multiplyMatrix(this.rotateYMatrix, this.rotateXMatrix, this.cubeRotateMatrix);
		
		if (this.sliceRotateAmount != 0) {
			if (this.sliceRotateAxis == 0) {
				buildMatrixRY(this.rotateY + this.sliceRotateAmount, this.rotateYMatrix);
			} else {
				buildMatrixRX(this.rotateX + this.sliceRotateAmount, this.rotateXMatrix);
			} 
			multiplyMatrix(this.rotateYMatrix, this.rotateXMatrix, this.sliceRotateMatrix);
		} 
		
		this.selectedFace = this.faceFromAngleRY[((((this.rotateY + 32) & 255)) >> 6) & 3];
		this.selectedStickerX = ((this.rotateY - 32) & 63) / 24;
		
		paramGraphics.setColor(0xFFFFFF);
		this.rotateX = this.rotateX & 255;
		
		if (this.rotateX < 32 || this.rotateX > 224) {
			this.selectedStickerY = ((this.rotateX - 32) & 63) / 24;
		} else if (this.rotateX > 192) {
			this.selectedStickerY = 0;
		} else {
			this.selectedStickerY = 2;
		} 

		int faceIndex = 0;
		int stickerZ;
		while (faceIndex < 6) {
			for (int faceSide = -1; faceSide <= +1; faceSide += 2)
			{
				stickerZ = faceSide * 100;
				for (int stickerX = -1; stickerX <= +1; stickerX++) {
					int i5 = stickerX;
					if ((faceIndex == 2) || (faceIndex == 3)) {
						i5 *= -1;
					}
					i5++;
					
					int stickerLeft = faceSide * stickerX * 64 - 26;
					int stickerRight = faceSide * stickerX * 64 + 26;
					
					for (int stickerY = -1; stickerY <= +1; stickerY++) {
						
						boolean i9 = false;
						if (this.sliceRotateAmount != 0) {
							i9 = true;
							if ((this.sliceRotateAxis != 0) || ((stickerY + 1 != this.selectedStickerY) && ((this.selectedStickerY != 0) || (faceIndex != 4)) && ((this.selectedStickerY != 2) || (faceIndex != 5)))) {
								i9 = false;
							}
						}

						if (i9) {
							transformVertex(this.faceNormals[faceIndex], this.rotatedNormal, this.sliceRotateMatrix);
						} else {
							transformVertex(this.faceNormals[faceIndex], this.rotatedNormal, this.cubeRotateMatrix);
						}
						
						int stickerTop = stickerY * 64 - 26;
						int stickerBottom = stickerY * 64 + 26;
						
						this.quadVertices[0][0] = stickerLeft;
						this.quadVertices[0][1] = stickerTop;
						this.quadVertices[0][2] = stickerZ;
						
						this.quadVertices[1][0] = stickerLeft;
						this.quadVertices[1][1] = stickerBottom;
						this.quadVertices[1][2] = stickerZ;
						
						this.quadVertices[2][0] = stickerRight;
						this.quadVertices[2][1] = stickerTop;
						this.quadVertices[2][2] = stickerZ;
						
						this.quadVertices[3][0] = stickerRight;
						this.quadVertices[3][1] = stickerBottom;
						this.quadVertices[3][2] = stickerZ;
						int i12 = 4;
						if ((faceIndex == 2) || (faceIndex == 3)) {
							i12 = 0;
						}
						long l1;
						while (i12 < 4) {
							l1 = this.quadVertices[i12][0];
							this.quadVertices[i12][0] = this.quadVertices[i12][2];
							this.quadVertices[i12][2] = l1;
							i12++;
						}
						if ((faceIndex == 4) || (faceIndex == 5)) {
							for (i12 = 0; i12 < 4; i12++) {
								l1 = this.quadVertices[i12][1];
								this.quadVertices[i12][1] = this.quadVertices[i12][2];
								this.quadVertices[i12][2] = l1;
							}
						}
						if ((faceIndex == 0) || (faceIndex == 3) || (faceIndex == 5)) {
							for (i12 = 0; i12 < 3; i12++)
							{
								l1 = this.quadVertices[1][i12];
								this.quadVertices[1][i12] = this.quadVertices[2][i12];
								this.quadVertices[2][i12] = l1;
							}
						}
						for (int i = 0; i < 4; i++) {
							if (i9) {
								transformVertex(this.quadVertices[i], this.quadVerticesTransformed[i], this.sliceRotateMatrix);
							} else {
								transformVertex(this.quadVertices[i], this.quadVerticesTransformed[i], this.cubeRotateMatrix);
							}
							this.quadVerticesTransformed[i][2] += this.cameraDistance;
						}
						
						int stickerColour = this.stickerPalette[this.cubeStickers[faceIndex][i5][(stickerY + 1)]];
						if ((faceIndex != this.selectedFace) || (i5 != this.selectedStickerX) || (stickerY + 1 != this.selectedStickerY))
						{
							int shade = (int)(256L + this.rotatedNormal[2]) / 2;
							
							int b = (stickerColour & 0xFF) - shade;
							stickerColour >>= 8;
							int g = (stickerColour & 0xFF) - shade;
							stickerColour >>= 8;
							int r = (stickerColour & 0xFF) - shade;
							
							if (r < 0) r = 0;
							if (g < 0) g = 0;
							if (b < 0) b = 0;
							if (r > 255) r = 255;
							if (g > 255) g = 255;
							if (b > 255) b = 255;
							
							stickerColour = (r << 16) + (g << 8) + b;
						}
						queueSticker(this.quadVerticesTransformed, stickerColour);
					}
				}
				faceIndex++;
			}
		}

		quicksort(this.zBuffer, 0, this.triangleListIndex - 1);
		
		for (int i = triangleListIndex - 1; i >= 0; --i) {
			int j = this.zBuffer[i][0];
			paramGraphics.setColor(this.triangleList[j][6]);
			drawTriangle(paramGraphics, this.triangleList[j][0], this.triangleList[j][1], this.triangleList[j][2], this.triangleList[j][3], this.triangleList[j][4], this.triangleList[j][5]);
		} 
		graphics.drawImage(this.bufferImage, 0, 0, 20);
	}
	
	final void transformVertex(long[] vertexIn, long[] vertexOut, long[][] matrix) {
		for (int b = 0; b < 3; b++) {
			vertexOut[b] = (vertexIn[0] * matrix[0][b] + vertexIn[1] * matrix[1][b] + vertexIn[2] * matrix[2][b]) / 256L; 
		}
	}
	
	final void buildMatrixRX(int angle, long[][] matrix) {
		matrix[0][0] = 256L;
		matrix[0][1] = 0L;
		matrix[0][2] = 0L;
		
		matrix[1][0] = 0L;
		matrix[1][1] = cos(angle);
		matrix[1][2] = -sin(angle);
		
		matrix[2][0] = 0L;
		matrix[2][1] = sin(angle);
		matrix[2][2] = cos(angle);
	}
	
	final void buildMatrixRY(int angle, long[][] matrix) {
		matrix[0][0] = cos(angle);
		matrix[0][1] = 0L;
		matrix[0][2] = sin(angle);
		
		matrix[1][0] = 0L;
		matrix[1][1] = 256L;
		matrix[1][2] = 0L;
		
		matrix[2][0] = -sin(angle);
		matrix[2][1] = 0L;
		matrix[2][2] = cos(angle);
	}
	
	final void buildMatrixRAxis(int angle, long x, long y, long z, long[][] matrix) {
		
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
	}
	
	final void multiplyMatrix(long[][] matrixA, long[][] matrixB, long[][] matrixOut) {
		for (int b = 0; b < 3; b++) {
			for (int b1 = 0; b1 < 3; b1++) {
				matrixOut[b][b1] = (matrixA[b][0] * matrixB[0][b1] + matrixA[b][1] * matrixB[1][b1] + matrixA[b][2] * matrixB[2][b1]) / 256L; 
			}
		}
	}
	
	protected final void keyPressed(int keyCode) {
		if (this.sliceRotateAmount == 0) {
			int gameAction = getGameAction(keyCode);
			if (gameAction == Canvas.GAME_A)
				return; 
			if (gameAction == Canvas.GAME_B) {
				this.fillTriangles = !this.fillTriangles;
				return;
			} 
			if (gameAction == Canvas.LEFT) {
				if (this.fireHeld) {
					rotateSliceY(this.selectedStickerY);
					this.sliceRotateAmount = -63;
					this.sliceRotateAxis = 0;
					return;
				} 
				this.rotateDY = 1;
				return;
			} 
			if (gameAction == Canvas.RIGHT) {
				if (this.fireHeld) {
					for (int i = 0; i < 3; i++) {
						rotateSliceY(this.selectedStickerY); 
					}
					this.sliceRotateAmount = 63;
					this.sliceRotateAxis = 0;
					return;
				} 
				this.rotateDY = -1;
				return;
			} 
			if (gameAction == Canvas.UP) {
				this.rotateDX = -1;
				return;
			} 
			if (gameAction == Canvas.DOWN) {
				this.rotateDX = 1;
				return;
			} 
			if (gameAction == Canvas.FIRE)
				this.fireHeld = true; 
		} 
	}
	
	protected final void keyReleased(int keyCode) {
		int gameAction = getGameAction(keyCode);
		if (gameAction == Canvas.UP || gameAction == Canvas.DOWN) {
			this.rotateDX = 0;
			return;
		} 
		if (gameAction == Canvas.LEFT || gameAction == Canvas.RIGHT) {
			this.rotateDY = 0;
			return;
		} 
		if (gameAction != Canvas.GAME_A) {
			if (gameAction == Canvas.GAME_B)
				return; 
			if (gameAction == Canvas.FIRE)
				this.fireHeld = false; 
		} 
	}
	
	protected final void drawTriangle(Graphics paramGraphics, int paramInt1, int paramInt2, int paramInt3, int paramInt4, int paramInt5, int paramInt6) {
		paramGraphics.drawLine(paramInt1, paramInt2, paramInt3, paramInt4);
		paramGraphics.drawLine(paramInt1, paramInt2, paramInt5, paramInt6);
		paramGraphics.drawLine(paramInt5, paramInt6, paramInt3, paramInt4);
		
		if (this.fillTriangles) {
			if (paramInt6 < paramInt4) {
				int n = paramInt3;
				paramInt3 = paramInt5;
				paramInt5 = n;
				n = paramInt4;
				paramInt4 = paramInt6;
				paramInt6 = n;
			} 
			if (paramInt6 < paramInt2) {
				int n = paramInt1;
				paramInt1 = paramInt5;
				paramInt5 = n;
				n = paramInt2;
				paramInt2 = paramInt6;
				paramInt6 = n;
			} 
			if (paramInt4 < paramInt2) {
				int n = paramInt1;
				paramInt1 = paramInt3;
				paramInt3 = n;
				n = paramInt2;
				paramInt2 = paramInt4;
				paramInt4 = n;
			} 
			int i = 0;
			int j = 0;
			int k = paramInt5 - paramInt1 << 16;
			int m;
			if ((m = paramInt6 - paramInt2) != 0)
				j = k / m; 
			if (paramInt2 != paramInt4) {
				int n = paramInt3 - paramInt1 << 16;
				int i1 = paramInt4 - paramInt2;
				int i2 = 0;
				if (i1 != 0)
					i2 = n / i1; 
				for (int i3 = paramInt2; i3 < paramInt4; i3++) {
					i = i3 - paramInt2;
					if (i3 >= 0 && i3 < this.scrHeight) {
						int i4 = paramInt1 + (i * i2 >> 16);
						int i5 = paramInt1 + (i * j >> 16);
						paramGraphics.drawLine(i4, i3, i5, i3);
					} 
				} 
			} 
			if (paramInt6 != paramInt4) {
				int n = paramInt5 - paramInt3 << 16;
				int i1 = paramInt6 - paramInt4;
				int i2 = 0;
				if (i1 != 0)
					i2 = n / i1; 
				for (int i3 = paramInt4; i3 < paramInt6; i3++) {
					int i4 = i3 - paramInt4;
					i++;
					if (i3 >= 0 && i3 < this.scrHeight) {
						int i5 = paramInt3 + (i4 * i2 >> 16);
						int i6 = paramInt1 + (i * j >> 16);
						paramGraphics.drawLine(i5, i3, i6, i3);
					} 
				} 
			} 
		} 
	}
}
