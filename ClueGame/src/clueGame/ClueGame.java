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
		frame.setSize(1600, 1600);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setTitle("Clue Game");
		

		JPanel p0 = new JPanel();
		p0.setLayout(new GridBagLayout());
		GridBagConstraints c = new GridBagConstraints();

		JPanel p1 = new JPanel();
		c.fill = GridBagConstraints.HORIZONTAL;
		c.ipady = 0;
		c.weighty = 1;
		c.gridwidth = 2;
		c.gridx = 0;
		c.gridy = 0;
		p0.add(p1, c);


		JPanel p2 = new JPanel();
		c.fill = GridBagConstraints.HORIZONTAL;
		c.ipady = 0;
		c.weighty = 0;
		c.gridwidth = 1;
		c.gridx = 0;
		c.gridy = 1;
		p0.add(p2, c);


		p1.setLayout(new GridBagLayout());
		
		// board panel
		c.ipadx = 1000;
		c.ipady = 1125;
		c.gridx = 0;
		c.gridy = 0;
		c.weightx = 1;
		p1.add(boardPanel, c);

		// cards panel
		c.ipadx = 360;
		c.ipady = 750;
		c.gridx = 1;
		c.gridy = 0;
		c.weightx = 0;
		p1.add(cardsPanel, c);

		// control panel
		p2.setLayout(new GridBagLayout());
		c.ipadx = 1050;
		c.ipady = 100;
		c.gridx = 0;
		c.gridy = 0;
		c.weightx = 0;
		p2.add(controlPanel, c);
		

		frame.add(p0);

		frame.repaint();

		frame.setVisible(true);


		cardsPanel.updatePanels();
    }
}
