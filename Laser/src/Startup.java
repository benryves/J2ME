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
	
	int levelIndex;
	
	Command exitCommand = new Command("Quit", Command.EXIT, 0);
	
	Command resumeGame = new Command("Resume", Command.SCREEN, 0);
	
	Command newGame = new Command("New", Command.SCREEN, 1);
	
	Command returnMain = new Command("Quit", Command.BACK, 0);
	
	Command resetLevel = new Command("Reset", Command.SCREEN, 0);
	
	Command selectLevel = new Command("Select Level", Command.SCREEN, 0);
	
	private TitleScreen title;
	
	private GameScreen game;
	
	protected final void startApp() throws MIDletStateChangeException {
		this.title = new TitleScreen();
		this.title.addCommand(this.exitCommand);
		this.title.addCommand(this.newGame);
		this.title.setCommandListener(this);
		this.game = new GameScreen();
		this.game.addCommand(this.returnMain);
		this.game.addCommand(this.resetLevel);
		this.game.addCommand(this.selectLevel);
		this.game.setCommandListener(this);
		Display display;
		(display = Display.getDisplay(this)).setCurrent((Displayable)this.title);
	}
	
	public final void loadLevel(int levelIndex) {
		try {
			InputStream inputStream = getClass().getResourceAsStream("/levels");
			for (int i = 0; i < levelIndex * GameScreen.BOARD_WIDTH * GameScreen.BOARD_HEIGHT; i++) {
				inputStream.read(); 
			}
			for (int row = 0; row < GameScreen.BOARD_HEIGHT; row++) {
				for (int column = 0; column < GameScreen.BOARD_WIDTH; column++) {
					this.game.board[column][row] = inputStream.read();
				}
			} 
			inputStream.close();
			return;
		} catch (IOException ex) {
			return;
		} 
	}
	
	public final void commandAction(Command c, Displayable d) {
		Display display = Display.getDisplay(this);
		if (c == this.resumeGame) {
			display.setCurrent((Displayable)this.game);
			return;
		} 
		if (c == this.exitCommand)
			try {
				destroyApp(false);
				notifyDestroyed();
				return;
			} catch (MIDletStateChangeException ex) {
				return;
			}  
		if (c == this.returnMain) {
			if (d == this.game)
				this.title.addCommand(this.resumeGame); 
			display.setCurrent((Displayable)this.title);
			return;
		} 
		if (c == this.resetLevel) {
			loadLevel(this.levelIndex);
			this.game.selectingLevel = false;
			this.game.gameOver = false;
			this.game.repaint();
			return;
		} 
		if (c == this.newGame || c == this.selectLevel) {
			this.game.levelIndex = this.levelIndex;
			this.game.selectingLevel = true;
			display.setCurrent((Displayable)this.game);
			return;
		} 
		if (c == List.SELECT_COMMAND) {
			this.levelIndex = this.game.levelIndex;
			loadLevel(this.levelIndex);
			this.game.selectingLevel = false;
		} 
	}
	
	protected final void destroyApp(boolean unconditional) throws MIDletStateChangeException {}
	
	protected final void pauseApp() {}
}
