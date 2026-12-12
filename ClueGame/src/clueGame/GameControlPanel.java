package clueGame;

import java.awt.GridLayout;
import java.awt.Color;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.LineBorder;

/**
 * @author Ryan Steinglass
 * @author Luke Bailey
 * 
 * GameControlPanel
 */
public class GameControlPanel extends JPanel {

    private JPanel panel_1 = new JPanel();
        private JPanel panel_1_1 = new JPanel();
            private JLabel label_1_1_1 = new JLabel("Whose turn?", SwingConstants.CENTER);
            private JTextField currentTurnField = new JTextField(20);

        private JPanel panel_1_2 = new JPanel();
            private JLabel label_1_2_1 = new JLabel("Roll:");
            private JTextField rollResultField = new JTextField(7);

        private JButton accuseButton = new JButton("Make Accusation");
        private JButton nextButton = new JButton(">>> NEXT! >>>");

    private JPanel panel_2 = new JPanel();
        private JPanel panel_2_1 = new JPanel();
            private JTextField guessField = new JTextField();

        private JPanel panel_2_2 = new JPanel();
            private JTextField guessResultField = new JTextField();


	public GameControlPanel() {

		// Create a layout with 2 rows
		setLayout(new GridLayout(2, 0));

        panel_1.setLayout(new GridLayout(1, 4));
        add(panel_1);
        add(panel_2);

        panel_1.add(panel_1_1);
        panel_1.add(panel_1_2);
        panel_1.add(accuseButton);
        panel_1.add(nextButton);

        panel_1_1.setLayout(new GridLayout(3, 0));
        panel_1_1.add(label_1_1_1);
        currentTurnField.setEditable(false);
        currentTurnField.setText("placeholder");
        currentTurnField.setBackground(new Color(255, 221, 111));
        panel_1_1.add(currentTurnField);

        panel_1_2.add(label_1_2_1);
        rollResultField.setEditable(false);
        rollResultField.setText("placeholder");
        panel_1_2.add(rollResultField);


        panel_2.setLayout(new GridLayout(0, 2));
        panel_2.add(panel_2_1);
        panel_2.add(panel_2_2);

        panel_2_1.setLayout(new GridLayout(1, 0));
        panel_2_1.setBorder(BorderFactory.createTitledBorder(new LineBorder(Color.black, 1), "Guess"));
        panel_2_1.add(guessField);

        guessField.setText("None");
        guessField.setEditable(false);

        panel_2_2.setLayout(new GridLayout(1, 0));
        panel_2_2.setBorder(BorderFactory.createTitledBorder(new LineBorder(Color.black, 1), "Guess Result"));
        panel_2_2.add(guessResultField);

        guessResultField.setText("None");
        guessResultField.setEditable(false);


        nextButton.addActionListener(e -> {
            Board b = Board.getInstance();

            Player humanPlayer = b.getHumanPlayer();

            // is current human player finished
            if (!humanPlayer.finished) {
                JOptionPane.showMessageDialog(null, "Human player is not finished", "Human player is not finished", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            // update current player
            b.nextPlayer();
            Player currentPlayer = b.getCurrentPlayer();

            // roll the dice
            int diceRoll = (int) (Math.random() * 6) + 1;

            // calc targets
            BoardCell currentCell = b.getCell(currentPlayer.getRow(), currentPlayer.getCol());
            b.calcTargets(currentCell, diceRoll);

            // update control panel
            setCurrentTurn(currentPlayer.getName(), currentPlayer.getColor());
            setRollResult(diceRoll);

            // is new player human
            if (currentPlayer.isHuman()) {
                // flag unfinished
                currentPlayer.finished = false;
            } else {
                ComputerPlayer c = (ComputerPlayer) currentPlayer;
                // do accusation?
                if (c.shouldAccuse()) {
                	String wName = b.getSolution().getWeapon().getCardName();
            		String rName = b.getSolution().getRoom().getCardName();
            		String pName = b.getSolution().getPerson().getCardName();
                    boolean correct = b.checkAccusation(c.getPrevSuggestion());
                    if (correct) {
                    	JOptionPane.showMessageDialog(null, "A computer player got the solution. You lose!\n The solution was: " + pName + " in the " + rName + " with the " + wName);
                    }
                    System.exit(0);
                }
                
                // do move
                BoardCell target = c.selectTarget(diceRoll);
                currentPlayer.move(target.getRow(), target.getCol());

                // make suggestion?
                if (target.isRoomCenter()) {
                    Card disputeCard = b.handleSuggestion(currentPlayer, currentPlayer.createSuggestion(b.getRoom(target)), target);
                    if (disputeCard == null && !c.getSeen().contains(b.getDeck().get(b.getRoom(b.getCell(c.getRow(), c.getCol())).getName()))) {
                    	c.setWillAccuse(true);
                    }
                }
            }
        });
        
        accuseButton.addActionListener(e -> {
        	Board b = Board.getInstance();
        	
        	Player human = b.getHumanPlayer();
        	
        	// If human player is finished, then it's either not their turn or they moved already
        	if (human.finished) {
        		JOptionPane.showMessageDialog(null, "Cannot make an accusation right now", "Bad Accusation", JOptionPane.INFORMATION_MESSAGE);
        		return;
        	}
        	
        	SuggestionDialog accusationPanel = new SuggestionDialog(null);
        	accusationPanel.setVisible(true);
        	
        	if (accusationPanel.isSubmitted()) {
        		Solution accusation = accusationPanel.getSuggestion();
        		String wName = b.getSolution().getWeapon().getCardName();
        		String rName = b.getSolution().getRoom().getCardName();
        		String pName = b.getSolution().getPerson().getCardName();
        		
        		if (b.checkAccusation(accusation)) {
        			JOptionPane.showMessageDialog(null, "Congrats! You Win!\n The solution was: " + pName + " in the " + rName + " with the " + wName);
        		} else {
        			JOptionPane.showMessageDialog(null, "Incorrect. You lose\n The solution was: " + pName + " in the " + rName + " with the " + wName);
        		}
        		
        		System.exit(0);
        	}
        });
	}

    public void setGuess(String guess, Color color) {
    	guessField.setBackground(color);
        guessField.setText(guess);
    }

    public void setGuessResult(String guessResult, Color backgroundColor) {
    	guessResultField.setBackground(backgroundColor);
    	guessResultField.setText(guessResult);
    }

    public void setRollResult(int roll) {
        rollResultField.setText(Integer.toString(roll));
    }

    public void setCurrentTurn(String currentTurn, Color color) {
    	currentTurnField.setBackground(color);
        currentTurnField.setText(currentTurn);
    }
	
	// public static void main(String[] args) {
	// 	GameControlPanel panel = new GameControlPanel();  // create the panel
	// 	JFrame frame = new JFrame();  // create the frame 
	// 	frame.setContentPane(panel); // put the panel in the frame
	// 	frame.setSize(750, 180);  // size the frame
	// 	frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // allow it to close
	// 	frame.setVisible(true); // make it visible

    //     panel.setCurrentTurn("Crazy Dave");
    //     panel.setRollResult(5);
    //     panel.setGuess("Not so Crazy Dave");
    //     panel.setGuessResult("Nope!");
	// }
}
