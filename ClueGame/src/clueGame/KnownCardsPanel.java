package clueGame;

import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.LineBorder;

import java.awt.Color;
import java.awt.GridLayout;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;

/**
 * @author Ryan Steinglass
 * @author Luke Bailey
 * 
 * CardsPanel
 */
public class KnownCardsPanel extends JPanel {
	private JLabel handLabelPeople = new JLabel("In Hand:");
	private JLabel seenLabelPeople = new JLabel("Seen:");
	private JLabel handLabelRooms = new JLabel("In Hand:");
	private JLabel seenLabelRooms = new JLabel("Seen:");
	private JLabel handLabelWeapons = new JLabel("In Hand:");
	private JLabel seenLabelWeapons = new JLabel("Seen:");

	private JPanel people = new JPanel();
	private JPanel peopleHand = new JPanel();
	private JPanel peopleSeen = new JPanel();
	
	private JPanel rooms = new JPanel();
	private JPanel roomsHand = new JPanel();
	private JPanel roomsSeen = new JPanel();

	private JPanel weapons = new JPanel();
	private JPanel weaponsHand = new JPanel();
	private JPanel weaponsSeen = new JPanel();

	private static Player player;
	private static Board board;
	private static Map<String, Player> players;

	public KnownCardsPanel(Board board) {
		// Get the human player 
		players = board.getPlayers();
		for (Player testPlayer : players.values()) {
			if (testPlayer.isHuman()) {
				player = testPlayer;
				break;
			}
		}

		// Create layout with 1 column
		setLayout(new GridLayout(0,1));

		add(people);
		add(rooms);
		add(weapons);

		people.setLayout(new GridLayout(0,1));
		people.setBorder(BorderFactory.createTitledBorder(new LineBorder(Color.black, 1), "People"));
		people.add(handLabelPeople);
		peopleHand.setLayout(new GridLayout(0,1));
		people.add(peopleHand);
		startField(peopleHand);
		people.add(seenLabelPeople);
		peopleSeen.setLayout(new GridLayout(0,1));
		people.add(peopleSeen);
		startField(peopleSeen);

		rooms.setLayout(new GridLayout(0,1));
		rooms.setBorder(BorderFactory.createTitledBorder(new LineBorder(Color.black, 1), "Rooms"));
		rooms.add(handLabelRooms);
		roomsHand.setLayout(new GridLayout(0,1));
		rooms.add(roomsHand);
		startField(roomsHand);
		rooms.add(seenLabelRooms);
		roomsSeen.setLayout(new GridLayout(0,1));
		rooms.add(roomsSeen);
		startField(roomsSeen);

		weapons.setLayout(new GridLayout(0,1));
		weapons.setBorder(BorderFactory.createTitledBorder(new LineBorder(Color.black, 1), "Weapons"));
		weapons.add(handLabelWeapons);
		weaponsHand.setLayout(new GridLayout(0,1));
		weapons.add(weaponsHand);
		startField(weaponsHand);
		weapons.add(seenLabelWeapons);
		weaponsSeen.setLayout(new GridLayout(0,1));
		weapons.add(weaponsSeen);
		startField(weaponsSeen);

	}

	private void startField(JPanel panel) { // Method used in constructor to start every category with a "None" text field
		JTextField textField = new JTextField();
		textField.setEditable(false);
		textField.setText("None");
		panel.add(textField);
	}

	private void addHandTextFields(CardType type, JPanel panel) {
		boolean added = false;
		for (Card card : player.getHand()) {
			if (card.getCardType() == type) {
				JTextField textField = new JTextField();
				textField.setEditable(false);
				textField.setBackground(player.getColor());
				textField.setText(card.getCardName());
				panel.add(textField);
				
				added = true;
			}
		}
		
		if (!added) {
			JTextField textField = new JTextField();
			textField.setEditable(false);
			textField.setText("None");
			panel.add(textField);
		}
	}

	private void addSeenTextFields(CardType type, JPanel panel) {
		boolean added = false;
		Color color = Color.white;
		for (Card card : player.getSeen()) {
			if (card.getCardType() == type) {
				if (player.getHand().contains(card)) { // Makes sure that the seen card is not in human player's hand
					continue;
				}
				for (String enemy : players.keySet()) { // Check which player has the card to get their color
					if (!player.getName().equals(enemy)) {
						if (players.get(enemy).getHand().contains(card)) {
							color = players.get(enemy).getColor();
							break;
						}
					}
				}

				JTextField textField = new JTextField();
				textField.setEditable(false);
				textField.setBackground(color);
				textField.setText(card.getCardName());
				panel.add(textField);
				
				added = true;
			}
		}
		
		if (!added) {
			JTextField textField = new JTextField();
			textField.setEditable(false);
			textField.setText("None");
			panel.add(textField);
		}
	}

	public void updatePanels() {
		peopleHand.removeAll();
		addHandTextFields(CardType.PERSON, peopleHand);
		peopleHand.revalidate();
		peopleSeen.removeAll();
		addSeenTextFields(CardType.PERSON, peopleSeen);
		peopleSeen.revalidate();
		people.revalidate();
		
		roomsHand.removeAll();
		addHandTextFields(CardType.ROOM, roomsHand);
		roomsHand.revalidate();
		roomsSeen.removeAll();
		addSeenTextFields(CardType.ROOM, roomsSeen);
		roomsSeen.revalidate();
		rooms.revalidate();
		
		weaponsHand.removeAll();
		addHandTextFields(CardType.WEAPON, weaponsHand);
		weaponsHand.revalidate();
		weaponsSeen.removeAll();;
		addSeenTextFields(CardType.WEAPON, weaponsSeen);
		weaponsSeen.revalidate();
		weapons.revalidate();
	}

	public static void main(String[] args) {
        // Get the board instance and initialize so there are players and hands
		board = Board.getInstance();

		board.setConfigFiles("ClueLayout.csv", "ClueSetup.txt");
		board.initialize();

		KnownCardsPanel panel = new KnownCardsPanel(board); // create panel
		JFrame frame = new JFrame(); // create frame
		frame.setContentPane(panel);
		frame.setSize(250, 800);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setVisible(true);
		panel.updatePanels();

		// // Commented code below is for testing with many seen cards
		// int loopInt = 0;
		// for (Card card : board.getDeck().values()) {
		// 	if (card.equals(board.getSolution().getPerson()) || card.equals(board.getSolution().getRoom()) || card.equals(board.getSolution().getWeapon())) { // Prevents from adding solution cards to seen and causing issues when trying to find the player that holds them
		// 		continue;
		// 	}

		// 	player.updateSeen(card);
		// 	loopInt++;
		// 	if (loopInt >= 10) {
		// 		break;
		// 	}
		// }
		// panel.updatePanels();
	}

}
