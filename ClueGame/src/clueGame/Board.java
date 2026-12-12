package clueGame;

import java.awt.Color;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;
import java.util.Set;

import java.util.Map;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

/**
 * @author Ryan Steinglass
 * @author Luke Bailey
 * 
 * Board
 */
public class Board {
	private BoardCell[][] grid;
	private int numRows;
	private int numColumns;
	private String layoutConfigFile;
	private String setupConfigFile;
	private Map<Character, Room> roomMap;

	private Set<BoardCell> targets;
	private Set<BoardCell> visited;

	// map of player names and players
	private Map<String, Player> players;

	private Player humanPlayer;

	private Solution theAnswer;
	private Map<String, Card> deck;
	
	private Player currentPlayer;
	private Player[] pArray;
	
	private BoardPanel boardPanel;
	private GameControlPanel controlPanel;
	private KnownCardsPanel cardsPanel;

	/*
	 * variable and methods used for singleton pattern
	 */
	private static Board theInstance = new Board();
	// constructor is private to ensure only one can be created
	private Board() {
		super();
	}
	// this method returns the only Board
	public static Board getInstance() {
		return theInstance;
	}
	/*
	 * initialize the board (since we are using singleton pattern)
	 */
	public void initialize() {
		this.targets = new HashSet<BoardCell>();
		this.visited = new HashSet<BoardCell>();

		

		try {
			loadSetupConfig();
			loadLayoutConfig();
		} catch (Exception e) {
			System.out.println(e.getMessage());
			return;
		}

		deal();
		setAdjacencies();
	}


	/*
	--------------------------------------------------
					  Class Methods
	--------------------------------------------------
	 */

	/**
	 * Sets the config files
	 * 
	 * @param layoutConfigFile csv file
	 * @param setupConfigFile txt file
	 */
	public void setConfigFiles(String layoutConfigFile, String setupConfigFile) {
		this.layoutConfigFile = "data/" + layoutConfigFile;
		this.setupConfigFile = "data/" + setupConfigFile;
	}

	/**
	 * loads the setup config
	 */
	public void loadSetupConfig() throws FileNotFoundException, BadConfigFormatException {
		this.players = new HashMap<String, Player>();
		this.deck = new HashMap<String, Card>();

		// initialize the roomMap
		roomMap = new HashMap<Character, Room>();

		// read the input file
		File setupFile = new File(setupConfigFile);

		try (Scanner reader = new Scanner(setupFile)) {
			while (reader.hasNextLine()) {
				String[] line = reader.nextLine().split(", ");


				if (line[0].charAt(0) != '/') {
					if (line[0].equals("Room") && line.length == 3) {
						// make a room
						Room room = new Room(line[1]);
						roomMap.put(line[2].charAt(0), room);

						// make a card
						Card card = new Card(line[1], CardType.ROOM);
						deck.put(line[1], card);

					} else if (line[0].equals("Space") && line.length == 3) {
						// make a room
						Room room = new Room(line[1]);
						roomMap.put(line[2].charAt(0), room);

					} else if (line[0].equals("Person") && line.length == 6) {
						// make a player
						Color color;
						// Set the color variable
						color = switch (line[5]) {
							case "Red" -> Color.red;
							case "Orange" -> Color.orange;
							case "Cyan" -> Color.cyan;
							case "Green" -> Color.green;
							case "White" -> Color.white;
							default -> Color.magenta;
						};
						Player player;
						if (line[1].equals("Human")) {
							// make a human player
							player = new HumanPlayer(line[2], color, Integer.parseInt(line[3]), Integer.parseInt(line[4]));
							humanPlayer = player;
							currentPlayer = humanPlayer;
						} else {
							// make a computer player
							player = new ComputerPlayer(line[2], color, Integer.parseInt(line[3]), Integer.parseInt(line[4]));
						}
						players.put(line[2], player);

						// make a card
						Card card = new Card(line[2], CardType.PERSON);
						deck.put(line[2], card);

					} else if (line[0].equals("Weapon") && line.length == 2) {
						// make a card
						Card card = new Card(line[1], CardType.WEAPON);
						deck.put(line[1], card);

					} else {
						// if formatting is wrong
						throw new BadConfigFormatException("Setup file formatted incorrectly");
					}
				}
			}

			pArray = new Player[players.size()];
			int i = 0;
			for (String p : players.keySet()) {
				pArray[i++] = players.get(p);
			}

		} catch (FileNotFoundException e) {
			throw e;
		}
	}

