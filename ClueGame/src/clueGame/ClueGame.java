package clueGame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;


/**
 * @author Ryan Steinglass
 * @author Luke Bailey
 * 
 * ClueGame
 */
public class ClueGame extends JFrame {
	private static Board board;

	private static GameControlPanel controlPanel;
	private static KnownCardsPanel cardsPanel;
	private static BoardPanel boardPanel;
	
	public ClueGame(Board board) {
		controlPanel = new GameControlPanel();
		cardsPanel = new KnownCardsPanel(board);
		boardPanel = new BoardPanel();
	}

    public static void main(String[] args) {
        // Get the board instance and initialize so there are players and hands
		board = Board.getInstance();

		board.setConfigFiles("ClueLayout.csv", "ClueSetup.txt");
		board.initialize();

		ClueGame frame = new ClueGame(board);
		frame.setSize(750, 1300);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setTitle("Clue Game");
		

		JPanel p0 = new JPanel();
		p0.setLayout(new GridLayout(2,0, 5, 5));

		JPanel p1 = new JPanel();
		p1.setLayout(new GridLayout(0,2, 5, 5));
		p0.add(p1);
		
		// board panel
		p1.add(boardPanel);

		// cards panel
		p1.add(cardsPanel);

		// control panel
		p0.add(controlPanel);
		

		frame.add(p0);

		frame.repaint();

		frame.setVisible(true);


		cardsPanel.updatePanels();
    }
}
