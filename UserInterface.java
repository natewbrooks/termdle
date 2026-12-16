import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.HashMap;

public class UserInterface {

	private Panel p = new Panel();
	public JLabel streakLabel = new JLabel("Streak : " + Termdle.score);
	public JScrollPane scrollPane;

	public UserInterface() {
		createGUI();
	}
	
	public void createGUI() {
		JFrame frame = new JFrame("Termdle");
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		// the web page turns this on to hide the title bar
		frame.setUndecorated(Boolean.getBoolean("termdle.web"));
		frame.setLayout(new GridBagLayout());
		frame.getContentPane().setBackground(Termdle.backgroundColor);


		JPanel board = new JPanel();
		board.setLayout(new GridBagLayout());
		board.setBackground(Termdle.backgroundColor);
		board.setPreferredSize(new Dimension(300,Termdle.numRows*60));

		scrollPane = new JScrollPane(board);
		scrollPane.setPreferredSize(new Dimension(320,400));
		scrollPane.setBorder(BorderFactory.createEmptyBorder());
		scrollPane.getVerticalScrollBar().setBackground(Termdle.backgroundColor);

		JPanel keyboard = new JPanel();
		keyboard.setLayout(new GridBagLayout());
		keyboard.setBackground(Termdle.backgroundColor);
		keyboard.setPreferredSize(new Dimension(500,200));
		
		for(int h = 0; h < Termdle.keyboardColors.keySet().size(); h++) {
			Key k = new Key();
			GridBagConstraints c = new GridBagConstraints();
			c.fill = GridBagConstraints.NONE;

			if((double) Termdle.keyboardColors.keySet().size()/h > 2.0) {
				c.gridx = h;
				c.gridy = 3;
			} else {
				c.gridx = h-13;
				c.gridy = 4;
			}
			
			Termdle.keys[h] = k;

			k.x.setText(Termdle.keyboardColors.keySet().toArray()[h].toString());
			k.drawBox();
			keyboard.add(k,c);
		}

		for(int j = 0; j < Termdle.numRows; j++) {
			for(int i = 0; i < 5; i ++) {
				Panel p = new Panel();
				GridBagConstraints c = new GridBagConstraints();
				c.fill = GridBagConstraints.BOTH;
				c.gridx = i+1;
				c.gridy = j+1;
				c.weightx = 1;
				c.weighty = 1;

				Termdle.panels[j][i] = p;
				board.add(p,c);
			}
		}

		JPanel text = new JPanel();
		text.setBackground(Termdle.backgroundColor);

		JPanel x = new JPanel();
		x.setBackground(Termdle.backgroundColor);

		JLabel label = new JLabel("Termdle");
		label.setForeground(Termdle.textColor);
		label.setFont(new Font(Termdle.fontName, Font.BOLD, 25));

		streakLabel.setForeground(Termdle.textColor);
		streakLabel.setFont(new Font(Termdle.fontName, Font.BOLD, 20));
		
		text.add(label);
		x.add(streakLabel);
		
		GridBagConstraints cons = new GridBagConstraints();
 		cons.gridx = 5;
		cons.gridy = 0;

		frame.add(text, cons);
		cons.gridx = 5;
		cons.gridy = 1;
		cons.ipady= 60;


		frame.add(x, cons);
		cons.gridx = 5;
		cons.gridy = 2;

		// if there are more than 8 rows, add a scrollbar
		if(Termdle.numRows > 8) {
			frame.add(scrollPane, cons);
		} else {
			frame.add(board, cons);
		}

		cons.gridx = 5;
		cons.gridy = 4;
		cons.ipady= 30;
		frame.add(keyboard, cons);
		
		frame.pack();
		frame.setVisible(true);
	}

	public Panel GetPanel() {
		return p;
	}
}

class Panel extends JPanel {
	JLabel x = new JLabel("");
	Color color = Termdle.backgroundColor;
	double fill = 1; // how much of the box is colored in, 0 to 1

	public Panel() {
		setBackground(Termdle.backgroundColor);
		setBorder(BorderFactory.createLineBorder(Color.WHITE));
		setLayout(new GridBagLayout()); // centers the letter
		x.setForeground(Termdle.textColor);
		x.setFont(new Font(Termdle.fontName, Font.BOLD, 30));

		add(x);

		this.addKeyListener(new MyKeyListener());
		this.setFocusable(true);
		this.requestFocusInWindow();
	}
	
