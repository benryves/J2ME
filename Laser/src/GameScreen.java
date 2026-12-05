import java.io.IOException;
import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.CommandListener;
import javax.microedition.lcdui.Displayable;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;
import javax.microedition.lcdui.List;

public final class GameScreen extends Canvas implements Runnable {
	
	public static final int BOARD_WIDTH = 12;
	public static final int BOARD_HEIGHT = 8;
	
	int scrWidth;
	int scrHeight;
	
	int scrXCentre;
	int scrYCentre;
	
	int tileWidth;
	int tileHeight;
	
	int boardOriginX;
	int boardOriginY;
	
	int cursorX = 0;
	int cursorY = 0;
	int cursorFrame = 0;
	
	boolean laserFired = false;
	
	int laserX;
	int laserY;
	
	int laserDX;
	int laserDY;
	
	boolean gameOver = true;
	int gameOverFade = 0;
	
	boolean selectingLevel = true;
	int levelIndex = 0;
	
	Image bufferImage;
	Graphics buffer;
	
	Thread thread;
	
	public int[][] board = new int[BOARD_WIDTH][BOARD_HEIGHT];
	
	private CommandListener commandListener;
	
	static Image imgTiles;
	static Image imgWellDone;
	static Image imgSelectLevel;
	
	public final void setCommandListener(CommandListener paramCommandListener) {
		super.setCommandListener(paramCommandListener);
		this.commandListener = paramCommandListener;
	}
	
	public GameScreen() {
		
		this.scrWidth = getWidth();
		this.scrHeight = getHeight();
		
		this.scrXCentre = this.scrWidth / 2;
		this.scrYCentre = this.scrHeight / 2;
		
		int[] tileSizes = new int[] { 20, 10, 8 };
		for (int i = 0; i < tileSizes.length; ++i) {
			this.tileWidth = tileSizes[i];
			this.tileHeight = tileSizes[i];
			if (this.tileWidth * BOARD_WIDTH <= this.scrWidth && this.tileHeight * BOARD_HEIGHT <= this.scrHeight) break;
		}
		
		String tileFilename = "" + this.tileWidth;
		
		if (this.tileWidth == 8 && this.tileHeight * BOARD_HEIGHT > this.scrHeight) {
			--this.tileHeight;
			tileFilename += "x" + this.tileHeight;
		}
		
		this.boardOriginX = this.scrXCentre - (BOARD_WIDTH * this.tileWidth) / 2;
		this.boardOriginY = this.scrYCentre - (BOARD_HEIGHT * this.tileHeight) / 2;
		
		try {
			this.imgTiles = Image.createImage("/tiles" + tileFilename + ".png");
			this.imgWellDone = Image.createImage("/welldone.png");
			this.imgSelectLevel = Image.createImage("/selectlevel.png");
		} catch (IOException iOException) {}
		
		this.bufferImage = Image.createImage(this.scrWidth, this.scrHeight);
		this.buffer = this.bufferImage.getGraphics();
		
		this.thread = new Thread(this);
		this.thread.start();
	}
	
	public final void run() {
		while (true) {
			tick();
			repaint();
			try {
				Thread.sleep(40L);
			} catch (InterruptedException interruptedException) {}
		} 
	}
	
