package clueGame;

import java.awt.Color;
import java.util.ArrayList;
import java.awt.Graphics;

/**
 * @author Ryan Steinglass
 * @author Luke Bailey
 * 
 * Player
 */
public abstract class Player {
	public boolean finished;

	protected String name;
	protected Color color;
	protected int row;
	protected int col;
	protected Board board;
	
	protected boolean canStay;

	private ArrayList<Card> hand;
	protected ArrayList<Card> seenCards;
	
	private Solution prevSuggestion;

	public Player(String name, Color color, int row, int col) {
		this.name = name;
		this.color = color;
		this.row = row;
		this.col = col;

		this.hand = new ArrayList<Card>();
		this.seenCards = new ArrayList<Card>();
		this.canStay = false;
		this.finished = false;
		this.board = Board.getInstance();
	}

	/**
	 * Adds the card the player's hand
	 * 
	 * @param card
	 */
	public void updateHand(Card card) {
		hand.add(card);
		updateSeen(card);
	}
	
	public void updateSeen(Card seenCard) {
		if (seenCards.contains(seenCard)) {
			return;
		}
		seenCards.add(seenCard);
	}

	/**
	 * A player tries to dispute a suggestion with the cards in their hand.
	 * If the player cannot, null is returned.
	 * If a player can, the player returns the card.
	 * If is more than one card that can dispute the suggestion, one is randomly chosen.
	 * 
	 * @param suggestion
	 * @return A card that would disprove the suggestion
	 */
	public Card disproveSuggestion(Solution suggestion) {
		ArrayList<Card> disprovingCards = new ArrayList<Card>();

		for (Card card : hand) {
			if (card.equals(suggestion.getRoom()) || card.equals(suggestion.getPerson()) || card.equals(suggestion.getWeapon())) {
				disprovingCards.add(card);
			}
		}

		int r = (int) (Math.random() * disprovingCards.size());
		return (disprovingCards.size() > 0) ? disprovingCards.get(r) : null;
	}
	
	public void suggest(Room room) {
		Board board = Board.getInstance();
		Solution solution = createSuggestion(room);
		
		board.handleSuggestion(this, solution, room.getCenterCell());
	}

	public void draw(Graphics g, int width, int height) {
		int x = (width + 1) * col;
		int y = (height + 1) * row;
		
		// Set up array list of players so we can use their indices to displace them
		ArrayList<Player> players = new ArrayList<>();
		for (Player p : board.getPlayers().values()) {
			players.add(p);
		}
		// Check if square is occupied
		if (!this.isHuman()) {
			for (int i = 0; i < players.indexOf(this); i++) {
				if (players.get(i).getRow() == row && players.get(i).getCol() == col) {
					x += width / 2;
				}
			}
		}

		g.setColor(color);
		g.fillOval(x, y, width, height);
		g.setColor(Color.BLACK);
		g.drawOval(x, y, width, height);
	}

	public void move(int row, int col) {
		// Update previous cell to now be unoccupied
		BoardCell prevCell = board.getCell(this.row, this.col);
		prevCell.setOccupied(false);
		
		this.row = row;
		this.col = col;
		
		// Update new cell to be occupied
		BoardCell newCell = board.getCell(row, col);
		newCell.setOccupied(true);
	}
	
	public abstract Solution createSuggestion(Room room);

	public abstract boolean isHuman();

	public String getName() { return name; }
	public Color getColor() { return color; }
	public int getRow() { return row; }
	public int getCol() { return col; }
	public boolean getCanStay() { return canStay; }
	public void setCanStay(boolean canStay) { this.canStay = canStay; }
	public void setPrevSuggestion(Solution suggestion) { prevSuggestion = suggestion; }
	public Solution getPrevSuggestion() { return prevSuggestion; }

	public ArrayList<Card> getHand() { return hand; }
	public ArrayList<Card> getSeen() { return seenCards; }
}
