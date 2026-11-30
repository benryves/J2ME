import java.io.IOException;
import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.CommandListener;
import javax.microedition.lcdui.Displayable;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;
import javax.microedition.lcdui.List;

public final class GameScreen extends Canvas implements Runnable {
	int a = getHeight();
	
	int b = getWidth();
	
	int c = this.b >> 1;
	
	int d = this.a >> 1;
	
	int e = this.c - 60;
	
	int f = this.d - 40;
	
	int g = 0;
	
	int h = 0;
	
	int i = 0;
	
	boolean j = false;
	
	int k;
	
	int l;
	
	int m;
	
	int n;
	
	boolean o = true;
	
	int p = 0;
	
	boolean q = true;
	
	int r = 0;
	
	Image t = Image.createImage(this.b, this.a);
	
	Graphics s = this.t.getGraphics();
	
	Thread u;
	
	public int[][] v = new int[12][8];
	
	private CommandListener z;
	
	static Image w;
	
	static Image x;
	
	static Image y;
	
	public final void setCommandListener(CommandListener paramCommandListener) {
		super.setCommandListener(paramCommandListener);
		this.z = paramCommandListener;
	}
	
	public GameScreen() {
		try {
			w = Image.createImage("/tiles.png");
			x = Image.createImage("/welldone.png");
			y = Image.createImage("/selectlevel.png");
		} catch (IOException iOException) {}
		this.u = new Thread(this);
		this.u.start();
	}
	
	public final void run() {
		while (true) {
			a();
			repaint();
			try {
				Thread.sleep(40L);
			} catch (InterruptedException interruptedException) {}
		} 
	}
	
	final void a() {
		this.i++;
		if (this.i == 4)
			this.i = 0; 
		if (this.o && this.p < this.b)
			this.p += 4; 
		if (this.j) {
			this.k += this.m;
			this.l += this.n;
			if (this.k >= 0 && this.k < 12 && this.l >= 0 && this.l < 8) {
				boolean bool = false;
				bool = false;
				if (this.v[this.k][this.l] != 0) {
					this.j = false;
					int i;
					if ((i = this.v[this.k][this.l]) == 11)
						if (this.m == 1 || this.n == 1) {
							int j = this.m;
							this.m = -this.n;
							this.n = -j;
							this.j = true;
						} else {
							b(this.k, this.l, this.m, this.n);
						}  
					if (i == 12)
						if (this.m == -1 || this.n == 1) {
							int j = this.m;
							this.m = this.n;
							this.n = j;
							this.j = true;
						} else {
							b(this.k, this.l, this.m, this.n);
						}  
					if (i == 13)
						if (this.m == -1 || this.n == -1) {
							int j = this.m;
							this.m = -this.n;
							this.n = -j;
							this.j = true;
						} else {
							b(this.k, this.l, this.m, this.n);
						}  
					if (i == 14)
						if (this.m == 1 || this.n == -1) {
							int j = this.m;
							this.m = this.n;
							this.n = j;
							this.j = true;
						} else {
							b(this.k, this.l, this.m, this.n);
						}  
					if (i == 15 || i == 16 || i == 17 || i == 18) {
						this.v[this.k][this.l] = this.v[this.k][this.l] + 1;
						if (this.v[this.k][this.l] == 19)
							this.v[this.k][this.l] = 15; 
					} 
					if (i == 20) {
						this.v[this.k][this.l] = 19;
						this.j = true;
					} 
					if (i == 24 && this.n == 0) {
						this.v[this.k][this.l] = 25;
						this.j = true;
					} 
					if (i == 27)
						this.v[this.k][this.l] = 28; 
					if (i == 28) {
						this.v[this.k][this.l] = 0;
						this.p = 0;
						this.o = true;
					} 
					if (i == 25 && this.m == 0) {
						this.v[this.k][this.l] = 24;
						this.j = true;
					} 
					if (i == 21)
						b(this.k, this.l, this.m, this.n); 
					if (i == 26)
						b(this.k, this.l, this.m, this.n); 
					if (i == 22 || i == 23) {
						this.v[this.k][this.l] = this.v[this.k][this.l] + 1;
						if (this.v[this.k][this.l] == 24) {
							this.v[this.k][this.l] = 0;
							this.j = true;
						} 
					} 
					if (i == 5 || i == 6)
						this.v[this.k][this.l] = this.v[this.k][this.l] + 26; 
					if (i == 1 || i == 3)
						this.v[this.k][this.l] = 31; 
					if (i == 2 || i == 4) {
						this.v[this.k][this.l] = 32;
						return;
					} 
				} 
			} else {
				this.j = false;
			} 
		} 
	}
	