	final void tick() {
		this.cursorFrame++;
		if (this.cursorFrame == 4)
			this.cursorFrame = 0; 
		if (this.gameOver && this.gameOverFade < this.scrWidth)
			this.gameOverFade += 4; 
		if (this.laserFired) {
			this.laserX += this.laserDX;
			this.laserY += this.laserDY;
			if (this.laserX >= 0 && this.laserX < BOARD_WIDTH && this.laserY >= 0 && this.laserY < BOARD_HEIGHT) {
				if (this.board[this.laserX][this.laserY] != 0) {
					this.laserFired = false;
					int i = this.board[this.laserX][this.laserY];
					if (i == 11)
						if (this.laserDX == 1 || this.laserDY == 1) {
							int j = this.laserDX;
							this.laserDX = -this.laserDY;
							this.laserDY = -j;
							this.laserFired = true;
						} else {
							moveBlock(this.laserX, this.laserY, this.laserDX, this.laserDY);
						}  
					if (i == 12)
						if (this.laserDX == -1 || this.laserDY == 1) {
							int j = this.laserDX;
							this.laserDX = this.laserDY;
							this.laserDY = j;
							this.laserFired = true;
						} else {
							moveBlock(this.laserX, this.laserY, this.laserDX, this.laserDY);
						}  
					if (i == 13)
						if (this.laserDX == -1 || this.laserDY == -1) {
							int j = this.laserDX;
							this.laserDX = -this.laserDY;
							this.laserDY = -j;
							this.laserFired = true;
						} else {
							moveBlock(this.laserX, this.laserY, this.laserDX, this.laserDY);
						}  
					if (i == 14)
						if (this.laserDX == 1 || this.laserDY == -1) {
							int j = this.laserDX;
							this.laserDX = this.laserDY;
							this.laserDY = j;
							this.laserFired = true;
						} else {
							moveBlock(this.laserX, this.laserY, this.laserDX, this.laserDY);
						}  
					if (i == 15 || i == 16 || i == 17 || i == 18) {
						this.board[this.laserX][this.laserY] = this.board[this.laserX][this.laserY] + 1;
						if (this.board[this.laserX][this.laserY] == 19)
							this.board[this.laserX][this.laserY] = 15; 
					} 
					if (i == 20) {
						this.board[this.laserX][this.laserY] = 19;
						this.laserFired = true;
					} 
					if (i == 24 && this.laserDY == 0) {
						this.board[this.laserX][this.laserY] = 25;
						this.laserFired = true;
					} 
					if (i == 27)
						this.board[this.laserX][this.laserY] = 28; 
					if (i == 28) {
						this.board[this.laserX][this.laserY] = 0;
						this.gameOverFade = 0;
						this.gameOver = true;
					} 
					if (i == 25 && this.laserDX == 0) {
						this.board[this.laserX][this.laserY] = 24;
						this.laserFired = true;
					} 
					if (i == 21 || i == 29 || i == 30)
						moveBlock(this.laserX, this.laserY, this.laserDX, this.laserDY); 
					if (i == 26)
						moveBlock(this.laserX, this.laserY, this.laserDX, this.laserDY); 
					if (i == 22 || i == 23) {
						this.board[this.laserX][this.laserY] = this.board[this.laserX][this.laserY] + 1;
						if (this.board[this.laserX][this.laserY] == 24) {
							this.board[this.laserX][this.laserY] = 0;
							this.laserFired = true;
						} 
					} 
					if (i == 5 || i == 6)
						this.board[this.laserX][this.laserY] = this.board[this.laserX][this.laserY] + 26; 
					if (i == 1 || i == 3)
						this.board[this.laserX][this.laserY] = 31; 
					if (i == 2 || i == 4) {
						this.board[this.laserX][this.laserY] = 32;
						return;
					} 
				} 
			} else {
				this.laserFired = false;
			} 
		} 
	}
	
