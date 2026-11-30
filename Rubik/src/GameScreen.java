import java.util.Random;
import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;

public final class GameScreen extends Canvas implements Runnable {
	
	int scrWidth = getWidth();
	int scrHeight = getHeight();
	
	int scrXCentre = this.scrWidth / 2;
	int scrYCentre = this.scrHeight / 2;
	
	int e = 0;
	
	int f = 0;
	
	int g = 0;
	
	int h = 0;
	
	Graphics buffer;
	Image bufferImage;
	
	int k;
	
	int l;
	
	int m;
	
	Thread thread;
	
	int o = 90;
	int p = 0;
	int q = 0;
	
	boolean r = true;
	
	boolean s = false;
	
	int[] trigTableQuarter = new int[] { 
			0, 3, 6, 9, 12, 15, 18, 21, 24, 28, 
			31, 34, 37, 40, 43, 46, 48, 51, 54, 57, 
			60, 63, 65, 68, 71, 73, 76, 78, 81, 83, 
			85, 88, 90, 92, 94, 96, 98, 100, 102, 104, 
			106, 108, 109, 111, 112, 114, 115, 117, 118, 119, 
			120, 121, 122, 123, 124, 124, 125, 126, 126, 127, 
			127, 127, 127, 127 };
	
	int[] trigTable = new int[256];
	
	int v;
	
	long[][] w = new long[][] { { 0L, 0L, -256L }, { 0L, 0L, 256L }, { -256L, 0L, 0L }, { 256L, 0L, 0L }, { 0L, -256L, 0L }, { 0L, 256L, 0L } };
	
	long[] x = new long[3];
	
	long[][] y = new long[3][3];
	
	long[][] z = new long[3][3];
	
	long[][] A = new long[3][3];
	
	long[][] B = new long[3][3];
	
	long C = System.currentTimeMillis();
	
	int[][][] D = new int[6][3][3];
	
	int[] E = new int[] { 0, 2, 1, 3 };
	
	int[] F = new int[] { 0xFFFFFF, 0x000099, 0x009900, 0xFFFF66, 0xFFFF66, 0xCC0000 };
	
	int G = 256;
	
	int[][] zBuffer = new int[this.G][2];
	int[][] triangleList = new int[this.G][7];	
	int triangleListIndex = 0;
	
	long[][] K = new long[4][3];
	
	long[][] L = new long[4][3];
	
	long[][] M = new long[3][3];
	
