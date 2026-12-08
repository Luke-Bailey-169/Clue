package clueGame;

import java.awt.GridLayout;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JTextField;

public class SuggestionDialog extends JDialog {
	private JComboBox<String> peopleBox;
	private JComboBox<String> weaponBox;
	private JComboBox<String> roomBox;

	private String room;
	private JButton submitButton;
	private JButton cancelButton;

	private boolean picked;

	private Solution suggestion;
	private Board board;
	private Map<String, Card> deck;

	public SuggestionDialog(Room currentRoom) {
		board = Board.getInstance();
		deck = board.getDeck();

		this.setSize(400, 300);
		this.setLayout(new GridLayout(4, 2));
		this.setModal(true);

		this.peopleBox = new JComboBox<>();
		this.weaponBox = new JComboBox<>();
		this.roomBox = new JComboBox<>();

		// Set up boxes
		for (Card c : deck.values()) {
			if (c.getCardType() == CardType.PERSON) {
				peopleBox.addItem(c.getCardName());
			} else if (c.getCardType() == CardType.WEAPON) {
				weaponBox.addItem(c.getCardName());
			}
		}

		if (currentRoom == null) { // If no room is given, an accusation is being made
			this.setTitle("Make an Accusation");
			JLabel roomLabel = new JLabel("Room:");
			this.add(roomLabel);
			for (Card c : deck.values()) {
				if (c.getCardType() == CardType.ROOM) {
					roomBox.addItem(c.getCardName());
				}
			}
			this.add(roomBox);
		} else {
			this.setTitle("Make a Suggestion");
			JLabel roomLabel = new JLabel("Current Room:");
			this.add(roomLabel);
			JTextField currentRoomName = new JTextField(currentRoom.getName());
			currentRoomName.setEditable(false);
			this.add(currentRoomName);

			roomBox.addItem(currentRoom.getName());
		}

		// Create the suggestion/accusation fields
		JLabel personLabel = new JLabel("Person:");
		JLabel weaponLabel = new JLabel("Weapon:");

		this.add(personLabel);
		this.add(peopleBox);
		this.add(weaponLabel);
		this.add(weaponBox);


		// Add cancel and submit buttons
		submitButton = new JButton("Submit");
		this.add(submitButton);

		cancelButton = new JButton("Cancel");
		this.add(cancelButton);

		submitButton.addActionListener(e -> {
			// If player clicks submit, set suggestion and mark it as collected
			suggestion = new Solution(deck.get(roomBox.getSelectedItem().toString()), deck.get(peopleBox.getSelectedItem().toString()), deck.get(weaponBox.getSelectedItem().toString()));
			picked = true;
			this.setVisible(false);
		});
		cancelButton.addActionListener(e -> {
			picked = false;
			this.setVisible(false);
		});

		this.pack();
	}

	public Solution getSuggestion() {
		return suggestion;
	}

	public boolean isSubmitted() {
		return picked;
	}

}
