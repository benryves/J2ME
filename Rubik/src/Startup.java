import javax.microedition.lcdui.Command;
import javax.microedition.lcdui.CommandListener;
import javax.microedition.lcdui.Display;
import javax.microedition.lcdui.Displayable;
import javax.microedition.lcdui.Form;
import javax.microedition.midlet.MIDlet;
import javax.microedition.midlet.MIDletStateChangeException;

public class Startup extends MIDlet implements CommandListener {
	
	GameScreen game;
	
	Command exitCommand = new Command("Quit", Command.EXIT, 0);
	Command shuffleCommand = new Command("Shuffle", Command.SCREEN, 0);
	Command helpCommand = new Command("Help", Command.HELP, 0);
	Command backCommand = new Command("Back", Command.BACK, 0);
	
	protected final void startApp() throws MIDletStateChangeException {
		
		game = new GameScreen();
		game.addCommand(exitCommand);
		game.addCommand(helpCommand);
		game.addCommand(shuffleCommand);
		game.setCommandListener(this);
		
		
		Display.getDisplay(this).setCurrent(game);
	}
	
	public void commandAction(Command c, Displayable d) {
		Display display = Display.getDisplay(this);
		if (c == exitCommand) {
			destroyApp(true);
			notifyDestroyed();
		} else if (c == helpCommand) {
			Form help = new Form("Help");
			help.append("Use the direction keys to rotate the cube on the screen.\nHold FIRE to display a cursor over the selected facelet nearest the centre of the screen; press a direction while holding FIRE to rotate a layer.\nPressing A or B will rotate the face parallel to the selected facelet clockwise or anticlockwise.");
			help.addCommand(backCommand);
			help.setCommandListener(this);
			display.setCurrent(help);
		} else if (c == backCommand) {
			display.setCurrent(game);
		} else if (c == shuffleCommand) {
			game.shuffle();
		}
	}
	
	protected final void destroyApp(boolean unconditional) { }
	
	protected final void pauseApp() { }
}
