package checkers_gui;


import checkers.CheckersBoard;
import checkers.Move;
import enumeration.*;
import minimax_ai.MiniMaxAi;
import piece.CheckersPiece;
import piece.EmptyTile;
import piece.King;
import piece.Man;
import utility.*;


import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.UIManager.LookAndFeelInfo;
import javax.swing.border.LineBorder;
import javax.swing.text.MutableAttributeSet;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;
import java.util.List;

import static javax.swing.JOptionPane.PLAIN_MESSAGE;
import static javax.swing.JOptionPane.QUESTION_MESSAGE;


public class CheckersGUI {
	
	public static GameParameters gameParameters = new GameParameters();
	public static GameParameters newGameParameters = new GameParameters(gameParameters);
	
	private static final String TITLE = "My Checkers Game";

	public static int NUM_OF_ROWS_AND_COLUMNS = Constants.DEFAULT_NUM_OF_ROWS_AND_COLUMNS;
	
	private static final int HEIGHT = Constants.DEFAULT_HEIGHT;
	private static final int WIDTH = Constants.DEFAULT_WIDTH;
	
	public static JFrame frame;
	public static JPanel gui = new JPanel();
	
	public static JToolBar tools = new JToolBar();

	public static JPanel checkersBoardPanel;
	public static JPanel capturedPiecesPanel;
	
	public static String firstTurnText = "Move number: 1. White plays first.";
	public static JTextPane turnTextPane = new JTextPane();
	
	public static String zeroScoreText = "Score: 0";
	
	// The position (0, 0) of the checkersBoardSquares,
	// corresponds to the position (checkersBoard.getNumOfColumns() - 1, 0) of the CheckersBoard's gameBoard.
	public static JButton[][] checkersBoardSquares;
	
	// 30 captured pieces at maximum, 
	// plus 1 label for displaying the score = 31 labels size.
	public static JLabel[] capturedPiecesImages;

	private static JMenuBar menuBar;

	private static JMenu fileMenu;
	private static JMenuItem newGameItem;
	private static JMenuItem undoItem;
	private static JMenuItem redoItem;
	private static JMenuItem exportToGifItem;
	private static JMenuItem settingsItem;
	private static JMenuItem importPositionItem;
	private static JMenuItem exportPositionItem;
	private static JMenuItem saveCheckpointItem;
	private static JMenuItem loadCheckpointItem;
	private static JMenuItem exitItem;
	
	private static JMenu helpMenu;
	private static JMenuItem howToPlayItem;
	private static JMenuItem aboutItem;
	
	// The position (0, 0) of the "checkersBoard.getGameBoard()" is the lower left button 
	// of the JButton array "checkersBoardSquares".
	// The position (checkersBoard.getNumOfRows()-1, 0) of the "checkersBoard.getGameBoard()" is the upper left button 
	// of the JButton array "checkersBoardSquares".
	public static CheckersBoard checkersBoard = new CheckersBoard();

	public static CheckersBoard savedCheckersBoard;

	public static String startingPosition = "";
	public static String endingPosition = "";
	
	// These stacks of "CheckersBoard" objects are used to handle the "undo" and "redo" functionality.
	public static Stack<CheckersBoard> previousCheckersBoards = new Stack<>();
	public static Stack<CheckersBoard> redoCheckersBoards = new Stack<>();

	// These stacks of "JLabel" arrays are used to handle the "undo" and "redo" functionality.
	public static Stack<JLabel[]> previousCapturedPiecesImages = new Stack<>();
	public static Stack<JLabel[]> redoCapturedPiecesImages = new Stack<>();
	
	public static boolean startingButtonIsClicked = false;
	public static Set<String> hintPositions = new TreeSet<>();
	private static Map<String, Set<String>> nextAndCapturePositions = new HashMap<>();

	public static boolean buttonsEnabled = true;
	
	// This variable is used for the implementation of "Human Vs MiniMax AI".
	public static MiniMaxAi ai;
	
	// This variable is used for the implementation of "Human Vs Random AI".
	public static Allegiance randomAiAllegiance;
	
	// This variable is used for the implementation of MiniMax AI Vs MiniMax AI.
	public static boolean isGameOver;
	
	// This variable is true if the main is running from "CheckersGui2" class.
	public static boolean isCheckersGui2;

	public static JLabel[] aiVsAiNewCapturedPiecesImages;
	
	public static GameResult gameResult;

	// public static int whiteMinimaxAiMoveElapsedSecs;
	// public static int blackMinimaxAiMoveElapsedSecs;

    // public static double whiteMinimaxAiMoveAverageSecs;
    // public static double blackMinimaxAiMoveAverageSecs;


	public CheckersGUI(String title) {
		
		// Change JDialog style.
		// JDialog.setDefaultLookAndFeelDecorated(true);
		
		configureGuiStyle();
		
		initializeGui();
		
		if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI && gameParameters.getAiType() == AiType.MINIMAX_AI) {
			if (gameParameters.getHumanPlayerAllegiance() == Allegiance.WHITE) {
				ai = new MiniMaxAi(gameParameters.getAi1MaxDepth(), Constants.BLACK);
			} else if (gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
				ai = new MiniMaxAi(gameParameters.getAi1MaxDepth(), Constants.WHITE);
			}
		}

		frame = new JFrame(title);
		frame.add(getGui());
		frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		frame.setLocationByPlatform(true);
		
		// ensures the frame is the minimum size it needs to be
		// in order display the components within it
		frame.pack();

		frame.setSize(new Dimension(WIDTH, HEIGHT));
		
		// ensures the minimum size is enforced.
		frame.setMinimumSize(frame.getSize());
		
		frame.setLocation((int) (Constants.SCREEN_SIZE.getWidth() - frame.getWidth()) / 2, 5);
		
		frame.setResizable(false);
		// frame.setFocusable(true);
		
		BufferedImage icon;
		try {
			icon = ImageIO.read(ResourceLoader.load(Constants.ICON_PATH));
			frame.setIconImage(icon);
		} catch (IOException e1) {
			e1.printStackTrace();
		}

		menuBar = new JMenuBar();
		fileMenu = new JMenu("File");
		newGameItem = new JMenuItem("New Game");
		undoItem = new JMenuItem("Undo");
		redoItem = new JMenuItem("Redo");
		exportToGifItem = new JMenuItem("Export to .gif");
		settingsItem = new JMenuItem("Preferences");
		importPositionItem = new JMenuItem("Import Position");
		exportPositionItem = new JMenuItem("Export Position to file");
		saveCheckpointItem = new JMenuItem("Save Checkpoint");
		loadCheckpointItem = new JMenuItem("Load Checkpoint");
		exitItem = new JMenuItem("Exit");
		
		helpMenu = new JMenu("Help");
		howToPlayItem = new JMenuItem("How to Play");
		aboutItem = new JMenuItem("About");
		
		undoItem.setEnabled(false);
		redoItem.setEnabled(false);
		
		loadCheckpointItem.setEnabled(false);
		
		newGameItem.addActionListener(e -> startNewGame());
		
		undoItem.addActionListener(e -> {
            undoLastMove();
            saveCheckpointItem.setEnabled(true);
        });
		
		redoItem.addActionListener(e -> redoNextMove());
		
		exportToGifItem.addActionListener(e -> exportToGif());
		
		settingsItem.addActionListener(e -> {
            SettingsWindow settings = new SettingsWindow();
            settings.setVisible(true);
        });

		importPositionItem.addActionListener(e -> {
			String position = (String) JOptionPane.showInputDialog(frame,
					"Please input the position in the text field below:" +
							"                                                     ",
					"Import Position",
					QUESTION_MESSAGE, null, null,
					Constants.DEFAULT_STARTING_POSITION);

			if (position != null) {
				// gameParameters.numOfRows = Constants.DEFAULT_NUM_OF_ROWS;
				startNewGame();
				placePiecesToCheckersBoard(position);
			}

		});

		exportPositionItem.addActionListener(e -> {
			String exportedPositionFilename = (String) JOptionPane.showInputDialog(frame,
							"Please type the name of the export file:",
							"Export Position", QUESTION_MESSAGE, null, null,
							"exported_position.txt");

			String position = PositionUtilities.getPositionFromCheckersBoard(checkersBoard);

			BufferedWriter bw = null;
			try {
				bw = new BufferedWriter(new FileWriter(exportedPositionFilename));
				bw.write(position + "\n");
			} catch (IOException ex) {
				ex.printStackTrace();
			} finally {
				try {
					if (bw != null) {
						bw.flush();
						bw.close();
					}
				} catch (IOException ex) {
					ex.printStackTrace();
				}
			}

		});