	/**
	 * Creates and populates the board using layoutConfigFile
	 */
	public void loadLayoutConfig() throws FileNotFoundException, BadConfigFormatException {
		// read the input file into an ArrayList of strings
		File layoutFile = new File(layoutConfigFile);

		ArrayList<String> lines = new ArrayList<String>();

		try (Scanner reader = new Scanner(layoutFile)) {
			while (reader.hasNextLine()) {
				lines.add(reader.nextLine());
			}
		} catch (FileNotFoundException e) {
			throw e;
		}

		// set numRows and numColumns
		numColumns = lines.get(0).split(",").length;
		numRows = lines.size();

		// create and populate the grid
		grid = new BoardCell[numRows][numColumns];

		for (int row = 0; row < numRows; row++) {
			String[] line = lines.get(row).split(",");

			// Check for board being rectangle
			if (line.length != numColumns) {
				throw new BadConfigFormatException("Board layout file does not contain the same number of columns in every row");
			}

			for (int col = 0; col < numColumns; col++) {
				String cellString = line[col];

				char initial = cellString.charAt(0);

				if (!roomMap.containsKey(initial)) {
					throw new BadConfigFormatException("Layout file includes room that does not exist");
				}

				// set default values for fields involving special properties
				DoorDirection doorDirection = DoorDirection.NONE;
				boolean roomCenter = false;
				boolean roomLabel = false;
				char secretPassage = '\0';	// default value so it can be passed to the BoardCell constructor

				// if the cell has a special property (ex. door, room center, secret passage, etc.)
				// then set the appropriate variables.
				if (cellString.length() == 2) {
					switch (cellString.charAt(1)) {
					case '^':	// up door
						doorDirection = DoorDirection.UP;
						break;
					case '>':	// right door
						doorDirection = DoorDirection.RIGHT;
						break;
					case 'v':	// down door
						doorDirection = DoorDirection.DOWN;
						break;
					case '<':	// left door
						doorDirection = DoorDirection.LEFT;
						break;
					case '*':	// room center
						roomCenter = true;
						break;
					case '#':	// room label
						roomLabel = true;
						break;
					default:	// secret passage
						secretPassage = cellString.charAt(1);
					}
				}

				grid[row][col] = new BoardCell(row, col, initial, doorDirection, roomLabel, roomCenter, secretPassage);
				if (initial != 'W' && initial != 'X') {
					grid[row][col].setIsRoom(true);
				}

				// Set room centers and labels
				if (roomCenter) {
					getRoom(initial).setCenterCell(grid[row][col]);
				}
				if (roomLabel) {
					getRoom(initial).setLabelCell(grid[row][col]);
				}
			}
		}
	}

	/**
	 * Sets the adjacency lists for all the cells
	 */
	private void setAdjacencies() {
		// set up adjacency lists
		for (int row = 0; row < numRows; row++) {
			for (int col = 0; col < numColumns; col++) {
				BoardCell cell = getCell(row, col);


				// proccess adjacent cells for walkways
				if (cell.getInitial() == 'W') {
					BoardCell adj = null;
					// up
					if ((row - 1) >= 0) {
						adj = getCell(row - 1, col);

						if (adj.getInitial() == cell.getInitial() && !adj.isRoom()) {
							cell.addAdj(adj);
						}

						if (adj.isDoorway()) {
							adj.addAdj(cell);
						}
					}

					// down
					if ((row + 1) < numRows) {
						adj = getCell(row + 1, col);

						if (adj.getInitial() == cell.getInitial() && !adj.isRoom()) {
							cell.addAdj(adj);
						}

						if (adj.isDoorway()) {
							adj.addAdj(cell);
						}
					}

					// left
					if ((col - 1) >= 0) {
						adj = getCell(row, col - 1);

						if (adj.getInitial() == cell.getInitial() && !adj.isRoom()) {
							cell.addAdj(adj);
						}

						if (adj.isDoorway()) {
							adj.addAdj(cell);
						}
					}

					// right
					if ((col + 1) < numColumns) {
						adj = getCell(row, col + 1);

						if (adj.getInitial() == cell.getInitial() && !adj.isRoom()) {
							cell.addAdj(adj);
						}

						if (adj.isDoorway()) {
							adj.addAdj(cell);
						}
					}

				}


				// proccess doorways
				if (cell.isDoorway()) {
					Room adjRoom = null;

					switch (cell.getDoorDirection()) {
					case DoorDirection.LEFT:
						adjRoom = getRoom(getCell(row, col - 1));
						break;
					case DoorDirection.RIGHT:
						adjRoom = getRoom(getCell(row, col + 1));
						break;
					case DoorDirection.UP:
						adjRoom = getRoom(getCell(row - 1, col));
						break;
					case DoorDirection.DOWN:
						adjRoom = getRoom(getCell(row + 1, col));
						break;
					case DoorDirection.NONE:
						break;
					}

					BoardCell target = adjRoom.getCenterCell();

					cell.addAdj(target);
					target.addAdj(cell);
				}

				// proccess secret passages
				if (cell.getSecretPassage() != '\0') {
					BoardCell adjSecret = getRoom(cell.getSecretPassage()).getCenterCell();
					BoardCell center = getRoom(cell).getCenterCell();
					center.addAdj(adjSecret);
					adjSecret.addAdj(center);
				}
			}
		}
	}

