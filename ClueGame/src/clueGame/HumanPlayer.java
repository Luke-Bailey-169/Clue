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
		// Temporary method implementation, no actual behavior
		return null;
	}
	
	@Override
	public void updateSeen(Card seenCard) {
		seenCards.add(seenCard);
		// Update KnownCardsPanel
	}

	@Override
	public boolean isHuman() { return true; }
}