	protected final void paint(Graphics g) {
		
		Graphics originalBuffer = g;
		g = this.buffer;
		
		g.setColor(0);
		g.setClip(0, 0, this.scrWidth, this.scrHeight);
		g.fillRect(0, 0, this.scrWidth, this.scrHeight);
		
		if (!this.selectingLevel) {
			int clipY = this.boardOriginY;
			for (int y = 0; y < BOARD_HEIGHT; y++) {
				int clipX = this.boardOriginX;
				for (int x = 0; x < BOARD_WIDTH; x++) {
					if (this.board[x][y] != 0) {
						g.setClip(clipX, clipY, this.tileWidth, this.tileHeight);
						g.drawImage(imgTiles, clipX - (this.board[x][y] - 1) * this.tileWidth, clipY, Graphics.TOP | Graphics.LEFT);
					} 
					clipX += this.tileWidth;
				} 
				clipY += this.tileHeight;
			} 
			g.setClip(this.boardOriginX + this.tileWidth * this.cursorX, this.boardOriginY + this.tileHeight * this.cursorY, this.tileWidth, this.tileHeight);
			g.drawImage(imgTiles, this.boardOriginX + (this.tileWidth * this.cursorX) - this.tileWidth * (38 + this.cursorFrame), this.boardOriginY + this.tileHeight * this.cursorY, Graphics.TOP | Graphics.LEFT);
			if (this.laserFired) {
				int j = this.board[this.laserX][this.laserY];
				int k = 0;
				if (j == 0 && this.laserDX == 0) {
					k = 1;
				} else if (j > 10 && j < 15) {
					k = j - 9;
				} 
				g.setClip(this.boardOriginX + this.tileWidth * this.laserX, this.boardOriginY + this.tileHeight * this.laserY, this.tileWidth, this.tileHeight);
				g.drawImage(imgTiles, this.boardOriginX + (this.tileWidth * this.laserX) - this.tileWidth * (32 + k), this.boardOriginY + this.tileHeight * this.laserY, Graphics.TOP | Graphics.LEFT);
			} 
			g.setClip(0, 0, this.scrWidth, this.scrHeight);
			if (this.gameOver) {
				g.setColor(0);
				for (int b = 0; b < this.scrHeight; b += 2) {
					g.drawLine(0, b, this.gameOverFade, b);
					g.drawLine(this.scrWidth, b + 1, this.scrWidth - this.gameOverFade, b + 1);
				} 
				if (this.gameOverFade >= this.scrWidth)
					g.drawImage(imgWellDone, this.scrXCentre, this.scrYCentre, 3); 
			} 
		} else {
			for (int b = -3; b <= 3; b++) {
				int i = 255 - Math.abs(b * 70);
				g.setColor(i | i << 8 | i << 16);
				int j;
				if ((j = b + this.levelIndex + 1) < 1)
					j += 16; 
				if (j > 16)
					j -= 16; 
				String str = "" + j;
				if (j < 10)
					str = "0" + str; 
				g.drawImage(imgSelectLevel, this.scrXCentre, this.scrYCentre - 12, 3);
				g.drawString(str, this.scrXCentre + b * 20, this.scrYCentre + 6, 17);
			} 
		} 
		
		originalBuffer.drawImage(this.bufferImage, 0, 0, Graphics.TOP | Graphics.LEFT);
	}
	
