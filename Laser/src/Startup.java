import java.io.IOException;
import java.io.InputStream;
import javax.microedition.lcdui.*;
import javax.microedition.midlet.*;

public class Startup extends MIDlet implements CommandListener {
	
	int levelIndex;
	
	Command exitCommand = new Command("Quit", Command.EXIT, 0);
	
	Command resumeGame = new Command("Resume", Command.SCREEN, 0);
	
	Command newGame = new Command("New", Command.OK, 1);
	
	Command returnMain = new Command("Quit", Command.BACK, 0);
	
	Command resetLevel = new Command("Reset", Command.SCREEN, 0);
	
	Command selectLevel = new Command("Select Level", Command.SCREEN, 0);
	
	Form selectLevelForm = new Form("Level");
	ChoiceGroup selectLevelChoices = new ChoiceGroup("Level Number", ChoiceGroup.EXCLUSIVE);
	Command selectLevelAccept = new Command("Return to Game", Command.OK, 0);
	
	private TitleScreen title;
	
	private GameScreen game;
	
	protected final void startApp() throws MIDletStateChangeException {
		// Initialise title screen
		this.title = new TitleScreen();
		this.title.addCommand(this.exitCommand);
		this.title.addCommand(this.newGame);
		this.title.setCommandListener(this);
		
		// Level select form
		for (int i = 0; i < 16; ++i) {
			this.selectLevelChoices.append("Level " + (i + 1), null);
		}
		this.selectLevelForm.append(selectLevelChoices);
		this.selectLevelForm.addCommand(selectLevelAccept);
		this.selectLevelForm.setCommandListener(this);
		
		// Initalise the game
		this.game = new GameScreen();
		this.game.addCommand(this.returnMain);
		this.game.addCommand(this.resetLevel);
		this.game.addCommand(this.selectLevel);
		this.game.setCommandListener(this);
		loadLevel(0);
		
		// Show the title screen
		Display.getDisplay(this).setCurrent(this.title);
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
			this.game.gameOver = false;
			this.levelIndex = levelIndex;
			return;
		} catch (IOException ex) {
			return;
		} 
	}
	
	public final void commandAction(Command c, Displayable d) {
		Display display = Display.getDisplay(this);
		if (c == this.resumeGame) {
			display.setCurrent(this.game);
		} else if (c == this.exitCommand) {
			try {
				destroyApp(false);
				notifyDestroyed();
			} catch (MIDletStateChangeException ex) { }  
		} else if (c == this.returnMain) {
			if (d == this.game) {
				this.title.addCommand(this.resumeGame); 
				this.title.removeCommand(this.newGame);
			}
			display.setCurrent(this.title);
		} else if (c == this.resetLevel) {
			loadLevel(this.levelIndex);
			this.game.repaint();
		} else if (c == this.newGame) {
			loadLevel(0);
			display.setCurrent(this.game);
		} else if (c == this.selectLevel) {
			this.selectLevelChoices.setSelectedIndex(this.levelIndex, true);
			display.setCurrent(this.selectLevelForm);
		} else if (c == this.selectLevelAccept) {
			if (this.selectLevelChoices.getSelectedIndex() != this.levelIndex) {
				loadLevel(this.selectLevelChoices.getSelectedIndex());
			}
			display.setCurrent(this.game);
		}  else if (c == List.SELECT_COMMAND) {
			// Triggered by the game after a level is completed
			display.setCurrent(new Alert("Well Done", "Well Done!\nYou have completed level " + (this.levelIndex + 1) + "!", null, AlertType.INFO));
			loadLevel((this.levelIndex + 1) % 16);
		} 
	}
	
	protected final void destroyApp(boolean unconditional) throws MIDletStateChangeException {}
	
	protected final void pauseApp() {}
}