	public GameScreen() {
		if (this.scrWidth < this.scrHeight) {
			this.v = this.scrWidth << 8;
		} else {
			this.v = this.scrHeight << 8;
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
					if (this.D[k][i][j] == 0) {
						this.D[k][i][j] = b2;
						bool = true;
					} 
				} 
			} 
		} 
		for (b2 = 0; b2 < 6; b2++) {
			for (int b = 0; b < 3; b++) {
				for (int b3 = 0; b3 < 3; b3++)
					this.D[b2][b][b3] = this.D[b2][b][b3] - 1; 
			} 
		} 
		this.thread = new Thread(this);
		this.thread.start();
	}
	
	public final void run() {
		while (true) {
			a(System.currentTimeMillis());
			repaint();
			try {
				Thread.sleep(1L);
			} catch (InterruptedException interruptedException) {}
		} 
	}
	
	final void a(int paramInt) {
		int[] arrayOfInt = { this.D[0][0][paramInt], this.D[0][1][paramInt], this.D[0][2][paramInt] };
		int b;
		for (b = 0; b < 3; b++) {
			for (int b1 = 0; b1 < 3; b1++)
				this.D[this.E[b]][b1][paramInt] = this.D[this.E[b + 1]][b1][paramInt]; 
		} 
		for (b = 0; b < 3; b++)
			this.D[3][b][paramInt] = arrayOfInt[b]; 
		if (paramInt != 1) {
			b = 4;
			if (paramInt == 2)
				b = 5; 
			int[][] arrayOfInt1 = new int[3][3];
			for (int b1 = 0; b1 < 2; b1++) {
				for (int b2 = 0; b2 < 3; b2++) {
					for (int b3 = 0; b3 < 3; b3++) {
						if (b1 == 0) {
							arrayOfInt1[b2][b3] = this.D[b][b2][b3];
						} else if (paramInt == 2) {
							this.D[b][2 - b3][b2] = arrayOfInt1[b2][b3];
						} else {
							this.D[b][b3][2 - b2] = arrayOfInt1[b2][b3];
						} 
					} 
				} 
			} 
		} 
	}
	
	final void a(long paramLong) {
		for (long l = this.C; l < paramLong; l += 15L) {
			this.e = mod(this.e + this.g, 256);
			int i;
			if ((i = mod(this.f + this.h, 256)) < 64 || i > 192)
				this.f = i; 
			if (this.p > 0)
				this.p--; 
			if (this.p < 0)
				this.p++; 
		} 
		this.C = paramLong;
	}
	
	final int mod(int value, int divisor) {
		while (value < 0)
			value += divisor;
		while (value >= divisor)
			value -= divisor; 
		return value;
	}
	
	final int sin(int angle) {
		return this.trigTable[mod(angle, 256)];
	}
	
	final int cos(int angle) {
		return sin(angle + 64);
	}
	
	final void a(long[][] paramArrayOflong, int paramInt) {
		int b;
		for (b = 0; b < 3; b++) {
			for (int b1 = 0; b1 < 3; b1++)
				this.M[b][b1] = paramArrayOflong[b][b1]; 
		} 
		b(this.M, paramInt);
		for (b = 0; b < 3; b++) {
			for (int b1 = 0; b1 < 3; b1++)
				this.M[b][b1] = paramArrayOflong[(b + 1) % 4][b1]; 
		} 
		for (b = 0; b < 3; b++) {
			long l = this.M[1][b];
			this.M[1][b] = this.M[2][b];
			this.M[2][b] = l;
		} 
		b(this.M, paramInt);
	}
	
	protected final void a(int paramInt1, int paramInt2, int paramInt3, int paramInt4, int paramInt5, int paramInt6, int paramInt7, int paramInt8) {
		if ((paramInt3 - paramInt1) * (paramInt6 - paramInt2) - (paramInt4 - paramInt2) * (paramInt5 - paramInt1) > 0) {
			this.triangleList[this.triangleListIndex][0] = paramInt1;
			this.triangleList[this.triangleListIndex][1] = paramInt2;
			this.triangleList[this.triangleListIndex][2] = paramInt3;
			this.triangleList[this.triangleListIndex][3] = paramInt4;
			this.triangleList[this.triangleListIndex][4] = paramInt5;
			this.triangleList[this.triangleListIndex][5] = paramInt6;
			this.triangleList[this.triangleListIndex][6] = paramInt8;
			this.zBuffer[this.triangleListIndex][0] = this.triangleListIndex;
			this.zBuffer[this.triangleListIndex][1] = paramInt7;
			this.triangleListIndex++;
		} 
	}
	
	final void quicksort(int[][] paramArrayOfint, int paramInt1, int paramInt2) {
		int i = paramInt1;
		int j = paramInt2;
		int k = paramArrayOfint[(paramInt1 + paramInt2) / 2][1];
		while (true) {
			while (paramArrayOfint[i][1] < k)
				i++; 
			while (paramArrayOfint[j][1] > k)
				j--; 
			if (i <= j) {
				for (int b = 0; b < 2; b++) {
					int m = paramArrayOfint[i][b];
					paramArrayOfint[i][b] = paramArrayOfint[j][b];
					paramArrayOfint[j][b] = m;
				} 
				i++;
				j--;
			} 
			if (i > j) {
				if (paramInt1 < j)
					quicksort(paramArrayOfint, paramInt1, j); 
				if (i < paramInt2)
					quicksort(paramArrayOfint, i, paramInt2); 
				return;
			} 
		} 
	} 
	
	protected final void b(long[][] paramArrayOflong, int paramInt) {
		long l1 = paramArrayOflong[1][0] - paramArrayOflong[0][0];
		long l2 = paramArrayOflong[1][1] - paramArrayOflong[0][1];
		long l3 = paramArrayOflong[2][0] - paramArrayOflong[0][0];
		long l4 = paramArrayOflong[2][1] - paramArrayOflong[0][1];
		long l5 = l2 * l3 - l1 * l4;
		int i = 0;
		if (paramArrayOflong[0][2] > 0L && paramArrayOflong[1][2] > 0L && paramArrayOflong[2][2] > 0L) {
			for (int b = 0; b < 3; b++) {
				long l = paramArrayOflong[b][2] * 256L;
				paramArrayOflong[b][0] = this.scrXCentre - paramArrayOflong[b][0] * this.v / l;
				paramArrayOflong[b][1] = this.scrYCentre - paramArrayOflong[b][1] * this.v / l;
				i = (int)(i + paramArrayOflong[b][2]);
			} 
			a((int)paramArrayOflong[0][0], (int)paramArrayOflong[0][1], (int)paramArrayOflong[1][0], (int)paramArrayOflong[1][1], (int)paramArrayOflong[2][0], (int)paramArrayOflong[2][1], (int)(i * l5), paramInt);
		} 
	}
	
	protected final void paint(Graphics paramGraphics) {
		Graphics graphics = paramGraphics;
		(paramGraphics = this.buffer).setColor(0);
		paramGraphics.fillRect(0, 0, this.scrWidth, this.scrHeight);
		this.triangleListIndex = 0;
		buildMatrixRY(this.e, this.A);
		buildMatrixRX(this.f, this.B);
		multiplyMatrix(this.A, this.B, this.y);
		if (this.p != 0) {
			if (this.q == 0) {
				buildMatrixRY(this.e + this.p, this.A);
			} else {
				buildMatrixRX(this.f + this.p, this.B);
			} 
			multiplyMatrix(this.A, this.B, this.z);
		} 
		this.k = this.E[mod(mod(this.e + 32, 256) >> 6, 4)];
		this.l = mod(this.e - 32, 256) % 64 / 24;
		paramGraphics.setColor(0xFFFFFF);
		this.f = mod(this.f, 256);
		if (this.f < 32 || this.f > 224) {
			this.m = mod(this.f - 32, 256) % 64 / 24;
		} else if (this.f > 192) {
			this.m = 0;
		} else {
			this.m = 2;
		} 

		int i1 = 0;
		int i3;
		while (i1 < 6) {
			for (int i2 = -1; i2 < 2; i2 += 2)
			{
				i3 = i2 * 100;
				for (int i4 = -1; i4 < 2; i4++)
				{
					int i5 = i4;
					if ((i1 == 2) || (i1 == 3)) {
						i5 *= -1;
					}
					i5++;
					int i6 = i2 * i4 * 64 - 26;
					int i7 = i2 * i4 * 64 + 26;
					//label439:
					for (int i8 = -1; i8 < 2; i8++)
					{
						if (this.p != 0) {
							if ((this.q != 0) || ((i8 + 1 != this.m) && ((this.m != 0) || (i1 != 4)) && ((this.m != 2) || (i1 != 5)))) {
								//break label439; ???
							}
						}

						int i9;
						if ((i9 = this.q == 1 ? 1 : 0) != 0) {
							a(this.w[i1], this.x, this.z);
						} else {
							a(this.w[i1], this.x, this.y);
						}
						int i10 = i8 * 64 - 26;
						int i11 = i8 * 64 + 26;
						this.K[0][0] = i6;
						this.K[0][1] = i10;
						this.K[0][2] = i3;
						this.K[1][0] = i6;
						this.K[1][1] = i11;
						this.K[1][2] = i3;
						this.K[2][0] = i7;
						this.K[2][1] = i10;
						this.K[2][2] = i3;
						this.K[3][0] = i7;
						this.K[3][1] = i11;
						this.K[3][2] = i3;
						int i12;
						if ((i1 == 2) || (i1 == 3)) {
							i12 = 0;
						}
						long l1;
						i12 = 0; // ???
						while (i12 < 4)
						{
							l1 = this.K[i12][0];
							this.K[i12][0] = this.K[i12][2];
							this.K[i12][2] = l1;
							i12++;
							continue; // ???
							/*if ((i1 == 4) || (i1 == 5)) {
								for (i12 = 0; i12 < 4; i12++)
								{
									l1 = this.K[i12][1];
									this.K[i12][1] = this.K[i12][2];
									this.K[i12][2] = l1;
								}
							}*/
						}
						if ((i1 == 0) || (i1 == 3) || (i1 == 5)) {
							for (i12 = 0; i12 < 3; i12++)
							{
								l1 = this.K[1][i12];
								this.K[1][i12] = this.K[2][i12];
								this.K[2][i12] = l1;
							}
						}
						for (int i13 = 0; i13 < 4; i13++)
						{
							if (i9 != 0) {
								a(this.K[i13], this.L[i13], this.z);
							} else {
								a(this.K[i13], this.L[i13], this.y);
							}
							this.L[i13][2] += this.o;
						}
						int faceColour = this.F[this.D[i1][i5][(i8 + 1)]];
						if ((i1 != this.k) || (i5 != this.l) || (i8 + 1 != this.m))
						{
							int i14 = (int)(64L + this.x[2]) * 4;
							int i15 = (faceColour & 0xFF) - i14;
							int i16 = (faceColour >>= 8 & 0xFF) - i14;
							int i17;
							if ((i17 = (faceColour >>= 8 & 0xFF) - i14) < 0) {
								i17 = 0;
							}
							if (i16 < 0) {
								i16 = 0;
							}
							if (i15 < 0) {
								i15 = 0;
							}
							if (i17 > 255) {
								i17 = 255;
							}
							if (i16 > 255) {
								i16 = 255;
							}
							if (i15 > 255) {
								i15 = 255;
							}
							faceColour = (i17 << 16) + (i16 << 8) + i15;
						}
						a(this.L, faceColour);
					}
				}
				i1++;
			}
		}

		quicksort(this.zBuffer, 0, this.triangleListIndex / 2);
		for (int i = this.triangleListIndex - 1; i >= 0; i--) {
			int j = this.zBuffer[i][0];
			paramGraphics.setColor(this.triangleList[j][6]);
			drawTriangle(paramGraphics, this.triangleList[j][0], this.triangleList[j][1], this.triangleList[j][2], this.triangleList[j][3], this.triangleList[j][4], this.triangleList[j][5]);
		} 
		graphics.drawImage(this.bufferImage, 0, 0, 20);
	}
	
	final void a(long[] paramArrayOflong1, long[] paramArrayOflong2, long[][] paramArrayOflong) {
		for (int b = 0; b < 3; b++)
			paramArrayOflong2[b] = (paramArrayOflong1[0] * paramArrayOflong[0][b] + paramArrayOflong1[1] * paramArrayOflong[1][b] + paramArrayOflong1[2] * paramArrayOflong[2][b]) / 512L; 
	}
	
	final void buildMatrixRX(int angle, long[][] matrix) {
		matrix[0][0] = 127L;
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
		matrix[1][1] = 128L;
		matrix[1][2] = 0L;
		
		matrix[2][0] = -sin(angle);
		matrix[2][1] = 0L;
		matrix[2][2] = cos(angle);
	}
	
	final void multiplyMatrix(long[][] paramArrayOflong1, long[][] paramArrayOflong2, long[][] paramArrayOflong3) {
		for (int b = 0; b < 3; b++) {
			for (int b1 = 0; b1 < 3; b1++)
				paramArrayOflong3[b][b1] = (paramArrayOflong1[b][0] * paramArrayOflong2[0][b1] + paramArrayOflong1[b][1] * paramArrayOflong2[1][b1] + paramArrayOflong1[b][2] * paramArrayOflong2[2][b1]) / 128L; 
		} 
	}
	
	protected final void keyPressed(int paramInt) {
		if (this.p == 0) {
			int i;
			if ((i = getGameAction(paramInt)) == 9)
				return; 
			if (i == 10) {
				this.r = !this.r;
				return;
			} 
			if (i == 2) {
				if (this.s) {
					a(this.m);
					this.p = -63;
					this.q = 0;
					return;
				} 
				this.g = 1;
				return;
			} 
			if (i == 5) {
				if (this.s) {
					for (int b = 0; b < 3; b++)
						a(this.m); 
					this.p = 63;
					this.q = 0;
					return;
				} 
				this.g = -1;
				return;
			} 
			if (i == 1) {
				this.h = -1;
				return;
			} 
			if (i == 6) {
				this.h = 1;
				return;
			} 
			if (i == 8)
				this.s = true; 
		} 
	}
	
	protected final void keyReleased(int paramInt) {
		int i;
		if ((i = getGameAction(paramInt)) == 1 || i == 6) {
			this.h = 0;
			return;
		} 
		if (i == 2 || i == 5) {
			this.g = 0;
			return;
		} 
		if (i != 9) {
			if (i == 10)
				return; 
			if (i == 8)
				this.s = false; 
		} 
	}
	
	protected final void drawTriangle(Graphics paramGraphics, int paramInt1, int paramInt2, int paramInt3, int paramInt4, int paramInt5, int paramInt6) {
		paramGraphics.drawLine(paramInt1, paramInt2, paramInt3, paramInt4);
		paramGraphics.drawLine(paramInt1, paramInt2, paramInt5, paramInt6);
		paramGraphics.drawLine(paramInt5, paramInt6, paramInt3, paramInt4);
		
		if (this.r) {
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
