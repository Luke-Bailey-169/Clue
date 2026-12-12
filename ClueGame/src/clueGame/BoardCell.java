package clueGame;

import java.util.HashSet;
import java.util.Set;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;

/**
 * @author Ryan Steinglass
 * 
 * BoardCell
 */
public class BoardCell {
	private int row;
	private int col;
	private char initial;
	private DoorDirection doorDirection;
	private boolean roomLabel;
	private boolean roomCenter;
	private char secretPassage;
	private Set<BoardCell> adjList;

	private boolean isRoom = false;
	private boolean isOccupied = false;

	protected Board board;

	/*
	--------------------------------------------------
					   Constructor
	--------------------------------------------------
	 */

	/**
	 * Constructor that includes all inputs
	 */
	public BoardCell(int row, int col, char initial, DoorDirection doorDirection, boolean roomLabel, boolean roomCenter, char secretPassage) {
		this.row = row;
		this.col = col;
		this.initial = initial;

		this.doorDirection = doorDirection;
		this.roomLabel = roomLabel;
		this.roomCenter = roomCenter;
		this.secretPassage = secretPassage;

		adjList = new HashSet<BoardCell>();
		board = Board.getInstance();
	}


	/*
	--------------------------------------------------
						Methods
	--------------------------------------------------
	 */

	/**
	 * Adds a cell to this cell's adjacency list
	 * 
	 * @param adj the cell to be added
	 */
	public void addAdj(BoardCell adj) {
		adjList.add(adj);
	}

	/**
	 * Makes the BoardCell draw itself
	 * 
	 * @param g The graphics objects to draw itself with
	 */
	public void draw(Graphics g, int x, int y, int width, int height, Set<BoardCell> targets) {
		boolean isTarget = targets != null && (targets.contains(this) || targets.contains(board.getRoom(initial).getCenterCell()));

		// draw the cell
		switch (initial) {
		case ('W') -> g.setColor(new Color(254, 254, 3));	// Walkway - #FEFE03
		case ('X') -> g.setColor(new Color(0, 0, 0));		// Unused - #000000
		default -> {
			// if im the room label, draw the room name
			if (roomLabel) {
				g.setColor(new Color(6, 6, 219));	// room name - #0606DB
				String roomName = board.getRoom(initial).getName();
				g.setFont(new Font("font", 1, 12));

				g.drawString(roomName, (x + (width / 2)) - (g.getFontMetrics().stringWidth(roomName) / 2), y);
			} else if (secretPassage != '\0') { // If it is a secret passage
				// Fill color
				g.setColor(Color.green);
				g.fillRect(x, y, width, height);
				
				// Draw S
				g.setFont(new Font("font", 1, 20));
				g.setColor(new Color(6, 6, 219));
				g.drawString("S", x + width / 4, y + (4 * height / 5));
			}
			
			if (isTarget) {
				g.setColor(new Color(0, 0, 0, 50));
				g.fillRect(x, y, width, height);
			}

			return;
		}
		}
		g.fillRect(x, y, width, height);

		// draw the outline
		g.setColor(Color.BLACK);
		g.drawRect(x, y, width, height);


		if (isTarget) {
			g.setColor(new Color(0, 0, 0, 50));
			g.fillRect(x, y, width, height);
		}

		// draw doors
		int doorThickness = width / 10;
		g.setColor(new Color(6, 6, 219));	// Door - #0606DB
		switch (doorDirection) {
		case DoorDirection.UP -> g.fillRect(x, y - doorThickness, width, doorThickness);
		case DoorDirection.DOWN -> g.fillRect(x, y + height, width, doorThickness);
		case DoorDirection.LEFT -> g.fillRect(x - doorThickness, y, doorThickness, height);
		case DoorDirection.RIGHT -> g.fillRect(x + width, y, doorThickness, height);
		default -> {}
		}
	}


	/*
	--------------------------------------------------
					Getters/Setters
	--------------------------------------------------
	 */

	public int getRow() {
		return row;
	}

	public int getCol() {
		return col;
	}

	public char getInitial() {
		return initial;
	}

	public DoorDirection getDoorDirection() {
		return doorDirection;
	}

	public char getSecretPassage() {
		return secretPassage;
	}

	public Set<BoardCell> getAdjList() {
		return adjList;
	}

	public boolean isLabel() {
		return roomLabel;
	}

	public boolean isRoomCenter() {
		return roomCenter;
	}

	public boolean isDoorway() {
		return (doorDirection != DoorDirection.NONE);
	}

	public boolean isWalkway() {
		return (initial == 'W');
	}

	// Sets the boolean that tracks if this cell is part of a room
	public void setIsRoom(boolean room) {
		isRoom = room;
	}

	// Gets the isRoom boolean
	public boolean isRoom() {
		return isRoom;
	}

	// Sets the boolean that tracks if this cell is occupied by a player
	public void setOccupied(boolean occupied) {
		isOccupied = occupied;
	}

	// Gets if this cell is occupied
	public boolean isOccupied() {
		return (roomCenter) ? false : isOccupied;
	}


	/**
	 * toString method
	 */
	@Override
	public String toString() {
		return "TestBoardCell [row=" + row + ", column=" + col + "]";
	}
}
