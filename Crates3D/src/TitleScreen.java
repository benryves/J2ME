/* -------------------------------------------------
 * CRATES 3D
 * -------------------------------------------------
 * A J2ME game for MIDP1 Devices.
 * (c) Benjamin Ryves 2004 for Greenfire Productions
 * Based on an original game by Badga.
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

	int scrX,scrY;
	Image welcomeImage;


	public TitleScreen() {
		try {
			welcomeImage = Image.createImage("/images/title.png");
		} catch (java.io.IOException ex) { }
	}

	protected void paint(Graphics g) {
		g.setColor(0);
		g.fillRect(0,0,this.getWidth(),this.getHeight());
		int scrX = this.getWidth()/2;
		int scrY = this.getHeight()/2;
		g.drawImage(welcomeImage, scrX, scrY, Graphics.VCENTER | Graphics.HCENTER);
	}
}