	/**
	 * Deals the cards to the various players, and sets the solution
	 */
	public void deal() {
		// create shuffled deck
		ArrayList<String> shuffled = new ArrayList<String>();
		for (String cardName : deck.keySet()) {
			shuffled.add(cardName);
		}

		// create the solution

		int r;

		// get the solution room
		do {
			r = (int) (Math.random() * shuffled.size());
		} while (deck.get(shuffled.get(r)).getCardType() != CardType.ROOM);
		Card room = deck.get(shuffled.get(r));
		shuffled.remove(r);
		
		// get the solution person
		do {
			r = (int) (Math.random() * shuffled.size());
		} while (deck.get(shuffled.get(r)).getCardType() != CardType.PERSON);
		Card person = deck.get(shuffled.get(r));
		shuffled.remove(r);

		// get the solution weapon
		do {
			r = (int) (Math.random() * shuffled.size());
		} while (deck.get(shuffled.get(r)).getCardType() != CardType.WEAPON);
		Card weapon = deck.get(shuffled.get(r));
		shuffled.remove(r);

		theAnswer = new Solution(room, person, weapon);


		// deal the rest of the deck

		ArrayList<String> playerNames = new ArrayList<String>();
		for (String p : players.keySet()) {
			playerNames.add(p);
		}

		for (int i = 0; shuffled.size() > 0; i = (i + 1) % playerNames.size()) {
			r = (int) (Math.random() * shuffled.size());
			players.get(playerNames.get(i)).updateHand(deck.get(shuffled.get(r)));
			shuffled.remove(r);
		}
	}

	/**
	 * calculates the list of valid target cells for a turn's movement given a starting cell and path length
	 * stores the result in targets
	 * 
	 * @param startCell the cell you start on that turn
	 * @param pathLength the number of cells you must move that turn
	 */
	public void calcTargets(BoardCell startCell, int pathLength) {
		targets.clear();
		visited.clear();

		calcTargetsHelper(startCell, pathLength);
	}

	/**
	 * Helper method for calcTargets() to perform the recursion
	 * 
	 * @param currentCell the cell you are currently on during your movement
	 * @param pathLength the number of remaining steps you have this turn
	 */
	private void calcTargetsHelper(BoardCell currentCell, int pathLength) {
		// Base case
		if (pathLength == 0) {
			targets.add(currentCell);
			return;
		}
		if (currentPlayer.getCanStay()) {
			targets.add(getCell(currentPlayer.getRow(), currentPlayer.getCol()));
			currentPlayer.setCanStay(false);
		}

		visited.add(currentCell);  // add the current cell to visited
		
		// recursively call the method on all adjacent cells, as long as the cell can be entered
		for (BoardCell adjCell : currentCell.getAdjList()) {
			if (!adjCell.isOccupied() && !visited.contains(adjCell)) {

				// if the cell is a room, use all remaining movement to enter it
				if (adjCell.isRoom()) {
					calcTargetsHelper(adjCell, 0);
				} else {
					calcTargetsHelper(adjCell, pathLength - 1);
				}
			}
		}

		visited.remove(currentCell);  // remove the current cell from visited
	}

