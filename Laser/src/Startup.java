import java.io.IOException;
import java.io.InputStream;
import javax.microedition.lcdui.Command;
import javax.microedition.lcdui.CommandListener;
import javax.microedition.lcdui.Display;
import javax.microedition.lcdui.Displayable;
import javax.microedition.lcdui.List;
import javax.microedition.midlet.MIDlet;
import javax.microedition.midlet.MIDletStateChangeException;

public class Startup extends MIDlet implements CommandListener {
	int a;
	
	Command b = new Command("Quit", 7, 0);
	
	Command c = new Command("Resume", 1, 0);
	
	Command d = new Command("New", 1, 1);
	
	Command e = new Command("Quit", 2, 0);
	
	Command f = new Command("Reset", 1, 0);
	
	Command g = new Command("Select Level", 1, 0);
	
	private TitleScreen h;
	
	private GameScreen i;
	
	protected final void startApp() throws MIDletStateChangeException {
		this.h = new TitleScreen();
		this.h.addCommand(this.b);
		this.h.addCommand(this.d);
		this.h.setCommandListener(this);
		this.i = new GameScreen();
		this.i.addCommand(this.e);
		this.i.addCommand(this.f);
		this.i.addCommand(this.g);
		this.i.setCommandListener(this);
		Display display;
		(display = Display.getDisplay(this)).setCurrent((Displayable)this.h);
	}
	
	public final void a(int levelIndex) {
		try {
			InputStream inputStream = getClass().getResourceAsStream("/levels");
			int b1;
			for (b1 = 0; b1 < levelIndex * 96; b1++)
				inputStream.read(); 
			for (b1 = 0; b1 < 8; b1++) {
				for (byte b2 = 0; b2 < 12; b2++)
					this.i.board[b2][b1] = inputStream.read(); 
			} 
			inputStream.close();
			return;
		} catch (IOException iOException) {
			return;
		} 
	}
	
	public final void commandAction(Command paramCommand, Displayable paramDisplayable) {
		Display display = Display.getDisplay(this);
		if (paramCommand == this.c) {
			display.setCurrent((Displayable)this.i);
			return;
		} 
		if (paramCommand == this.b)
			try {
				destroyApp(false);
				notifyDestroyed();
				return;
			} catch (MIDletStateChangeException mIDletStateChangeException) {
				return;
			}  
		if (paramCommand == this.e) {
			if (paramDisplayable == this.i)
				this.h.addCommand(this.c); 
			display.setCurrent((Displayable)this.h);
			return;
		} 
		if (paramCommand == this.f) {
			a(this.a);
			this.i.selectingLevel = false;
			this.i.gameOver = false;
			this.i.repaint();
			return;
		} 
		if (paramCommand == this.d || paramCommand == this.g) {
			this.i.levelIndex = this.a;
			this.i.selectingLevel = true;
			display.setCurrent((Displayable)this.i);
			return;
		} 
		if (paramCommand == List.SELECT_COMMAND) {
			this.a = this.i.levelIndex;
			a(this.a);
			this.i.selectingLevel = false;
		} 
	}
	
	protected final void destroyApp(boolean paramBoolean) throws MIDletStateChangeException {}
	
	protected final void pauseApp() {}
}
