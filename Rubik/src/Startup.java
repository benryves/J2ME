import javax.microedition.lcdui.Display;
import javax.microedition.lcdui.Displayable;
import javax.microedition.midlet.MIDlet;
import javax.microedition.midlet.MIDletStateChangeException;

public class Startup extends MIDlet {
	protected final void startApp() throws MIDletStateChangeException {
		Display display;
		(display = Display.getDisplay(this)).setCurrent((Displayable)new GameScreen());
	}
	
	protected final void destroyApp(boolean paramBoolean) throws MIDletStateChangeException {}
	
	protected final void pauseApp() {}
}
