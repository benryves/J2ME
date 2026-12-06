import java.io.IOException;
import java.io.InputStream;
import javax.microedition.lcdui.*;
import javax.microedition.midlet.*;

public class Startup extends MIDlet implements CommandListener {
	
	int levelIndex;
	boolean[] completedLevels = new boolean[16];
	
	Command exitCommand = new Command("Quit", Command.EXIT, 0);
	
	Command resumeGame = new Command("Resume", Command.SCREEN, 0);
	
	Command startGame = new Command("Start", Command.OK, 1);
	
	Command returnMain = new Command("Quit", Command.BACK, 0);
	
	Command resetLevel = new Command("Reset", Command.SCREEN, 0);
	
	Command selectLevel = new Command("Select Level", Command.SCREEN, 0);
	
	Form selectLevelForm = new Form("Level");
	ChoiceGroup selectLevelChoices = new ChoiceGroup("Level Number", ChoiceGroup.EXCLUSIVE);
	Command selectLevelAccept = new Command("OK", Command.OK, 0);
	
	Alert selectLevelAlert = new Alert("Select Level", "Are you sure you want to change level?\nYour current progress will be lost.", null, AlertType.WARNING);
	Alert resetLevelAlert = new Alert("Reset", "Are you sure you want to reset the level?\nYour current progress will be lost.", null, AlertType.WARNING);
	Command alertDismiss = new Command("Cancel", Command.BACK, 1);
	
	private TitleScreen title;
	
	private GameScreen game;
	
	protected final void startApp() throws MIDletStateChangeException {
		// Initialise title screen
		this.title = new TitleScreen();
		this.title.addCommand(this.exitCommand);
		this.title.addCommand(this.startGame);
		this.title.setCommandListener(this);
		
		// Level select form
		for (int i = 0; i < 16; ++i) {
			this.selectLevelChoices.append("Level " + (i + 1), null);
		}
		this.selectLevelForm.append(selectLevelChoices);
		this.selectLevelForm.addCommand(selectLevelAccept);
		this.selectLevelForm.addCommand(alertDismiss);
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
					if (this.game.board[column][row] == 27 || this.game.board[column][row] == 28) {
						this.game.cursorX = column;
						this.game.cursorY = row;
					}
				}
			} 
			inputStream.close();
			this.game.gameOver = false;
			this.levelIndex = levelIndex;
		} catch (IOException ex) { } 
	}
	
	boolean levelInInitialState() {
		boolean result = true;
		try {
			InputStream inputStream = getClass().getResourceAsStream("/levels");
			for (int i = 0; i < levelIndex * GameScreen.BOARD_WIDTH * GameScreen.BOARD_HEIGHT; i++) {
				inputStream.read(); 
			}
			for (int row = 0; result && row < GameScreen.BOARD_HEIGHT; row++) {
				for (int column = 0; result && column < GameScreen.BOARD_WIDTH; column++) {
					if (this.game.board[column][row] != inputStream.read()) {
						result = false;
					}
				}
			} 
			inputStream.close();
		} catch (IOException ex) { } 
		return result;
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
				this.title.removeCommand(this.startGame);
			}
			display.setCurrent(this.title);
		} else if (c == this.resetLevel) {
			if (display.getCurrent() == this.resetLevelAlert || levelInInitialState()) {
				loadLevel(this.levelIndex);
				display.setCurrent(this.game);
			} else {
				// Alert throws IllegalStateException on some devices, so skip if it does that
				try {
					this.resetLevelAlert.removeCommand(alertDismiss);
					this.resetLevelAlert.removeCommand(resetLevel);
					this.resetLevelAlert.addCommand(alertDismiss);
					this.resetLevelAlert.addCommand(resetLevel);
					this.resetLevelAlert.setCommandListener(this);
					display.setCurrent(this.resetLevelAlert);
				} catch (IllegalStateException ex) {
					loadLevel(this.levelIndex);
					display.setCurrent(this.game);
				}
			}
		} else if (c == this.startGame) {
			loadLevel(0);
			display.setCurrent(this.game);
		} else if (c == this.selectLevel) {
			this.selectLevelChoices.setSelectedIndex(this.levelIndex, true);
			for (int i = 0; i < this.selectLevelChoices.size(); ++i) {
				String completion = "";
				if (this.completedLevels[i]) completion = " (Done)";
				this.selectLevelChoices.set(i, "Level " + (i + 1) + completion, null);
			}
			display.setCurrent(this.selectLevelForm);
		} else if (c == this.selectLevelAccept) {
			if (this.selectLevelChoices.getSelectedIndex() == this.levelIndex) {
				display.setCurrent(this.game);
			} else if (display.getCurrent() == this.selectLevelAlert || levelInInitialState()) {
				loadLevel(this.selectLevelChoices.getSelectedIndex());
				display.setCurrent(this.game);
			} else {
				// Alert throws IllegalStateException on some devices, so skip if it does that
				try {
					this.selectLevelAlert.removeCommand(alertDismiss);
					this.selectLevelAlert.removeCommand(selectLevelAccept);
					this.selectLevelAlert.addCommand(alertDismiss);
					this.selectLevelAlert.addCommand(selectLevelAccept);
					this.selectLevelAlert.setCommandListener(this);
					display.setCurrent(this.selectLevelAlert);
				} catch (IllegalStateException ex) {
					loadLevel(this.selectLevelChoices.getSelectedIndex());
					display.setCurrent(this.game);
				}
			}
		} else if (c == this.alertDismiss) {
			display.setCurrent(this.game);
		}  else if (c == List.SELECT_COMMAND) {
			// Triggered by the game after a level is completed
			display.setCurrent(new Alert("Well Done", "Well Done!\nYou have completed level " + (this.levelIndex + 1) + "!", null, AlertType.CONFIRMATION), this.game);
			completedLevels[this.levelIndex] = true;
			for (int i = 0; i < 16; ++i) {
				int newLevel = (this.levelIndex + i + 1) % 16;
				if (!this.completedLevels[newLevel]) {
					loadLevel(newLevel);
					return;
				}
			}
			// If we get this far, all levels have been completed.
			for (int i = 0; i < 16; ++i) {
				this.completedLevels[i] = false;
			}
			this.title.removeCommand(this.resumeGame);
			this.title.addCommand(this.startGame); 
			this.loadLevel(0);
			display.setCurrent(new Alert("Well Done", "Well Done!\nYou have completed all of the levels!", null, AlertType.CONFIRMATION), this.title);
		} 
	}
	
	protected final void destroyApp(boolean unconditional) throws MIDletStateChangeException {}
	
	protected final void pauseApp() {}
}