	protected final void paint(Graphics paramGraphics) {
		Graphics graphics = paramGraphics;
		(paramGraphics = this.s).setColor(0);
		paramGraphics.fillRect(0, 0, this.b, this.a);
		if (!this.q) {
			int i = this.f;
			int j;
			for (j = 0; j < 8; j++) {
				int k = this.e;
				for (byte b = 0; b < 12; b++) {
					if (this.v[b][j] != 0) {
						paramGraphics.setClip(k, i, 10, 10);
						paramGraphics.drawImage(w, k - (this.v[b][j] - 1) * 10, i, 20);
					} 
					k += 10;
				} 
				i += 10;
			} 
			paramGraphics.setClip(this.e + 10 * this.g, this.f + 10 * this.h, 10, 10);
			paramGraphics.drawImage(w, this.e + 10 * this.g - 380 + 10 * this.i, this.f + 10 * this.h, 20);
			if (this.j) {
				j = this.v[this.k][this.l];
				int k = 0;
				if (j == 0 && this.m == 0) {
					k = 1;
				} else if (j > 10 && j < 15) {
					k = j - 9;
				} 
				paramGraphics.setClip(this.e + 10 * this.k, this.f + 10 * this.l, 10, 10);
				paramGraphics.drawImage(w, this.e + 10 * this.k - k * 10 + 320, this.f + 10 * this.l, 20);
			} 
			paramGraphics.setClip(0, 0, this.b, this.a);
			if (this.o) {
				paramGraphics.setColor(0);
				for (byte b = 0; b < this.a; b += 2) {
					paramGraphics.drawLine(0, b, this.p, b);
					paramGraphics.drawLine(this.b, b + 1, this.b - this.p, b + 1);
				} 
				if (this.p >= this.b)
					paramGraphics.drawImage(x, this.c, this.d, 3); 
			} 
		} else {
			for (byte b = -3; b <= 3; b++) {
				int i = 255 - Math.abs(b * 70);
				paramGraphics.setColor(i | i << 8 | i << 16);
				int j;
				if ((j = b + this.r + 1) < 1)
					j += 16; 
				if (j > 16)
					j -= 16; 
				String str = "" + j;
				if (j < 10)
					str = "0" + str; 
				paramGraphics.drawImage(y, this.c, this.d - 12, 3);
				paramGraphics.drawString(str, this.c + b * 20, this.d + 6, 17);
			} 
		} 
		graphics.drawImage(this.t, 0, 0, 20);
	}
	
