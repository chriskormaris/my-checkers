package checkers_gui2;


import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Toolkit;

/*  www.java2s.com*/
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

import checkers_gui.CheckersGUI;
import enumeration.GameMode;
import minimax_ai.MiniMaxAi;
import utility.Constants;


public class CheckersGui2 extends JPanel {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = -5684370471793136759L;

	private final static String title = "My Checkers Game GUI 2";

	private static final int HEIGHT = Constants.DEFAULT_HEIGHT;
	private static final int WIDTH = Constants.DEFAULT_WIDTH;
	
	// static int SIZE = 75;

	public static JLabel labelMessage = new JLabel("Turn 1, White plays first.");
	
	
	public CheckersGui2() {
		super(new GridLayout(CheckersGUI.NUM_OF_ROWS_AND_COLUMNS+2, CheckersGUI.NUM_OF_ROWS_AND_COLUMNS+2));
		// CheckersGUI.gameParameters.gameMode = Constants.HumanVsRandomAi;
		
		if (CheckersGUI.gameParameters.gameMode == GameMode.HUMAN_VS_AI) {
			CheckersGUI.ai = new MiniMaxAi(CheckersGUI.gameParameters.ai1MaxDepth, Constants.BLACK);
		}
		
		CheckersGUI.configureGuiStyle();
		
		// this.setPreferredSize(new Dimension(N * SIZE, N * SIZE));
		this.setPreferredSize(new Dimension(WIDTH, HEIGHT));
		
		// this.initializeCheckersBoardPanel();
		
		CheckersGUI.isCheckersGui2 = true;
		CheckersGUI.checkersBoardPanel = this;
		CheckersGUI.gui.add(CheckersGUI.checkersBoardPanel);
		CheckersGUI.initializeCheckersBoardSquareButtons();
		
		CheckersGUI.initializeCapturedPiecesPanel();
		CheckersGUI.initializeCapturedPiecesImages();
	}
	
	
	/*
	private void initializeCheckersBoardPanel() {

		for (int i=0; i<N; i++) {
			for (int j=0; j<N; j++) {
				// checkersBoardSquares[i][j] = new CheckersButton(i*N + j);
				CheckersGUI.checkersBoardSquares[i][j] = new CheckersButton(i, j);
				JButton button = CheckersGUI.checkersBoardSquares[i][j];
				
				int row = 7 - i;
				int column = j;
				button.addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent e) {
						CheckersGUI.checkersButtonClick(row, column, button);
					}
				});
				
				// this.add(checkersBoardSquares[i][j]);
			}
		}
		
		// fill the checkers board panel
		add(new JLabel(""));
		
		// fill the top row
		// Remember: ASCII decimal character code for the character 'A' is 65 
		for (int i=0; i<N; i++) {
			add(new JLabel(String.valueOf((char) (65+i)), SwingConstants.CENTER));
		}
		
		add(new JLabel(""));
		
		// fill the black non-pawn piece row
		for (int i=0; i<N; i++) {
			for (int j=0; j<N+1; j++) {
				switch (j) {
					case 0:
						add(new JLabel("" + (N - i), SwingConstants.CENTER));
						add(CheckersGUI.checkersBoardSquares[i][j]);
						break;
					case N:
						add(new JLabel("" + (N - i), SwingConstants.CENTER));
						break;
					default:
						add(CheckersGUI.checkersBoardSquares[i][j]);
				}
			}
		}
		
		// fill the bottom row
		add(new JLabel(""));
		for (int i=0; i<N; i++) {
			add(new JLabel(String.valueOf((char) (65+i)), SwingConstants.CENTER));
		}
		
	}
	*/
	
	
	public static void main(String[] args) {

		CheckersGui2 checkersGui2 = new CheckersGui2();
		
		JFrame f = new JFrame(title);
		f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		f.add(checkersGui2);
		f.pack();
		
		Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
		f.setLocation((int) (screenSize.getWidth() - f.getWidth()) / 2, 
					  (int) (screenSize.getHeight() - f.getHeight()) / 2);
		
		f.setResizable(false);
		f.setVisible(true);
		
		CheckersGUI.placePiecesToCheckersBoard();
		System.out.println(CheckersGUI.checkersBoard);
	}
	
}
