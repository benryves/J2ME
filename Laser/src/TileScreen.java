import java.io.IOException;
import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;

final class TitleScreen extends Canvas implements Runnable {
	Image a;
	
	String[] b = new String[] { "BETA VERSION", "J2ME Version:", "Ben Ryves", "Original Game Idea:", "Kevin Ng", "Levels:", "badja", "", "www.benryves.com", "" };
	
	int c = 0;
	
	int d = 0;
	
	int e = 20;
	
	int f = 1;
	
	public final void run() {
		while (true) {
			a();
			repaint();
			try {
				Thread.sleep(30L);
			} catch (InterruptedException interruptedException) {}
		} 
	}
	
	final void a() {
		this.d += this.e;
		if (this.d < 0) {
			this.c++;
			if (this.c == this.b.length)
				this.c = 0; 
			this.d = 0;
			this.e = 20;
			return;
		} 
		if (this.d > 255) {
			this.d = 255;
			this.e = 0;
			this.f = 60;
			return;
		} 
		if (this.d == 255) {
			this.f--;
			if (this.f == 0)
				this.e = -20; 
		} 
	}
	
	public TitleScreen() {
		try {
			this.a = Image.createImage("/title.png");
		} catch (IOException iOException) {}
		Thread thread;
		(thread = new Thread(this)).start();
	}
	
	protected final void paint(Graphics paramGraphics) {
		paramGraphics.setColor(0);
		paramGraphics.fillRect(0, 0, getWidth(), getHeight());
		int i = getWidth() >> 1;
		int j = getHeight() >> 1;
		paramGraphics.drawImage(this.a, i, j - paramGraphics.getFont().getHeight() / 2, 3);
		paramGraphics.setColor(this.d | this.d << 8 | this.d << 16);
		paramGraphics.drawString(this.b[this.c], i, j + this.a.getHeight() / 2 - paramGraphics.getFont().getHeight() / 2, 17);
	}
}
