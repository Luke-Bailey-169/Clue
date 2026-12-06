package clueGame;

import java.awt.Color;
import java.awt.Graphics;
import java.util.Map;

import javax.swing.JPanel;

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

                board.getCell(row, col).draw(g, x, y, gridCellWidth, gridCellHeight);
            }
        }

        Map<String, Player> players = board.getPlayers();
        for (String p : players.keySet()) {
            players.get(p).draw(g, gridCellWidth, gridCellHeight);
        }
    }
}