	public Dimension getPreferredSize() {
		return new Dimension(60,60);
	}
	
	public void drawBox() {
		for(int j = 0; j < Termdle.numRows; j++) {
			for(int i = 0; i < 5; i++) {
				if(Termdle.panels[j][i] == this) {
					color = Termdle.boardColors[j][i];
					fill = 1;
					x.setText(Termdle.boardChars[j][i]);
				}
			}
		}
		repaint();
	}
	
	public void paintComponent(Graphics g) {
		super.paintComponent(g);
		g.setColor(color);
		g.fillRect(0, 0, (int) (getWidth()*fill), getHeight());
	}

	// color in a row from left to right, one box after another
	public void fillRow(int row) {
		Panel[] boxes = Termdle.panels[row];
		for(int i = 0; i < 5; i++) {
			boxes[i].drawBox();
			boxes[i].fill = 0;
		}

		long start = System.currentTimeMillis();
		Timer timer = new Timer(15, null);
		timer.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				// 200ms per box
				double filled = (System.currentTimeMillis()-start)/200.0;
				for(int i = 0; i < 5; i++) {
					boxes[i].fill = Math.max(0, Math.min(1, filled-i));
					boxes[i].repaint();
				}
				if(filled >= 5) {
					timer.stop();
				}
			}
		});
		timer.start();
	}

	public void checkCorrectLetters(String guess) {
		int row = Termdle.guessCount;
		HashMap<Character, Integer> letterCount = new HashMap<Character, Integer>();

		for(char c : Termdle.wordToGuess.toCharArray()) {
			if(letterCount.containsKey(c)) {
				letterCount.put(c, letterCount.get(c)+1);
			} else {
				letterCount.put(c, 1);
			}
		}

		// greens first so they use up their letters before any oranges
		for(int i = 0; i < 5; i++) {
			char c = guess.charAt(i);
			if(c == Termdle.wordToGuess.charAt(i)) {
				letterCount.put(c, letterCount.get(c)-1);
				Termdle.boardColors[row][i] = Termdle.correctLetterPlacementColor;
				Termdle.keyboardColors.put(c, Termdle.correctLetterPlacementColor);
			}
		}

		for(int i = 0; i < 5; i++) {
			char c = guess.charAt(i);
			if(c == Termdle.wordToGuess.charAt(i)) continue;

			if(letterCount.containsKey(c) && letterCount.get(c) > 0) {
				// set box to orange
				letterCount.put(c, letterCount.get(c)-1);
				Termdle.boardColors[row][i] = Termdle.correctLetterColor;
				if(Termdle.keyboardColors.get(c) != Termdle.correctLetterPlacementColor) {
					Termdle.keyboardColors.put(c, Termdle.correctLetterColor);
				}
			} else {
				Termdle.boardColors[row][i] = Termdle.missedLetterColor;
				// a key keeps its color if the letter is in the word
				if(Termdle.keyboardColors.get(c) != Termdle.correctLetterPlacementColor && Termdle.keyboardColors.get(c) != Termdle.correctLetterColor) {
					Termdle.keyboardColors.put(c, Termdle.missedLetterColor);
				}
			}
		}

		fillRow(row);
	}

	public void Type() {
		for(int i = 0; i < 5; i++) {
			try {
				Termdle.boardChars[Termdle.guessCount][i] = Termdle.guess.substring(i, i+1);
			} catch (Exception e) {
				Termdle.boardChars[Termdle.guessCount][i] = "";
			}
			Termdle.panels[Termdle.guessCount][i].drawBox();
		}
	}


}

class Key extends JPanel {
	public JLabel x = new JLabel("");

	public Key() {
		setBorder(BorderFactory.createLineBorder(Color.WHITE));
		setLayout(new GridBagLayout()); // centers the letter
		x.setForeground(Termdle.textColor);
		x.setFont(new Font(Termdle.fontName, Font.BOLD, 15));
		add(x);

		this.addKeyListener(new MyKeyListener());
		this.setFocusable(true);
		this.requestFocusInWindow();
	}
	
	public Dimension getPreferredSize() {
		return new Dimension(30,30);
	}
	
	public void drawBox() {
		setBackground(Termdle.keyboardColors.get(x.getText().toCharArray()[0]));
		repaint();
	}
}