	protected final void keyPressed(int paramInt) {
		int keyAction = getGameAction(paramInt);
		if (this.selectingLevel) {
			if (keyAction == Canvas.LEFT) {
				this.levelIndex--;
			} else if (keyAction == Canvas.RIGHT) {
				this.levelIndex++;
			} 
			if (this.levelIndex == -1)
				this.levelIndex = 15; 
			if (this.levelIndex == 16)
				this.levelIndex = 0; 
			if (keyAction == Canvas.FIRE) {
				this.gameOver = false;
				this.commandListener.commandAction(List.SELECT_COMMAND, (Displayable)this);
				return;
			} 
		} else if (!this.laserFired && !this.selectingLevel && !this.gameOver) {
			if (keyAction == Canvas.LEFT) {
				if (this.cursorX > 0) {
					this.cursorX--;
					return;
				} 
				this.cursorX = 11;
				return;
			} 
			if (keyAction == Canvas.RIGHT) {
				if (this.cursorX < 11) {
					this.cursorX++;
					return;
				} 
				this.cursorX = 0;
				return;
			} 
			if (keyAction == Canvas.UP) {
				if (this.cursorY > 0) {
					this.cursorY--;
					return;
				} 
				this.cursorY = 7;
				return;
			} 
			if (keyAction == Canvas.DOWN) {
				if (this.cursorY < 7) {
					this.cursorY++;
					return;
				} 
				this.cursorY = 0;
				return;
			} 
			if (keyAction == Canvas.FIRE && !this.laserFired) {
				int j;
				if ((j = this.board[this.cursorX][this.cursorY]) == 1 || j == 15)
					fireLaser(this.cursorX, this.cursorY, 0, -1); 
				if (j == 2 || j == 16)
					fireLaser(this.cursorX, this.cursorY, 1, 0); 
				if (j == 3 || j == 17)
					fireLaser(this.cursorX, this.cursorY, 0, 1); 
				if (j == 4 || j == 18)
					fireLaser(this.cursorX, this.cursorY, -1, 0); 
				if (j == 8) {
					int k = this.cursorX - 1;
					do {
						k--;
					} while ((this.board[k][this.cursorY] == 5 || this.board[k][this.cursorY] == 31) && k >= 0);
					if ((this.board[k][this.cursorY] == 1 || this.board[k][this.cursorY] == 3) && this.board[k + 1][this.cursorY] != 31) {
						this.board[k + 1][this.cursorY] = this.board[k][this.cursorY];
						this.board[k][this.cursorY] = 5;
					} 
				} 
				if (j == 10) {
					int k = this.cursorX + 1;
					do {
						k++;
					} while ((this.board[k][this.cursorY] == 5 || this.board[k][this.cursorY] == 31) && k < BOARD_WIDTH);
					if ((this.board[k][this.cursorY] == 1 || this.board[k][this.cursorY] == 3) && this.board[k - 1][this.cursorY] != 31) {
						this.board[k - 1][this.cursorY] = this.board[k][this.cursorY];
						this.board[k][this.cursorY] = 5;
					} 
				} 
				if (j == 9) {
					int k = this.cursorY - 1;
					do {
						k--;
					} while ((this.board[this.cursorX][k] == 6 || this.board[this.cursorX][k] == 32) && k >= 0);
					if ((this.board[this.cursorX][k] == 2 || this.board[this.cursorX][k] == 4) && this.board[this.cursorX][k + 1] != 32) {
						this.board[this.cursorX][k + 1] = this.board[this.cursorX][k];
						this.board[this.cursorX][k] = 6;
					} 
				} 
				if (j == 7) {
					int k = this.cursorY + 1;
					do {
						k++;
					} while ((this.board[this.cursorX][k] == 6 || this.board[this.cursorX][k] == 32) && k < BOARD_HEIGHT);
					if ((this.board[this.cursorX][k] == 2 || this.board[this.cursorX][k] == 4) && this.board[this.cursorX][k - 1] != 32) {
						this.board[this.cursorX][k - 1] = this.board[this.cursorX][k];
						this.board[this.cursorX][k] = 6;
					} 
				} 
			} 
		} 
	}
	
	final void fireLaser(int x, int y, int dx, int dy) {
		this.laserX = x;
		this.laserY = y;
		this.laserDX = dx;
		this.laserDY = dy;
		this.laserFired = true;
	}
	
	final void moveBlock(int x, int y, int dx, int dy) {
		if (x + dx >= 0 && x + dx < BOARD_WIDTH && y + dy >= 0 && y + dy < BOARD_HEIGHT && (
			this.board[x + dx][y + dy] == 0 ||
			(this.board[x][y] == 11 && this.board[x + dx][y + dy] == 13) ||
			(this.board[x][y] == 13 && this.board[x + dx][y + dy] == 11) ||
			(this.board[x][y] == 12 && this.board[x + dx][y + dy] == 14) ||
			(this.board[x][y] == 14 && this.board[x + dx][y + dy] == 12) ||
			(this.board[x][y] == 26 && this.board[x + dx][y + dy] != 26)
		)) {
			int i = this.board[x + dx][y + dy];
			if (i != 0) {
				if (this.board[x][y] == 26) {
					this.board[x + dx][y + dy] = 0;
				} else {
					if (this.board[x][y] == 11 || this.board[x][y] == 13)
						this.board[x + dx][y + dy] = 30; 
					if (this.board[x][y] == 12 || this.board[x][y] == 14)
						this.board[x + dx][y + dy] = 29; 
				} 
			} else {
				this.board[x + dx][y + dy] = this.board[x][y];
			} 
			this.board[x][y] = 0;
		} 
	}
	
	protected final void keyReleased(int paramInt) {}
}
