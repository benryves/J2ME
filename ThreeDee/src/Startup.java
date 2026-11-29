/* THREEDEE by BENJAMIN RYVES
 * e: benryves@benryves.com
 * w: www.benryves.com
 * You use this source at your own risk!
 * If you use any of it in your own projects, give credit where it's due...
 * but I can't enforce that, and frankly I don't care.
 */

import javax.microedition.midlet.*;
import javax.microedition.lcdui.*;

public class Startup extends MIDlet {

	

	public Startup() {
	}
   

	protected void startApp() throws MIDletStateChangeException {
		Display display = Display.getDisplay(this);
		display.setCurrent(new GameScreen());
	}
   

	protected void destroyApp(boolean unconditional) throws MIDletStateChangeException {
	}
   
	protected void pauseApp() {
	}
}