		saveCheckpointItem.addActionListener(e -> {
            if (!checkersBoard.isTerminalState()) {
                savedCheckersBoard = new CheckersBoard(checkersBoard);
                loadCheckpointItem.setEnabled(true);
            }
        });
		
		loadCheckpointItem.addActionListener(e -> {				
            if (savedCheckersBoard != null) {
                startNewGame();
				checkersBoard = savedCheckersBoard;
				CheckersGUI.placePiecesToCheckersBoard(checkersBoard);
            }
        });

		exitItem.addActionListener(e -> System.exit(0));
		
		howToPlayItem.addActionListener(e -> JOptionPane.showMessageDialog(frame,
                "The game of checkers is strictly played by 2 players, White and Black.\n"
				+ "In this variation the checkers board is 8x8 and it consists of 8, or 12 (the default) for each player.\n"
                + "There are 2 different checkers piece types: 1) Man, 2) King. White always plays first.\n"
                + "A checkers piece can only move to an empty diagonal tile, capturing one or more opponent's checkers pieces or none at all.\n"
                + "It can jump over opponent's checkers pieces, to capture them.\n"
				+ "\nTo win the game you must:\n"
                + "Make the opponent run out of moves, either by trapping its pieces, just so they can't move, or by capturing them all.\n"
                + "\nThe game ends in a draw if:\n"
                + "50 turns have passed and neither player has captured any opponent's checkers piece, and then the player that plays next decides to declare a draw.\n"
                + "\nThe checkers pieces can move on the checkers board as follows:\n"
                + "  1) The Man can move one tile forward left or right diagonally if not capturing oppononent's pieces.\n"
				+ "     It can only move backwards if it makes a capture move.\n"
                + "     If a Man reaches the final row οf the opponent's side of the checkers board, the player can promote it to a King.\n"
				+ "  2) The King can move any number of tiles diagonally. It is the strongest piece in the game.\n"
				+ "\nIf a player has at least one capture move to make, he must make it and he can't make a no capture move that turn.\n"
				+ "If there are two opponent's pieces next to each other in the same diagonal, the player cannot jump over them and thus he can't capture them.\n",
				"How to Play", JOptionPane.INFORMATION_MESSAGE));
		
		aboutItem.addActionListener(e -> {
            JLabel label = new JLabel("<html>A traditional checkers game implementation using Minimax AI,<br>"
                    + "with Alpha-Beta Pruning.<br>© Created by: Christos Kormaris, Athens 2021<br>"
                    + "Version " + Constants.VERSION + "</html>");
            
            BufferedImage img = null;
            try {
                img = ImageIO.read(ResourceLoader.load(Constants.ICON_PATH));
            } catch (IOException ex) {
                ex.printStackTrace();
            }
            Image dImg = img.getScaledInstance(Constants.CHESS_SQUARE_PIXEL_SIZE, Constants.CHESS_SQUARE_PIXEL_SIZE, Image.SCALE_SMOOTH);
            ImageIcon icon1 = new ImageIcon(dImg);
            
            JOptionPane.showMessageDialog(frame, label, "About", PLAIN_MESSAGE, icon1);
        });
		
		fileMenu.add(newGameItem);
		fileMenu.add(undoItem);
		fileMenu.add(redoItem);
		fileMenu.add(exportToGifItem);
		fileMenu.add(settingsItem);
		fileMenu.add(importPositionItem);
		fileMenu.add(exportPositionItem);
		fileMenu.add(saveCheckpointItem);
		fileMenu.add(loadCheckpointItem);
		fileMenu.add(exitItem);
		
		helpMenu.add(howToPlayItem);
		helpMenu.add(aboutItem);

		menuBar.add(fileMenu);
		menuBar.add(helpMenu);
		
		frame.setJMenuBar(menuBar);
		