	/**
	 * Returns true if accusation matches theAnswer (i.e. the player guessed who did it, where and with what).
	 * 
	 * @param accusation A Solution instance containing the accusation
	 * @return true if the accusation is correct
	 */
	public boolean checkAccusation(Solution accusation) {
		return theAnswer.equals(accusation);
	}

	/**
	 * Process all the players in turn, each to see if they can dispute the suggestion.
	 * 
	 * @param suggestingPlayer The player making the suggestion
	 * @param suggestion The suggestion being made
	 * @return The first card that that disputed the suggestion. If suggestion cannot be disputed, returns null
	 */
	public Card handleSuggestion(Player suggestingPlayer, Solution suggestion, BoardCell room) {
		controlPanel.setGuess(suggestion.getPerson().getCardName().toString() + ", " + suggestion.getWeapon().getCardName().toString() + ", " + suggestion.getRoom().getCardName().toString(), suggestingPlayer.getColor());
		
		suggestingPlayer.setPrevSuggestion(suggestion);
		
		players.get(suggestion.getPerson().getCardName()).move(room.getRow(), room.getCol());
		players.get(suggestion.getPerson().getCardName()).setCanStay(true);
		
		for (String p : players.keySet()) {
			if (!p.equals(suggestingPlayer.getName())) {
				Card disputeCard = players.get(p).disproveSuggestion(suggestion);

				if (disputeCard != null) {
					suggestingPlayer.updateSeen(disputeCard);
					
					if (suggestingPlayer.isHuman()) {
						controlPanel.setGuessResult(disputeCard.getCardName(), players.get(p).getColor());
						cardsPanel.updatePanels();
					} else {
						controlPanel.setGuessResult("Suggestion disproven!", players.get(p).getColor());
					}

					return disputeCard;
				} else {
					controlPanel.setGuessResult("No new clue", null);
				}
			}
		}
		


		return null;
	}
	
	public void setPanels(BoardPanel boardPanel, GameControlPanel control, KnownCardsPanel cards) {
		this.boardPanel = boardPanel;
		this.controlPanel = control;
		this.cardsPanel = cards;
	}


	/*
	--------------------------------------------------
					Getters/Setters
	--------------------------------------------------
	 */

	/**
	 * @return the number of rows in the board
	 */
	public int getNumRows() {
		return numRows;
	}

	/**
	 * @return the number of columns in the board
	 */
	public int getNumColumns() {
		return numColumns;
	}

	public Player getHumanPlayer() {
		return humanPlayer;
	}

	public Player getCurrentPlayer() {
		return currentPlayer;
	}

	public void nextPlayer() {
		for (int i = 0; i < players.size(); i++) {
			if (currentPlayer.getName().equals(pArray[i].getName())) {
				currentPlayer = pArray[(i + 1) % players.size()];
				break;
			}
		}
	}

	/**
	 * gets the list of target cells calculated by calcTargets()
	 * 
	 * @return the list of target cells
	 */
	public Set<BoardCell> getTargets() {
		return targets;
	}

	/**
	 * gets the room of a given cell
	 * 
	 * @return the room to which the given cell belongs
	 */
	public Room getRoom(BoardCell cell) {
		return getRoom(cell.getInitial());
	}

	/**
	 * gets the room with the given initial
	 * 
	 * @param roomInitial the initial of the room
	 * @return the room object corresponding to the given initial
	 */
	public Room getRoom(char roomInitial) {
		return roomMap.get(roomInitial);
	}

	/**
	 * gets the BoardCell at the given location
	 * 
	 * @return the BoardCell instance
	 */
	public BoardCell getCell(int row, int col) {
		return grid[row][col];
	}

	/**
	 * gets the adjacency list for the cell at the given location
	 */
	public Set<BoardCell> getAdjList(int row, int col) {
		return grid[row][col].getAdjList();
	}

	public Map<String, Player> getPlayers() {
		return players;
	}

	public Map<String, Card> getDeck() {
		return deck;
	}
	
	public Solution getSolution() {
		return theAnswer;
	}
}
