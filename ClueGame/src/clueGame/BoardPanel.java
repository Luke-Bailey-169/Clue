package clueGame;

import java.awt.Color;
import java.awt.Graphics;
import java.util.Map;

import javax.swing.JOptionPane;
import javax.swing.JPanel;

import java.awt.event.*;

/**
 * @author Ryan Steinglass
 * @author Luke Bailey
 * 
 * BoardPanel
 */
public class BoardPanel extends JPanel {
    private Board board;

    public BoardPanel() {
        board = Board.getInstance();

        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                System.out.println("Clicked at " + e.getX() + ", " + e.getY());

                // get the size of the panel
                int width = getWidth() - 25;
                int height = getHeight() - 25;

                // get the dimentions of a grid square based on the panel's size, and the dimentions of the board
                int gridCellWidth = width / board.getNumColumns();
                int gridCellHeight = height / board.getNumRows();

                int clickCol = e.getX() / (gridCellWidth + 1);
                int clickRow = e.getY() / (gridCellHeight + 1);

                // flow chart stuff
                Player currentPlayer = board.getCurrentPlayer();
                
                if (currentPlayer.finished) {
                	return;
                }
                
                // is it a human player's turn?
                if (!currentPlayer.isHuman()) {
                    return;
                }

                // clicked on target?
                BoardCell clickedOn = board.getCell(clickRow, clickCol);
                if (clickedOn.isRoom()) {
                	clickedOn = board.getRoom(clickedOn.getInitial()).getCenterCell();
                }
                if (board.getTargets().contains(clickedOn)) {
                    // move player
                    currentPlayer.move(clickedOn.getRow(), clickedOn.getCol());

                    // in roon?
                    if (clickedOn.isRoomCenter()) {
                        // TODO handle suggestion
                    	currentPlayer.createSuggestion(board.getRoom(clickedOn.getInitial()));


                        // TODO update result

                    }

                    currentPlayer.finished = true;
                } else {
                    JOptionPane.showMessageDialog(null, "You must select a valid target", "You must select a valid target", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });
    }

    
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        // get the size of the panel
        int width = getWidth() - 25;
        int height = getHeight() - 25;

        // get the dimentions of a grid square based on the panel's size, and the dimentions of the board
        int gridCellWidth = width / board.getNumColumns();
        int gridCellHeight = height / board.getNumRows();
        
        g.setColor(new Color(192, 192, 192));  // #C0C0C0
        g.fillRect(0, 0, board.getNumRows() * (gridCellWidth + 1), board.getNumRows() * (gridCellHeight + 1));
        g.setColor(Color.black);
        g.drawRect(0, 0, board.getNumRows() * (gridCellWidth + 1), board.getNumRows() * (gridCellHeight + 1));

        // make each BoardCell draw itself
        for (int row = 0; row < board.getNumRows(); row++) {
            for (int col = 0; col < board.getNumColumns(); col++) {
                int x = (gridCellWidth + 1) * col;
                int y = (gridCellHeight + 1) * row;

                board.getCell(row, col).draw(g, x, y, gridCellWidth, gridCellHeight, (board.getCurrentPlayer().isHuman() ? board.getTargets() : null));
            }
        }
        
        // Draw the players
        Map<String, Player> players = board.getPlayers();
        for (String p : players.keySet()) {
            players.get(p).draw(g, gridCellWidth, gridCellHeight);
        }
    }
}
