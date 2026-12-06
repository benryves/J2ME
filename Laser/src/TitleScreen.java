import java.io.IOException;
import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;

final class TitleScreen extends Canvas implements Runnable {
	
	Image imgTitle;
	
	String[] messages = new String[] { "BETA VERSION", "J2ME Version:", "Ben Ryves", "Original Game:", "Kevin Ng", "Levels:", "badja", "", "benryves.com", "" };
	int messageIndex = 0;
	int messageFade = 0;
	int messageFadeDirection = 20;
	int messageFadeTimeout = 1;
	
	public final void run() {
		while (true) {
			tick();
			repaint();
			try {
				Thread.sleep(30L);
			} catch (InterruptedException interruptedException) {}
		} 
	}
	
	final void tick() {
		this.messageFade += this.messageFadeDirection;
		if (this.messageFade < 0) {
			this.messageIndex++;
			if (this.messageIndex == this.messages.length)
				this.messageIndex = 0; 
			this.messageFade = 0;
			this.messageFadeDirection = 20;
			return;
		} 
		if (this.messageFade > 255) {
			this.messageFade = 255;
			this.messageFadeDirection = 0;
			this.messageFadeTimeout = 60;
			return;
		} 
		if (this.messageFade == 255) {
			this.messageFadeTimeout--;
			if (this.messageFadeTimeout == 0)
				this.messageFadeDirection = -20; 
		} 
	}
	
	public TitleScreen() {
		try {
			if (getWidth() >= 180 && getHeight() >= 112) {
				this.imgTitle = Image.createImage("/title96.png");
			} else if (getHeight() < 64) {
				this.imgTitle = Image.createImage("/title34.png");
			} else {
				this.imgTitle = Image.createImage("/title.png");
			}
		} catch (IOException iOException) {}
		Thread thread;
		(thread = new Thread(this)).start();
	}
	
	protected final void paint(Graphics paramGraphics) {
		paramGraphics.setColor(0);
		paramGraphics.fillRect(0, 0, getWidth(), getHeight());
		int x = getWidth() / 2;
		int y = getHeight() / 2;
		int fontHeight = paramGraphics.getFont().getHeight();
		if (getHeight() < 64) {
			fontHeight = fontHeight * 4 / 3;
		} else if (getHeight() >= 112) {
			fontHeight = fontHeight * 2;
		} else {
			fontHeight = fontHeight * 3 / 2;
		}
		paramGraphics.drawImage(this.imgTitle, x, y - fontHeight / 2, Graphics.HCENTER | Graphics.VCENTER);
		paramGraphics.setColor(this.messageFade | this.messageFade << 8 | this.messageFade << 16);
		paramGraphics.drawString(this.messages[this.messageIndex], x, y + this.imgTitle.getHeight() / 2 + fontHeight / 2, Graphics.HCENTER | Graphics.BOTTOM);
	}
}