		frame.setVisible(true);
	}
	
	
	public static void configureGuiStyle() {
		try {
			// UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
			if (gameParameters.getGuiStyle() == GuiStyle.CROSS_PLATFORM_STYLE) {
				// Option 1
				UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
			} else if (gameParameters.getGuiStyle() == GuiStyle.NIMBUS_STYLE) {
				// Option 2
			    for (LookAndFeelInfo info: UIManager.getInstalledLookAndFeels()) {
			        if ("Nimbus".equals(info.getName())) {
			            UIManager.setLookAndFeel(info.getClassName());
			            break;
			        }
			    }
			}
		} catch (Exception e1) {
			try {
				UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
			} catch (Exception e2) {
				e2.printStackTrace();	
			}
		}
	}
	
	
	public static void setTurnMessage() {
		if (checkersBoard.getHalfMoveNumber() == 1) {
    		turnTextPane.setText(firstTurnText);
        } else {
            String turnMessage = "Move number: " + (int) Math.ceil((float) checkersBoard.getHalfMoveNumber() / 2) + ". ";
            turnMessage += (checkersBoard.whitePlays()) ? "White plays." : "Black plays.";

    		turnTextPane.setText(turnMessage);
        }
	}
	

	/*
	public static void updateMinimaxAiMoveElapsedSecs() {
		setTurnMessage();

		String turnMessage = turnTextPane.getText();

		if (checkersBoard.whitePlays() &&
				(gameParameters.getGameMode() == GameMode.HUMAN_VS_AI && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK
				|| gameParameters.getGameMode() == GameMode.AI_VS_AI && gameParameters.getAiType() == AiType.MINIMAX_AI)) {
	    	whiteMinimaxAiMoveElapsedSecs++;
			turnMessage += " Minimax AI has been thinking for: " + whiteMinimaxAiMoveElapsedSecs + " secs";
	    	// System.out.println("whiteMinimaxAiMoveElapsedSecs: " + whiteMinimaxAiMoveElapsedSecs);
		} else if (checkersBoard.blackPlays() &&
				(gameParameters.getGameMode() == GameMode.HUMAN_VS_AI && gameParameters.getHumanPlayerAllegiance() == Allegiance.WHITE
				|| gameParameters.getGameMode() == GameMode.AI_VS_AI && gameParameters.getAiType() == AiType.MINIMAX_AI)) {
			blackMinimaxAiMoveElapsedSecs++;
			turnMessage += " Minimax AI has been thinking for: " + blackMinimaxAiMoveElapsedSecs + " secs";
	    	// System.out.println("blackMinimaxAiMoveElapsedSecs: " + blackMinimaxAiMoveElapsedSecs);
		}
		
		turnTextPane.setText(turnMessage);
	}
	*/

	
	public static void setScoreMessage() {
		if (checkersBoard.getScore() == 0) {
			CheckersGUI.capturedPiecesImages[15].setText(zeroScoreText);
		} else if (checkersBoard.getScore() > 0) {
			CheckersGUI.capturedPiecesImages[15].setText("White: +" + checkersBoard.getScore());
		} else if (checkersBoard.getScore() < 0) {
			CheckersGUI.capturedPiecesImages[15].setText("Black: +" + (-checkersBoard.getScore()));
		}
	}


	/*
	private static Timer initializeMinimaxAiMoveTimer() {
		Timer timer = new Timer(true);
		
		timer.schedule(new TimerTask() {  
		    @Override  
		    public void run() {  

		    	updateMinimaxAiMoveElapsedSecs();
				
				frame.paint(frame.getGraphics());
				frame.revalidate();
				frame.repaint();
		    }
		}, 0, 1000);
		
		return timer;
	}
	*/
	
	private static void undoLastMove() {
		if (!previousCheckersBoards.isEmpty()) {
			System.out.println("Undo is pressed!");
			
			if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI || gameParameters.getGameMode() == GameMode.HUMAN_VS_HUMAN) {
				startingButtonIsClicked = false;
				hideHintPositions(hintPositions);
			
				int startingPositionRow = Utilities.getRowFromPosition(startingPosition);
				int startingPositionColumn = Utilities.getColumnFromPosition(startingPosition);
				
				JButton startingButton;
				Color startingButtonColor;
				if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
					startingButton = checkersBoardSquares[startingPositionRow][checkersBoard.getNumOfColumns() - 1 - startingPositionColumn];
					startingButtonColor = getColorByRowCol(startingPositionRow, checkersBoard.getNumOfColumns() - 1 - startingPositionColumn);
				} else {
					startingButton = checkersBoardSquares[checkersBoard.getNumOfRows() - 1 - startingPositionRow][startingPositionColumn];
					startingButtonColor = getColorByRowCol(checkersBoard.getNumOfRows() - 1 - startingPositionRow, startingPositionColumn);
				}
				
				changeTileColor(startingButton, startingButtonColor);
			}
			
			redoCheckersBoards.push(new CheckersBoard(checkersBoard));
			
			// Push to the redoCapturedPiecesImages Stack.
			JLabel[] newCapturedPiecesImages = new JLabel[31];
			for (int i=0; i<=30; i++) {
				newCapturedPiecesImages[i] = new JLabel(capturedPiecesImages[i].getIcon());
			}
			redoCapturedPiecesImages.push(newCapturedPiecesImages);
			
			checkersBoard = previousCheckersBoards.pop();
			

			// Display the "undo" captured checkers pieces icons.
			initializeCapturedPiecesPanel();
			capturedPiecesImages = previousCapturedPiecesImages.pop();
			for (int i=0; i<31; i++) {
			    capturedPiecesPanel.add(capturedPiecesImages[i]);
			}
			
			// This is true if any terminal state has occurred.
			// The terminal states are: "draw", "stalemate draw" & "win"
			if (!buttonsEnabled) {
				enableCheckersBoardButtons();
			}
			
			// Display the "undo" checkers board.
			for (int i=0; i< checkersBoard.getNumOfRows(); i++) {
				for (int j=0; j<checkersBoard.getNumOfColumns(); j++) {
					placePieceToPosition(Utilities.getPositionByRowCol(i, j), checkersBoard.getGameBoard()[i][j]);
				}
			}
			
			System.out.println();
			System.out.println(checkersBoard);
			
			setTurnMessage();
			setScoreMessage();

			if (previousCheckersBoards.isEmpty()) {
				undoItem.setEnabled(false);
			}
			
			if (redoItem != null)
				redoItem.setEnabled(true);
		}
	}
	
	
	// NOTE: We are not able to perform a redo,
	// if we are in a terminal state, because the game has ended.
	private static void redoNextMove() {
		if (!redoCheckersBoards.isEmpty()) {
			System.out.println("Redo is pressed!");
			
			if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI || gameParameters.getGameMode() == GameMode.HUMAN_VS_HUMAN) {
				startingButtonIsClicked = false;
				hideHintPositions(hintPositions);
				
				int startingPositionRow = Utilities.getRowFromPosition(startingPosition);
				int startingPositionColumn = Utilities.getColumnFromPosition(startingPosition);
				
				JButton startingButton;
				Color startingButtonColor;
				if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
					startingButton = checkersBoardSquares[startingPositionRow][checkersBoard.getNumOfColumns() - 1 - startingPositionColumn];
					startingButtonColor = getColorByRowCol(startingPositionRow, checkersBoard.getNumOfColumns() - 1 - startingPositionColumn);
				} else {
					startingButton = checkersBoardSquares[checkersBoard.getNumOfRows() - 1 - startingPositionRow][startingPositionColumn];
					startingButtonColor = getColorByRowCol(checkersBoard.getNumOfRows() - 1 - startingPositionRow, startingPositionColumn);
				}
	
				changeTileColor(startingButton, startingButtonColor);
			}
			
			previousCheckersBoards.push(new CheckersBoard(checkersBoard));
			

			// Push to the previousCapturedPiecesImages Stack.
			JLabel[] newCapturedPiecesImages = new JLabel[31];
			for (int i=0; i<=30; i++) {
				newCapturedPiecesImages[i] = new JLabel(capturedPiecesImages[i].getIcon());
			}
			previousCapturedPiecesImages.push(newCapturedPiecesImages);
			
			CheckersBoard redoCheckersBoard = redoCheckersBoards.pop();
			

			// Display the "redo" captured checkers pieces icons.
			initializeCapturedPiecesPanel();
			capturedPiecesImages = redoCapturedPiecesImages.pop();
			for (int i=0; i<31; i++) {
			    capturedPiecesPanel.add(capturedPiecesImages[i]);
			}
			
			if (redoCheckersBoards.isEmpty()) {
				redoItem.setEnabled(false);
			}
			
			// Display the "redo" checkers board.
			for (int i = 0; i< NUM_OF_ROWS_AND_COLUMNS; i++) {
				for (int j = 0; j< NUM_OF_ROWS_AND_COLUMNS; j++) {
					placePieceToPosition(Utilities.getPositionByRowCol(i, j), redoCheckersBoard.getGameBoard()[i][j]);
				}
			}

			checkersBoard = redoCheckersBoard;

			System.out.println();
			System.out.println(checkersBoard);
			
			setTurnMessage();
			setScoreMessage();
			
			if (undoItem != null)
				undoItem.setEnabled(true);
		}
	}
	
	
	public static void exportToGif() {
		String gifName = JOptionPane.showInputDialog("Please type the exported \".gif\" file name:", "checkers_board.gif");
		
		BufferedImage bi = new BufferedImage(gui.getSize().width, gui.getSize().height, BufferedImage.TYPE_INT_ARGB); 
		Graphics g = bi.createGraphics();
		gui.paint(g);
		g.dispose();
		try {
			ImageIO.write(bi, "gif", new File(gifName));
			System.out.println("Exported .gif file!");
		} catch (Exception e) {
            System.err.println("Error exporting .gif file!");
            System.err.flush();
		}
	}
	
	
	public final void initializeGui() {
		
		// Set up the main GUI.
		// gui.setBorder(new EmptyBorder(0,0,0,0));
		gui.setLayout(new BoxLayout(gui, BoxLayout.Y_AXIS));
		
		initializeTurnTextPaneBar();
		
		initializeCheckersBoardPanel();
		initializeCheckersBoardSquareButtons();
				
		initializeCapturedPiecesPanel();
		initializeCapturedPiecesImages();
	}
	
	
	private static void initializeTurnTextPaneBar() {
		if (tools != null)
			gui.remove(tools);
		
		tools = new JToolBar();
		tools.setFloatable(false);
		
		turnTextPane.setEditable(false);
		centerTextPaneAndMakeBold(turnTextPane);
		
		tools.add(turnTextPane);

		gui.add(tools, BorderLayout.NORTH);
	}
	
	private static void centerTextPaneAndMakeBold(JTextPane textPane) {
		// Center textPane
		StyledDocument style = textPane.getStyledDocument();
		SimpleAttributeSet align = new SimpleAttributeSet();
		StyleConstants.setAlignment(align, StyleConstants.ALIGN_CENTER);
		style.setParagraphAttributes(0, style.getLength(), align, false);
		
		// Make textPane bold
		MutableAttributeSet attrs = textPane.getInputAttributes();
	    StyleConstants.setBold(attrs, true); 
	    textPane.getStyledDocument().setCharacterAttributes(0, style.getLength(), attrs, false);
	}
	
	
	public static void initializeCheckersBoardPanel() {
		if (checkersBoardPanel != null)
			gui.remove(checkersBoardPanel);
		checkersBoardPanel = new JPanel(new GridLayout(NUM_OF_ROWS_AND_COLUMNS +2, NUM_OF_ROWS_AND_COLUMNS +2));
		checkersBoardPanel.setBorder(new LineBorder(Color.BLACK));
		checkersBoardPanel.setPreferredSize(new Dimension(WIDTH, HEIGHT - 100));
		gui.add(checkersBoardPanel, BorderLayout.CENTER);
	}
	
	
	public static void initializeCapturedPiecesPanel() {		
		if (capturedPiecesPanel != null)
			gui.remove(capturedPiecesPanel);
		capturedPiecesPanel = new JPanel();
		gui.add(capturedPiecesPanel, BorderLayout.SOUTH);
	}
	
	
	public static void initializeCheckersBoardSquareButtons() {

		checkersBoardSquares = new JButton[checkersBoard.getNumOfRows()][checkersBoard.getNumOfColumns()];
		
		// Create the checkers board square buttons.
		Insets buttonMargin = new Insets(0, 0, 0, 0);
		for (int i=0; i<checkersBoard.getNumOfRows(); i++) {
			for (int j=0; j<checkersBoard.getNumOfColumns(); j++) {
				JButton button = new JButton();
				button.setMargin(buttonMargin);
				
				// Our checkers pieces are 64x64 px in size, so we'll
				// "fill this in" using a transparent icon...
				ImageIcon icon = new ImageIcon(new BufferedImage(
						Constants.CHESS_SQUARE_PIXEL_SIZE, Constants.CHESS_SQUARE_PIXEL_SIZE, BufferedImage.TYPE_INT_ARGB));
				button.setIcon(icon);
				
				Color color = getColorByRowCol(i, j);
				
				button.setBackground(color);
				
				// button.setBorderPainted(false);
				button.setFocusPainted(false);
				// button.setRolloverEnabled(true);
				// button.setOpaque(false);
				
				int row;
				int column;
				if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
					row = i;
					column = checkersBoard.getNumOfColumns() - 1 - j;
				} else {
					row = checkersBoard.getNumOfRows() - 1 - i;
					column = j;
				}
				
				button.addActionListener(e -> checkersButtonClick(row, column, button));
				
				checkersBoardSquares[i][j] = button;
			}
		}

		// fill the checkers board panel
		checkersBoardPanel.add(new JLabel(""));
		
		// fill the top row
		// Remember: ASCII decimal character code for the character 'A' is 65
		if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
			for (int j=checkersBoard.getNumOfColumns()-1; j>=0; j--) {
				checkersBoardPanel.add(new JLabel(String.valueOf((char) (65+j)), SwingConstants.CENTER));
			}
		} else {
			for (int j=0; j<checkersBoard.getNumOfColumns(); j++) {
				checkersBoardPanel.add(new JLabel(String.valueOf((char) (65+j)), SwingConstants.CENTER));
			}
		}
		
		checkersBoardPanel.add(new JLabel(""));

		// fill the black non-pawn checkersPiece row
		for (int i=0; i<checkersBoard.getNumOfRows(); i++) {
			for (int j=0; j<checkersBoard.getNumOfColumns()+1; j++) {
				if (j == 0) {
					if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
						checkersBoardPanel.add(new JLabel("" + (i + 1), SwingConstants.CENTER));
					} else {
						checkersBoardPanel.add(new JLabel("" + (checkersBoard.getNumOfRows() - i), SwingConstants.CENTER));
					}
					checkersBoardPanel.add(checkersBoardSquares[i][j]);
				} else if (j == NUM_OF_ROWS_AND_COLUMNS) {
					if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
						checkersBoardPanel.add(new JLabel("" + (i + 1), SwingConstants.CENTER));
					} else {
						checkersBoardPanel.add(new JLabel("" + (checkersBoard.getNumOfRows() - i), SwingConstants.CENTER));
					}
				} else {
					checkersBoardPanel.add(checkersBoardSquares[i][j]);
				}
			}
		}
		
		// fill the bottom row
		checkersBoardPanel.add(new JLabel(""));
		if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
			for (int j = NUM_OF_ROWS_AND_COLUMNS -1; j>=0; j--) {
				checkersBoardPanel.add(new JLabel(String.valueOf((char) (65+j)), SwingConstants.CENTER));
			}
		} else {
			for (int j = 0; j< NUM_OF_ROWS_AND_COLUMNS; j++) {
				checkersBoardPanel.add(new JLabel(String.valueOf((char) (65+j)), SwingConstants.CENTER));
			}
		}
	}

	public static void initializeCapturedPiecesImages() {

		capturedPiecesImages = new JLabel[31];
		
		// Create the captured checkers pieces icons.
		for (int i=0; i<31; i++) {
			capturedPiecesImages[i] = new JLabel();
			
			if (i == 15) {
				CheckersGUI.capturedPiecesImages[i].setText(zeroScoreText);
			} else {
				// We'll "fill this in" using a transparent icon...
				ImageIcon icon = new ImageIcon(new BufferedImage(Constants.CAPTURED_PIECE_PIXEL_SIZE, Constants.CAPTURED_PIECE_PIXEL_SIZE, BufferedImage.TYPE_INT_ARGB));
				capturedPiecesImages[i].setIcon(icon);
				
				// This is for TESTING.
				// ImageIcon pieceImage = CheckersGUI.preparePieceIcon(Constants.WHITE_MAN_IMG_PATH, Constants.CAPTURED_PIECE_PIXEL_SIZE);
				// CheckersGUI.capturedPiecesImages[i].setIcon(pieceImage);
			}

		    capturedPiecesPanel.add(capturedPiecesImages[i]);
		}
		
	}
	
	public static void startNewGame() {
		System.out.println("Starting new game!");
		
		gameParameters = new GameParameters(newGameParameters);
		NUM_OF_ROWS_AND_COLUMNS = gameParameters.getNumOfRowsAndColumns();

		if (undoItem != null)
			undoItem.setEnabled(false);
		if (redoItem != null)
			redoItem.setEnabled(false);
		
		configureGuiStyle();
		
		/* If running "CheckersGUI.java", you must use this! */
		checkersBoardPanel.removeAll();
		if (!isCheckersGui2) {
			initializeCheckersBoardPanel();
			initializeCapturedPiecesPanel();
		}

		initializeCheckersBoardSquareButtons();
		initializeCapturedPiecesImages();
		
		//* If running "CheckersGui2.java", you must use this! */
		checkersBoardPanel.revalidate();
		checkersBoardPanel.repaint();
		
		// if (!buttonsEnabled)
		//	enableCheckersBoardButtons();
		
		restoreDefaultValues();
		
		// The call of the following method is important.
		// Consider the case where the number of rows has been changed.
		makeCheckersBoardSquaresEmpty();
		
		placePiecesToCheckersBoard();
		
		System.out.println();
		System.out.println(checkersBoard);
		
		if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI 
				&& gameParameters.getAiType() == AiType.MINIMAX_AI
				&& gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
			minimaxAiMove(ai);
		} else if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI 
				&& gameParameters.getAiType() == AiType.RANDOM_AI
				&& gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
			randomAiMove(Allegiance.WHITE);
		} else if (gameParameters.getGameMode() == GameMode.AI_VS_AI) {
			playAiVsAi();
		}
		
	}

	
	// Restores all the default values.
	public static void restoreDefaultValues() {
		checkersBoard = new CheckersBoard();
		/*
		halfMoveGameBoard = new CheckersPiece[gameParameters.numOfRows][NUM_OF_ROWS_AND_COLUMNS];
		
		for (int i=0; i<gameParameters.numOfRows; i++) {
			for (int j=0; j<checkersBoard.getNumOfColumns(); j++) {
				halfMoveGameBoard[i][j] = new EmptyTile();
			}	
		}
 		*/
		
		startingPosition = "";
		endingPosition = "";

		previousCheckersBoards.clear();
		previousCapturedPiecesImages.clear();
		redoCheckersBoards.clear();
		redoCapturedPiecesImages.clear();


		startingButtonIsClicked = false;
		
		hintPositions = new HashSet<>();
		
		if (undoItem != null)
			undoItem.setEnabled(false);
		if (redoItem != null)
			redoItem.setEnabled(false);
		
		if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI) {
			if (gameParameters.getAiType() == AiType.MINIMAX_AI) {
				if (gameParameters.getHumanPlayerAllegiance() == Allegiance.WHITE) {
					ai = new MiniMaxAi(gameParameters.getAi1MaxDepth(), Constants.BLACK);
				} else if (gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
					ai = new MiniMaxAi(gameParameters.getAi1MaxDepth(), Constants.WHITE);
				}
			} else if (gameParameters.getAiType() == AiType.RANDOM_AI) {
				if (gameParameters.getHumanPlayerAllegiance() == Allegiance.WHITE) {
					randomAiAllegiance = Allegiance.BLACK;
				} else if (gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
					randomAiAllegiance = Allegiance.WHITE;
				}
			}
		}
		
		isGameOver = false;
		
		gameResult = GameResult.NONE;

		setTurnMessage();
		
		// whiteMinimaxAiMoveAverageSecs = 0;
		// blackMinimaxAiMoveAverageSecs = 0;
	}


	// This method is only called from inside a checkers button listener.
	public static void checkersButtonClick(int row, int column, JButton button) {
		// System.out.println("row: " + row + ", column: " + column);
		
		hideHintPositions(hintPositions);
		
		String position = Utilities.getPositionByRowCol(row, column);
		// System.out.println("position: " + position);
		CheckersPiece checkersPiece = checkersBoard.getGameBoard()[row][column];
		// System.out.println("checkersPiece: " + checkersPiece);
		
		int startingPositionRow = 0;
		int startingPositionColumn = 0;
		CheckersPiece startingPiece = null;
		if (!startingPosition.equals("")) {
			startingPositionRow = Utilities.getRowFromPosition(startingPosition);
			startingPositionColumn = Utilities.getColumnFromPosition(startingPosition);
			startingPiece = checkersBoard.getGameBoard()[startingPositionRow][startingPositionColumn];
		}

		if (!startingButtonIsClicked &&
			(checkersPiece.getAllegiance() == Allegiance.WHITE && checkersBoard.whitePlays()
				|| checkersPiece.getAllegiance() == Allegiance.BLACK && checkersBoard.blackPlays())) {
			
			startingPosition = position;
			// System.out.println("startingPosition: " + startingPosition);
			
			// System.out.println("checkersBoard: ");
			// System.out.println(checkersBoard);

			if (!(checkersPiece instanceof EmptyTile)) {

				Allegiance playerAllegiance = checkersBoard.whitePlays() ? Allegiance.WHITE : Allegiance.BLACK;
				boolean captureMoveExists = checkersBoard.checkIfCapturePositionExists(playerAllegiance);
				nextAndCapturePositions = checkersBoard.getNextAndCapturePositions(position);
				if (captureMoveExists) {
					checkersBoard.removeNoCapturePositions(nextAndCapturePositions);
				}
				// System.out.println("nextAndCapturePositions: " + nextAndCapturePositions);

				// Get the hint positions.
				hintPositions = nextAndCapturePositions.keySet();

				// System.out.println("checkersPiece: " + checkersPiece + ", position: " + position + ", hintPositions: " + hintPositions);

				// System.out.println("checkersBoard: ");
				// System.out.println(checkersBoard);

				changeTileColor(button, Color.CYAN);
				
				// Display the hint positions.
				if (hintPositions != null && hintPositions.size() != 0) {
					// System.out.println("hintPositions: " + hintPositions);
					for (String hintPosition: hintPositions) {
						// System.out.println("hintPosition: " + hintPosition);
						
						int hintPositionRow = Utilities.getRowFromPosition(hintPosition);
						int hintPositionColumn = Utilities.getColumnFromPosition(hintPosition);
						
						JButton hintPositionButton;
						
						if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
							hintPositionButton = 
								checkersBoardSquares[hintPositionRow][checkersBoard.getNumOfColumns() - 1 - hintPositionColumn];
						} else {
							hintPositionButton = 
								checkersBoardSquares[NUM_OF_ROWS_AND_COLUMNS - 1 - hintPositionRow][hintPositionColumn];
						}
						
						// System.out.println("startingPiece: " + startingPiece);
						// System.out.println("hint position: " + hintPosition);
						
						CheckersPiece hintPositionPiece = checkersBoard.getGameBoard()[hintPositionRow][hintPositionColumn];
						
						if (checkersPiece.getAllegiance() != hintPositionPiece.getAllegiance()
							&& hintPositionPiece.getAllegiance() != Allegiance.EMPTY) {
							changeTileColor(hintPositionButton, Color.RED);
						} else if (checkersPiece instanceof Man &&
									(checkersPiece.getAllegiance() == Allegiance.WHITE && hintPositionRow == NUM_OF_ROWS_AND_COLUMNS - 1
									|| checkersPiece.getAllegiance() == Allegiance.BLACK && hintPositionRow == 0)) {
							changeTileColor(hintPositionButton, Color.GREEN);
						} else if (hintPositionPiece instanceof EmptyTile) {
							changeTileColor(hintPositionButton, Color.BLUE);
						}
						
					}
				}
				
				// System.out.println("checkersBoard: ");
				// System.out.println(checkersBoard);

				startingButtonIsClicked = true;
			}
			
		} else if (startingButtonIsClicked && startingPiece != null &&
				(startingPiece.getAllegiance() == Allegiance.WHITE && checkersBoard.whitePlays()
				 || startingPiece.getAllegiance() == Allegiance.BLACK && checkersBoard.blackPlays())) {
			
			startingButtonIsClicked = false;
			
			endingPosition = position;
			// System.out.println("endingPosition: " + endingPosition);
			
			if (startingPosition.equals(endingPosition)
				|| !hintPositions.contains(endingPosition)) {
				
				JButton startingButton;
				Color startingButtonColor;
				if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
					startingButton = checkersBoardSquares[startingPositionRow][checkersBoard.getNumOfColumns() - 1 - startingPositionColumn];
					startingButtonColor = getColorByRowCol(startingPositionRow, checkersBoard.getNumOfColumns() - 1 - startingPositionColumn);
				} else {
					startingButton = checkersBoardSquares[NUM_OF_ROWS_AND_COLUMNS - 1 - startingPositionRow][startingPositionColumn];
					startingButtonColor = getColorByRowCol(NUM_OF_ROWS_AND_COLUMNS -1 - startingPositionRow, startingPositionColumn);
				}
				
				// System.out.println("startingButtonColor: " + startingButtonColor);
				changeTileColor(startingButton, startingButtonColor);
				
				startingButtonIsClicked = false;
				return;
			} 
			
			else if (!startingPosition.equals(endingPosition)) {
				if (hintPositions.contains(endingPosition)) {
					
					previousCheckersBoards.push(new CheckersBoard(checkersBoard));
					
					// Push to the previousCapturedPiecesImages Stack.
					JLabel[] newCapturedPiecesImages = new JLabel[31];
					for (int i=0; i<=30; i++) {
						newCapturedPiecesImages[i] = new JLabel(capturedPiecesImages[i].getIcon());
					}
					previousCapturedPiecesImages.push(newCapturedPiecesImages);
					
					redoCheckersBoards.clear();
					redoCapturedPiecesImages.clear();
										
					// System.out.println("startingPositionGameBoard: ");
					// CheckersBoard.printCheckersBoard(startingPositionCheckersBoard.getGameBoard());
					
					// checkersBoard.movePieceFromAPositionToAnother(startingPosition, endingPosition, true);

					Set<String> capturePositions = nextAndCapturePositions.get(endingPosition);
					// System.out.println("capturePositions: " + capturePositions);

					Move move = new Move(startingPosition, endingPosition, capturePositions);
					checkersBoard.makeMove(move, true);

					hideHintPositions(hintPositions);
				}
				
				JButton startingButton;
				Color startingButtonColor;
				if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
					startingButton = checkersBoardSquares[startingPositionRow][checkersBoard.getNumOfColumns() - 1 - startingPositionColumn];
					startingButtonColor = getColorByRowCol(startingPositionRow, checkersBoard.getNumOfColumns() - 1 - startingPositionColumn);
				} else {
					startingButton = checkersBoardSquares[NUM_OF_ROWS_AND_COLUMNS - 1 - startingPositionRow][startingPositionColumn];
					startingButtonColor = getColorByRowCol(NUM_OF_ROWS_AND_COLUMNS - 1 - startingPositionRow, startingPositionColumn);
				}
				
				// System.out.println("startingButtonColor: " + startingButtonColor);
				changeTileColor(startingButton, startingButtonColor);
				
			}
			
			if (checkForGameOver()) return;

			if (gameParameters.isEnableSounds())
				Utilities.playSound("piece_move.wav");	

			if (hintPositions.contains(endingPosition)) {
				System.out.println();
				System.out.println(checkersBoard);
				
				// System.out.println("en passant position: " + checkersBoard.getEnPassantPosition());
				
				if (undoItem != null)
					undoItem.setEnabled(true);
				if (redoItem != null)
					redoItem.setEnabled(false);
				
                // Change checkersBoard turn.
				checkersBoard.setHalfMoveNumber(checkersBoard.getHalfMoveNumber() + 1);
		        checkersBoard.setPlayer(!checkersBoard.getPlayer());
				if (gameParameters.getGameMode() == GameMode.HUMAN_VS_HUMAN) {
					setTurnMessage();
				}
								
                if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI) {

                    /* MiniMax AI implementation here. */
                    if (gameParameters.getAiType() == AiType.MINIMAX_AI) {
                        // System.out.println("INSIDE MINIMAX AI");
                        minimaxAiMove(ai);
                    }

                    /* Random AI implementation here. */
                    else if (gameParameters.getAiType() == AiType.RANDOM_AI) {
                        // System.out.println("INSIDE RANDOM AI");
                        randomAiMove(randomAiAllegiance);
                    }
                    
                }
                
				setScoreMessage();
				
			}
		}
	}
	
	
	public static void configureCapturedPiecesImages(boolean capturedWhiteOrBlack) {
		if (capturedWhiteOrBlack == Constants.WHITE) {
			ImageIcon pieceImage = CheckersGUI.preparePieceIcon(Constants.WHITE_MAN_IMG_PATH, Constants.CAPTURED_PIECE_PIXEL_SIZE);
			CheckersGUI.capturedPiecesImages[checkersBoard.getWhiteCapturedPiecesCounter()].setIcon(pieceImage);
		} else if (capturedWhiteOrBlack == Constants.BLACK) {
			ImageIcon pieceImage = CheckersGUI.preparePieceIcon(Constants.BLACK_MAN_IMG_PATH, Constants.CAPTURED_PIECE_PIXEL_SIZE);
			CheckersGUI.capturedPiecesImages[31 - checkersBoard.getBlackCapturedPiecesCounter() - 1].setIcon(pieceImage);
		}

		setScoreMessage();
 	}
	
	
	public static boolean checkForGameOver() {
		/* Check for White win. */
		if (checkersBoard.whitePlays()) {
			checkersBoard.checkForWhiteWin();
			if (checkersBoard.isWhiteWin()) {
				gameResult = GameResult.WHITE_WIN;

				String turnMessage = "Move number: "
						+ (int) Math.ceil((float) checkersBoard.getHalfMoveNumber() / 2) + ". White wins!";
				turnTextPane.setText(turnMessage);

				if (gameParameters.isEnableSounds())
					Utilities.playSound("win.wav");

				int dialogResult = JOptionPane.showConfirmDialog(gui,
						"White wins! Black has no moves. Start a new game?", "Win", JOptionPane.YES_NO_OPTION);

				// System.out.println("dialogResult:" + dialogResult);

				startNewGameOrNot(dialogResult);

				return true;
			}
		}

		/* Check for Black win. */
		else {
			checkersBoard.checkForBlackWin();
			if (checkersBoard.isBlackWin()) {
				gameResult = GameResult.BLACK_WIN;

				String turnMessage = "Move number: "
						+ (int) Math.ceil((float) checkersBoard.getHalfMoveNumber() / 2) + ". Black wins!";
				turnTextPane.setText(turnMessage);

				if (gameParameters.isEnableSounds())
					Utilities.playSound("win.wav");

				int dialogResult = JOptionPane.showConfirmDialog(gui,
						"Black wins! White has no moves. Start a new game?", "Win", JOptionPane.YES_NO_OPTION);

				// System.out.println("dialogResult:" + dialogResult);

				startNewGameOrNot(dialogResult);

				return true;
			}
		}


		// 50 full moves without a checkersPiece capture Draw implementation.
		if (checkersBoard.checkForNoPieceCaptureDraw()) {
			int dialogResult = -1;

			if (!checkersBoard.whitePlays() && gameParameters.getHumanPlayerAllegiance() == Allegiance.WHITE
				|| !checkersBoard.blackPlays() && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK
				|| gameParameters.getGameMode() == GameMode.AI_VS_AI) {
				dialogResult = JOptionPane.showConfirmDialog(gui,
						(int) Math.ceil(Constants.NO_PIECE_CAPTURE_DRAW_HALF_MOVES_LIMIT / (double) 2) +
						" full moves have passed without a piece capture! Do you want to declare a draw?",
						"Draw", JOptionPane.YES_NO_OPTION);
			}

			// System.out.println("dialogResult:" + dialogResult);
			if (dialogResult == JOptionPane.YES_OPTION) {
				gameResult = GameResult.NO_PIECE_CAPTURE_DRAW;
				showDeclareDrawDialog();
				return true;
			}

		}

		return false;
	}


	private static void showDeclareDrawDialog() {

		String turnMessage = "Move number: " 
				+ (int) Math.ceil((float) checkersBoard.getHalfMoveNumber() / 2)
				+ ". It is a draw.";
		turnTextPane.setText(turnMessage);

		int dialogResult = JOptionPane.showConfirmDialog(gui, 
				"It is a draw! Start a new game?",
				"Draw", JOptionPane.YES_NO_OPTION);
		
		startNewGameOrNot(dialogResult);
		
	}
	

	/*
	private static void calculateAverageMinimaxAiMoveSecs() {
		if ((gameParameters.getGameMode() == GameMode.HUMAN_VS_AI || gameParameters.getGameMode() == GameMode.AI_VS_AI)
				&& gameParameters.getAiType() == AiType.MINIMAX_AI) {
			
			whiteMinimaxAiMoveAverageSecs = whiteMinimaxAiMoveAverageSecs / Math.ceil((double) checkersBoard.getHalfMoveNumber() / 2.0);
			blackMinimaxAiMoveAverageSecs = blackMinimaxAiMoveAverageSecs / Math.floor((double) checkersBoard.getHalfMoveNumber() / 2.0);
			
			if ((gameParameters.getGameMode() == GameMode.HUMAN_VS_AI && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK 
					|| gameParameters.getGameMode() == GameMode.AI_VS_AI))
				System.out.println("White Minimax AI move Average seconds: " + whiteMinimaxAiMoveAverageSecs);
			
			if ((gameParameters.getGameMode() == GameMode.HUMAN_VS_AI && gameParameters.getHumanPlayerAllegiance() == Allegiance.WHITE 
					|| gameParameters.getGameMode() == GameMode.AI_VS_AI))
				System.out.println("Black Minimax AI move Average seconds: " + blackMinimaxAiMoveAverageSecs);
		}
	}
	*/
	
	private static void startNewGameOrNot(int dialogResult) {
		// calculateAverageMinimaxAiMoveSecs();
		
		if (dialogResult == JOptionPane.YES_OPTION) {
			startNewGame();
		} else {
			if (undoItem != null)
				undoItem.setEnabled(true);
			if (redoItem != null)
				redoItem.setEnabled(false);
			disableCheckersBoardSquares();
		}
	}


	public static void randomAiMove(Allegiance aiAllegiance) {

		String randomAiStartingPosition = "";
		String randomAiEndingPosition = "";

		// This map is used for the Random AI implementation.
		Map<String, Set<String>> randomStartingEndingPositions = new TreeMap<>();
		
		/* STEP 1. Random starting position. */
		if (checkersBoard.whitePlays() && aiAllegiance == Allegiance.WHITE
				|| 
			checkersBoard.blackPlays() && aiAllegiance == Allegiance.BLACK) {
			for (int i = 0; i< NUM_OF_ROWS_AND_COLUMNS; i++) {
				for (int j = 0; j< NUM_OF_ROWS_AND_COLUMNS; j++) {
				    CheckersPiece currentCheckersPiece = checkersBoard.getGameBoard()[i][j];
					if (aiAllegiance == Allegiance.WHITE && currentCheckersPiece.getAllegiance() == Allegiance.WHITE
						|| aiAllegiance == Allegiance.BLACK && currentCheckersPiece.getAllegiance() == Allegiance.BLACK) {
						
						String randomStartingPosition = Utilities.getPositionByRowCol(i, j);

						Allegiance playerAllegiance = checkersBoard.whitePlays() ? Allegiance.WHITE : Allegiance.BLACK;
						boolean captureMoveExists = checkersBoard.checkIfCapturePositionExists(playerAllegiance);
						Map<String, Set<String>> nextAndCapturePositions = checkersBoard.getNextAndCapturePositions(randomAiStartingPosition);
						if (captureMoveExists) {
							checkersBoard.removeNoCapturePositions(nextAndCapturePositions);
						}

						Set<String> randomEndingPositions = nextAndCapturePositions.keySet();

						if (randomEndingPositions.size() > 0) {
							randomStartingEndingPositions.put(randomStartingPosition, randomEndingPositions);
							// System.out.println("randomStartingPosition: " + randomStartingPosition + " -> " + randomEndingPositions);
						}
						
					}
				}
			}

			Random r = new Random();
			List<String> keys = new ArrayList<>(randomStartingEndingPositions.keySet());
			if (randomStartingEndingPositions.size() > 0) {
				int randomStartingPositionIndex = r.nextInt(randomStartingEndingPositions.size());
				// System.out.println("randomStartingPositionIndex: " + randomStartingPositionIndex);
				randomAiStartingPosition = keys.get(randomStartingPositionIndex);
			}
			
		}

		// System.out.println("random starting position: " + randomAiStartingPosition);
		
		
		/* STEP 2. Random ending position. */
		Set<String> possibleEndingPositions = randomStartingEndingPositions.get(randomAiStartingPosition);

		
		// Get a random element from the set.
		Random r = new Random();
		int randomEndingPositionIndex = r.nextInt(possibleEndingPositions.size());
		// System.out.println("randomEndingPositionIndex: " + randomEndingPositionIndex);
		int i = 0;
		for (String possibleEndingPosition: possibleEndingPositions) {
		    if (i == randomEndingPositionIndex) {
		    	randomAiEndingPosition = possibleEndingPosition;
		    	break;
		    }
		    i++;
		}
		// System.out.println("random ending position: " + randomAiEndingPosition);
		
		// checkersBoard.movePieceFromAPositionToAnother(randomAiStartingPosition, randomAiEndingPosition, true);
		// hideHintPositions(possibleEndingPositions);

		Allegiance playerAllegiance = checkersBoard.whitePlays() ? Allegiance.WHITE : Allegiance.BLACK;
		boolean captureMoveExists = checkersBoard.checkIfCapturePositionExists(playerAllegiance);
		int currentRow = Utilities.getRowFromPosition(randomAiStartingPosition);
		int currentColumn = Utilities.getColumnFromPosition(randomAiStartingPosition);
		CheckersPiece checkersPiece = checkersBoard.getGameBoard()[currentRow][currentColumn];
		Map<String, Set<String>> nextAndCapturePositions = checkersBoard.getNextAndCapturePositions(randomAiStartingPosition);
		if (captureMoveExists) {
			checkersBoard.removeNoCapturePositions(nextAndCapturePositions);
		}

		Set<String> capturePositions = nextAndCapturePositions.get(randomAiEndingPosition);

		Move move = new Move(randomAiStartingPosition, randomAiEndingPosition, capturePositions, checkersBoard.evaluate());
		
		checkersBoard.makeMove(move, true);
		
		isGameOver = checkForGameOver();
		if (isGameOver) return;

		checkersBoard.setHalfMoveNumber(checkersBoard.getHalfMoveNumber() + 1);
        checkersBoard.setPlayer(!checkersBoard.getPlayer());

        setTurnMessage();
		
		System.out.println();
		System.out.println(checkersBoard);
	}
	
	
	// Gets called after the human player makes a move. It makes a Minimax AI move.
	public static void minimaxAiMove(MiniMaxAi ai) {
		/*
		if (checkersBoard.whitePlays()) {
			whiteMinimaxAiMoveElapsedSecs = -1;
		} else if (checkersBoard.blackPlays()) {
			blackMinimaxAiMoveElapsedSecs = -1;
		}
		Timer timer = initializeMinimaxAiMoveTimer();
		 */

		setTurnMessage();

		frame.paint(frame.getGraphics());
		frame.revalidate();
		frame.repaint();

		Move aiMove;
		if (checkersBoard.whitePlays()) {
			aiMove = ai.miniMax(checkersBoard);
		} else {
			aiMove = ai.miniMaxAlphaBeta(checkersBoard);
		}
		System.out.println("aiMove: " + aiMove);
		// System.out.println("lastCapturedPieceValue: " + checkersBoard.getLastCapturedPiecesValue());
		
		checkersBoard.makeMove(aiMove, true);
		System.out.println("board value after aiMove -> " + checkersBoard.evaluate());

		/*
        timer.cancel();
		if (checkersBoard.whitePlays())
			whiteMinimaxAiMoveAverageSecs += whiteMinimaxAiMoveElapsedSecs;
		else if (checkersBoard.blackPlays())
			blackMinimaxAiMoveAverageSecs += blackMinimaxAiMoveElapsedSecs;
		*/

		isGameOver = checkForGameOver();
		// System.out.println("isGameOver: " + isGameOver);
		if (isGameOver) return;

		checkersBoard.setHalfMoveNumber(checkersBoard.getHalfMoveNumber() + 1);
        checkersBoard.setPlayer(!checkersBoard.getPlayer());
        
        setTurnMessage();
		
		System.out.println();
		System.out.println(checkersBoard);
	}
	
	
	public static void playAiVsAi() {
		MiniMaxAi ai1 = new MiniMaxAi(gameParameters.getAi1MaxDepth(), Constants.WHITE);
		MiniMaxAi ai2 = new MiniMaxAi(gameParameters.getAi2MaxDepth(), Constants.BLACK);
				
		while (!isGameOver) {
			System.out.println(turnTextPane.getText());
			aiVsAiMove(ai1, Allegiance.WHITE);
			
			if (!isGameOver) {
				System.out.println(turnTextPane.getText());
				
				try {
					Thread.sleep(Constants.AI_MOVE_MILLISECONDS);
				} catch (InterruptedException e) {
					e.printStackTrace();
				}
				
				aiVsAiMove(ai2, Allegiance.BLACK);
			}
			
			if (!isGameOver) {
				try {
					Thread.sleep(Constants.AI_MOVE_MILLISECONDS);
				} catch (InterruptedException e) {
					e.printStackTrace();
				}
			}
		}
		
		if (undoItem != null)
			undoItem.setEnabled(true);
	}
	

	private static void aiVsAiMove(MiniMaxAi ai, Allegiance allegiance) {

		previousCheckersBoards.push(new CheckersBoard(checkersBoard));
		
		// Push to the previousCapturedPiecesImages Stack.
		aiVsAiNewCapturedPiecesImages = new JLabel[31];
		for (int i=0; i<=30; i++) {
			aiVsAiNewCapturedPiecesImages[i] = new JLabel(capturedPiecesImages[i].getIcon());
		}
		previousCapturedPiecesImages.push(aiVsAiNewCapturedPiecesImages);
		
		// System.out.println("white plays: " + checkersBoard.whitePlays());
		if (gameParameters.getAiType() == AiType.MINIMAX_AI) {
			minimaxAiMove(ai);
		} else {
			randomAiMove(allegiance);
		}

		setTurnMessage();
		setScoreMessage();
		
		frame.paint(frame.getGraphics());
		frame.revalidate();
		frame.repaint();
	}


	public static void hideHintPositions(Set<String> positionsToHide) {
		if (positionsToHide != null && positionsToHide.size() != 0) {
			for (String hintPosition: positionsToHide) {
				// System.out.println("hide hint position: " + hintPosition);
				int row = Utilities.getRowFromPosition(hintPosition);
				int column = Utilities.getColumnFromPosition(hintPosition);
				// System.out.println("hide hint row: " + row + ", hide hint column: " + column);
				
				JButton button;
				Color buttonColor;
				if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
					button = checkersBoardSquares[row][checkersBoard.getNumOfColumns() - 1 - column];
					buttonColor = getColorByRowCol(row, checkersBoard.getNumOfColumns() - 1 - column);
				} else {
					button = checkersBoardSquares[NUM_OF_ROWS_AND_COLUMNS - 1 - row][column];
					buttonColor = getColorByRowCol(NUM_OF_ROWS_AND_COLUMNS - 1 - row, column);
				}
				
				changeTileColor(button, buttonColor);
			}
		}
	}


	private static void changeTileColor(JButton button, Color color) {
		button.setBackground(color);
	}
	
	
	public static Color getColorByRowCol(int row, int column) {
		Color color;
		if ((column % 2 == 1 && row % 2 == 1)
				//) {
			|| (column % 2 == 0 && row % 2 == 0)) {
			color = gameParameters.getWhiteTileColor();
		} else {
			color = gameParameters.getBlackTileColor();
		}
		return color;
	}
	
	
	public static ImageIcon preparePieceIcon(String imagePath, int size) {
		ImageIcon pieceIcon = new ImageIcon(ResourceLoader.load(imagePath));
		Image image = pieceIcon.getImage(); // transform it 
		 // scale it the smooth way
		Image newImg = image.getScaledInstance(size, size, java.awt.Image.SCALE_SMOOTH);
		pieceIcon = new ImageIcon(newImg);  // transform it back
		return pieceIcon; 
	}
	
	
	// It inserts the given checkersPiece to the given position on the board
	// (both the data structure and the GUI)
	public static void placePieceToPosition(String position, CheckersPiece checkersPiece) {
		String imagePath = "";
		
		if (checkersPiece.getAllegiance() == Allegiance.WHITE) {
			if (checkersPiece instanceof Man) {
				imagePath = Constants.WHITE_MAN_IMG_PATH;
			} else if (checkersPiece instanceof King) {
				imagePath = Constants.WHITE_KING_IMG_PATH;
			}
		}
		
		else if (checkersPiece.getAllegiance() == Allegiance.BLACK) {
			if (checkersPiece instanceof Man) {
				imagePath = Constants.BLACK_MAN_IMG_PATH;
			} else if (checkersPiece instanceof King) {
				imagePath = Constants.BLACK_KING_IMG_PATH;
			}
		}
		
		ImageIcon pieceImage = CheckersGUI.preparePieceIcon(imagePath, Constants.CHESS_SQUARE_PIXEL_SIZE);
		
		// int column = (int) Character.toUpperCase(position.charAt(0)) - 65;
		// int row = N - Character.getNumericValue(position.charAt(1));
		
		int column = Utilities.getColumnFromPosition(position);
		int row = Utilities.getRowFromPosition(position);
		
		// System.out.println("checkersBoardSquares.length: " + checkersBoardSquares.length);
		// System.out.println("checkersBoardSquares[0].length: " + checkersBoardSquares[0].length);
		
		if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
			checkersBoardSquares[row][checkersBoard.getNumOfColumns() - 1 - column].setIcon(pieceImage);
		} else {
			checkersBoardSquares[NUM_OF_ROWS_AND_COLUMNS - 1 - row][column].setIcon(pieceImage);
		}
		
		checkersBoard.getGameBoard()[row][column] = checkersPiece;
	}
	
	
	// It removes the given checkersPiece from the board (both the data structure and the GUI).
	public static void removePieceFromPosition(String position) {
		
		// int column = (int) Character.toUpperCase(position.charAt(0)) - 65;
		// int row = N - Character.getNumericValue(position.charAt(1));
		
		int column = Utilities.getColumnFromPosition(position);
		int row = Utilities.getRowFromPosition(position);
		
		// Our checkers pieces are 64x64 px in size, so we'll
		// 'fill this in' using a transparent icon.
		ImageIcon icon = new ImageIcon(new BufferedImage(
				Constants.CHESS_SQUARE_PIXEL_SIZE, Constants.CHESS_SQUARE_PIXEL_SIZE, BufferedImage.TYPE_INT_ARGB));
		
		if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
			checkersBoardSquares[row][checkersBoard.getNumOfColumns() - 1 - column].setIcon(icon);
		} else {
			checkersBoardSquares[NUM_OF_ROWS_AND_COLUMNS - 1 - row][column].setIcon(icon);
		}
		
		checkersBoard.getGameBoard()[row][column] = new EmptyTile();
	}
	
	
	public static void placePiecesToCheckersBoard() {

		placePieceToPosition("A1", new Man(Allegiance.WHITE));
		placePieceToPosition("C1", new Man(Allegiance.WHITE));
		placePieceToPosition("E1", new Man(Allegiance.WHITE));
		placePieceToPosition("G1", new Man(Allegiance.WHITE));
		placePieceToPosition("B2", new Man(Allegiance.WHITE));
		placePieceToPosition("D2", new Man(Allegiance.WHITE));
		placePieceToPosition("F2", new Man(Allegiance.WHITE));
		placePieceToPosition("H2", new Man(Allegiance.WHITE));

		if (gameParameters.getNumOfCheckers() == 12) {
            placePieceToPosition("A3", new Man(Allegiance.WHITE));
            placePieceToPosition("C3", new Man(Allegiance.WHITE));
            placePieceToPosition("E3", new Man(Allegiance.WHITE));
            placePieceToPosition("G3", new Man(Allegiance.WHITE));
        }

		if (gameParameters.getNumOfCheckers() == 12) {
			placePieceToPosition("B6", new Man(Allegiance.BLACK));
			placePieceToPosition("D6", new Man(Allegiance.BLACK));
			placePieceToPosition("F6", new Man(Allegiance.BLACK));
			placePieceToPosition("H6", new Man(Allegiance.BLACK));
		}
		placePieceToPosition("A7", new Man(Allegiance.BLACK));
		placePieceToPosition("C7", new Man(Allegiance.BLACK));
		placePieceToPosition("E7", new Man(Allegiance.BLACK));
		placePieceToPosition("G7", new Man(Allegiance.BLACK));
		placePieceToPosition("B8", new Man(Allegiance.BLACK));
		placePieceToPosition("D8", new Man(Allegiance.BLACK));
		placePieceToPosition("F8", new Man(Allegiance.BLACK));
		placePieceToPosition("H8", new Man(Allegiance.BLACK));

		checkersBoard.setCovers();
		
		setTurnMessage();
	}
	
	
	public static void placePiecesToCheckersBoard(CheckersBoard checkersBoard) {

		for (int i=0; i<checkersBoard.getNumOfRows(); i++) {
			for (int j=0; j<checkersBoard.getNumOfColumns(); j++) {
				String piecePosition = Utilities.getPositionByRowCol(i, j);
				placePieceToPosition(piecePosition, checkersBoard.getGameBoard()[i][j]);
			}
		}
		checkersBoard.setCovers();
		
		setTurnMessage();
	}

	
    public static void placePiecesToCheckersBoard(String position) {

        try {
            checkersBoard = PositionUtilities.getCheckersBoardFromPosition(position);
        } catch (InvalidPositionFormatException ex) {
            System.err.println(ex.getMessage());
            System.exit(1);
        }

        for (int i=0; i<checkersBoard.getNumOfRows(); i++) {
            for (int j=0; j<checkersBoard.getNumOfColumns(); j++) {
                String piecePosition = Utilities.getPositionByRowCol(i, j);
                placePieceToPosition(piecePosition, checkersBoard.getGameBoard()[i][j]);
            }
        }
        checkersBoard.setCovers();

        setTurnMessage();
    }
    
    
	public static void makeCheckersBoardSquaresEmpty() {
		for (int i = 0; i<checkersBoard.getNumOfRows(); i++) {
			for (int j = 0; j< NUM_OF_ROWS_AND_COLUMNS; j++) {
				// checkersBoardSquares[i][j].setEnabled(true);
				
				// Our checkers pieces are 64x64 px in size, so we'll
				// 'fill this in' using a transparent icon.
				ImageIcon icon = new ImageIcon(new BufferedImage(
						Constants.CHESS_SQUARE_PIXEL_SIZE, Constants.CHESS_SQUARE_PIXEL_SIZE, BufferedImage.TYPE_INT_ARGB));
				checkersBoardSquares[i][j].setIcon(icon);
				
				Color color = getColorByRowCol(i, j);
				checkersBoardSquares[i][j].setBackground(color);
				checkersBoardSquares[i][j].setOpaque(true);
				// checkersBoardSquares[i][j].setBorderPainted(false);
				
				checkersBoard.getGameBoard()[checkersBoard.getNumOfRows() - 1 - i][j] = new EmptyTile();
				checkersBoard.setCovers();
			}
		}
	}
	
	
	public static void enableCheckersBoardButtons() {
		for (int i = 0; i< NUM_OF_ROWS_AND_COLUMNS; i++) {
			for (int j = 0; j< NUM_OF_ROWS_AND_COLUMNS; j++) {
				JButton button = checkersBoardSquares[i][j];
				button.setEnabled(true);
				
				int row;
				int column;
				if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
					row = i;
					column = checkersBoard.getNumOfColumns() - 1 - j;
				} else {
					row = checkersBoard.getNumOfRows() - 1 - i;
					column = j;
				}
				
				button.addActionListener(e -> checkersButtonClick(row, column, button));
			}
		}
		buttonsEnabled = true;
	}
	
	
	public static void disableCheckersBoardSquares() {
		for (int i = 0; i< NUM_OF_ROWS_AND_COLUMNS; i++) {
			for (int j = 0; j< NUM_OF_ROWS_AND_COLUMNS; j++) {
				// checkersBoardSquares[i][j].setEnabled(false);
				
				checkersBoardSquares[i][j].removeActionListener(checkersBoardSquares[i][j].getActionListeners()[0]);
			}
		}
		buttonsEnabled = false;
	}
	
	
	public final JComponent getGui() {
		return gui;
	}
	
	
	public static void main(String[] args) {
		@SuppressWarnings("unused")
		CheckersGUI cbg = new CheckersGUI(TITLE);
		CheckersGUI.placePiecesToCheckersBoard();
		
		System.out.println(checkersBoard);
	}

}