	protected final void keyPressed(int paramInt) {
		int i = getGameAction(paramInt);
		if (this.q) {
			if (i == 2) {
				this.r--;
			} else if (i == 5) {
				this.r++;
			} 
			if (this.r == -1)
				this.r = 15; 
			if (this.r == 16)
				this.r = 0; 
			if (i == 8) {
				this.o = false;
				this.z.commandAction(List.SELECT_COMMAND, (Displayable)this);
				return;
			} 
		} else if (!this.j && !this.q && !this.o) {
			if (i == 2) {
				if (this.g > 0) {
					this.g--;
					return;
				} 
				this.g = 11;
				return;
			} 
			if (i == 5) {
				if (this.g < 11) {
					this.g++;
					return;
				} 
				this.g = 0;
				return;
			} 
			if (i == 1) {
				if (this.h > 0) {
					this.h--;
					return;
				} 
				this.h = 7;
				return;
			} 
			if (i == 6) {
				if (this.h < 7) {
					this.h++;
					return;
				} 
				this.h = 0;
				return;
			} 
			if (i == 8 && !this.j) {
				int j;
				if ((j = this.v[this.g][this.h]) == 1 || j == 15)
					a(this.g, this.h, 0, -1); 
				if (j == 2 || j == 16)
					a(this.g, this.h, 1, 0); 
				if (j == 3 || j == 17)
					a(this.g, this.h, 0, 1); 
				if (j == 4 || j == 18)
					a(this.g, this.h, -1, 0); 
				if (j == 8) {
					int k = this.g - 1;
					do {
						k--;
					} while ((this.v[k][this.h] == 5 || this.v[k][this.h] == 31) && k >= 0);
					if ((this.v[k][this.h] == 1 || this.v[k][this.h] == 3) && this.v[k + 1][this.h] != 31) {
						this.v[k + 1][this.h] = this.v[k][this.h];
						this.v[k][this.h] = 5;
					} 
				} 
				if (j == 10) {
					int k = this.g + 1;
					do {
						k++;
					} while ((this.v[k][this.h] == 5 || this.v[k][this.h] == 31) && k < 12);
					if ((this.v[k][this.h] == 1 || this.v[k][this.h] == 3) && this.v[k - 1][this.h] != 31) {
						this.v[k - 1][this.h] = this.v[k][this.h];
						this.v[k][this.h] = 5;
					} 
				} 
				if (j == 9) {
					int k = this.h - 1;
					do {
						k--;
					} while ((this.v[this.g][k] == 6 || this.v[this.g][k] == 32) && k >= 0);
					if ((this.v[this.g][k] == 2 || this.v[this.g][k] == 4) && this.v[this.g][k + 1] != 32) {
						this.v[this.g][k + 1] = this.v[this.g][k];
						this.v[this.g][k] = 6;
					} 
				} 
				if (j == 7) {
					int k = this.h + 1;
					do {
						k++;
					} while ((this.v[this.g][k] == 6 || this.v[this.g][k] == 32) && k < 8);
					if ((this.v[this.g][k] == 2 || this.v[this.g][k] == 4) && this.v[this.g][k - 1] != 32) {
						this.v[this.g][k - 1] = this.v[this.g][k];
						this.v[this.g][k] = 6;
					} 
				} 
			} 
		} 
	}
	
	final void a(int paramInt1, int paramInt2, int paramInt3, int paramInt4) {
		this.k = paramInt1;
		this.l = paramInt2;
		this.m = paramInt3;
		this.n = paramInt4;
		this.j = true;
	}
	
	final void b(int paramInt1, int paramInt2, int paramInt3, int paramInt4) {
		if (paramInt1 + paramInt3 >= 0 && paramInt1 + paramInt3 < 12 && paramInt2 + paramInt4 >= 0 && paramInt2 + paramInt4 < 8 && (this.v[paramInt1 + paramInt3][paramInt2 + paramInt4] == 0 || (this.v[paramInt1][paramInt2] == 11 && this.v[paramInt1 + paramInt3][paramInt2 + paramInt4] == 13) || (this.v[paramInt1][paramInt2] == 13 && this.v[paramInt1 + paramInt3][paramInt2 + paramInt4] == 14) || (this.v[paramInt1][paramInt2] == 12 && this.v[paramInt1 + paramInt3][paramInt2 + paramInt4] == 14) || (this.v[paramInt1][paramInt2] == 14 && this.v[paramInt1 + paramInt3][paramInt2 + paramInt4] == 12) || (this.v[paramInt1][paramInt2] == 26 && this.v[paramInt1 + paramInt3][paramInt2 + paramInt4] != 26))) {
			int i;
			if ((i = this.v[paramInt1 + paramInt3][paramInt2 + paramInt4]) != 0) {
				if (this.v[paramInt1][paramInt2] == 26) {
					this.v[paramInt1 + paramInt3][paramInt2 + paramInt4] = 0;
				} else {
					if (this.v[paramInt1][paramInt2] == 11 || this.v[paramInt1][paramInt2] == 13)
						this.v[paramInt1 + paramInt3][paramInt2 + paramInt4] = 30; 
					if (this.v[paramInt1][paramInt2] == 12 || this.v[paramInt1][paramInt2] == 14)
						this.v[paramInt1 + paramInt3][paramInt2 + paramInt4] = 29; 
				} 
			} else {
				this.v[paramInt1 + paramInt3][paramInt2 + paramInt4] = this.v[paramInt1][paramInt2];
			} 
			this.v[paramInt1][paramInt2] = 0;
		} 
	}
	
	protected final void keyReleased(int paramInt) {}
}
