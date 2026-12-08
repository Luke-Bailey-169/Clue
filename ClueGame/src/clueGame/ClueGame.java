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
		cardsPanel = new KnownCardsPanel(board);
		boardPanel = new BoardPanel();
		controlPanel = new GameControlPanel();
	}

    public static void main(String[] args) {
        // Get the board instance and initialize so there are players and hands
		board = Board.getInstance();

		board.setConfigFiles("ClueLayout.csv", "ClueSetup.txt");
		board.initialize();

		ClueGame frame = new ClueGame(board);
		frame.setSize(750, 800);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setTitle("Clue Game");
		

		
		
		// Add the sections to the frame
		frame.add(boardPanel, "Center");
		frame.add(cardsPanel, "East");
		frame.add(controlPanel, "South");
		board.setPanels(boardPanel, controlPanel, cardsPanel);

		frame.repaint();

		frame.setVisible(true);


		cardsPanel.updatePanels();

		JOptionPane.showMessageDialog(null, "You are Crazy Dave.\nCan you find the solution\nbefore the Computer players?", "Welcome to Clue", JOptionPane.INFORMATION_MESSAGE);



		Player humanPlayer = board.getHumanPlayer();

		// is current human player finished
//		if (!humanPlayer.finished) {
//			JOptionPane.showMessageDialog(null, "Human player is not finished", "Human player is not finished", JOptionPane.INFORMATION_MESSAGE);
//			return;
//		}

		// update current player
		Player currentPlayer = board.getCurrentPlayer();

		// roll the dice
		int diceRoll = (int) (Math.random() * 6) + 1;

		// calc targets
		BoardCell currentCell = board.getCell(currentPlayer.getRow(), currentPlayer.getCol());
		board.calcTargets(currentCell, diceRoll);

		// update control panel
		controlPanel.setCurrentTurn(currentPlayer.getName(), currentPlayer.getColor());
		controlPanel.setRollResult(diceRoll);

		Timer timer = new Timer(50, new ActionListener() { // Timer used to highlight target cells
            @Override public void actionPerformed(ActionEvent e) {
                frame.revalidate();
				frame.repaint();
            }
        }); timer.start();
    }
}
