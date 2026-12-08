package clueGame;

import java.awt.Color;

/**
 * @author Ryan Steinglass
 * @author Luke Bailey
 * 
 * HumanPlayer
 */
public class HumanPlayer extends Player {

	public HumanPlayer(String name, Color color, int row, int col) {
		super(name, color, row, col);
	}
	
	public Solution createSuggestion(Room room) {
		// Create SuggestionDialog and get the result
		SuggestionDialog popup = new SuggestionDialog(room);
		popup.setVisible(true);
		
		if (popup.isSubmitted()) {
			Board.getInstance().handleSuggestion(this, popup.getSuggestion(), room.getCenterCell());
		}
		
		return null;
	}

	@Override
	public boolean isHuman() { return true; }
}
