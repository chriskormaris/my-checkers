package com.chriskormaris.mycheckers.gui.frame;

import com.chriskormaris.mycheckers.api.checkers_board.CheckersBoard;
import com.chriskormaris.mycheckers.api.checkers_board.Move;
import com.chriskormaris.mycheckers.api.enumeration.Allegiance;
import com.chriskormaris.mycheckers.api.enumeration.GameMode;
import com.chriskormaris.mycheckers.api.square.EmptySquare;
import com.chriskormaris.mycheckers.api.square.King;
import com.chriskormaris.mycheckers.api.square.Square;
import com.chriskormaris.mycheckers.api.util.Constants;
import com.chriskormaris.mycheckers.api.util.FenUtils;
import com.chriskormaris.mycheckers.gui.enumeration.GuiType;
import com.chriskormaris.mycheckers.gui.util.GameParameters;
import com.chriskormaris.mycheckers.gui.util.GuiConstants;
import com.chriskormaris.mycheckers.gui.util.GuiUtils;
import com.chriskormaris.mycheckers.gui.util.ResourceLoader;
import com.chriskormaris.mycheckers.gui.util.SoundUtils;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

/**
 * Example showing the use of a JLayeredPane to implement dragging an object
 * across a JPanel containing other objects.
 * <p>
 * Basic idea: Create a JLayeredPane as a container, then put the JPanel containing
 * the application's components or whatever in the JLayeredPane.DEFAULT_LAYER layer of that layered pane.
 * The code is going to drag a JComponent object by calling JComponent.setPosition(x, y)
 * on the component. When a mouse is clicked on the panel to start the dragging, put the
 * component on the drag layer of the layered pane; as it is dragged, continue to call
 * setPosition to move it. When the mouse is released, use the x.y position of the release
 * to decide what to do with it next.
 */
public class DragAndDropFrame extends CheckersFrame implements MouseListener, MouseMotionListener {

	// The size of each square on the checkersPanel is almost: 125 x 120
	int squareWidth;
	int squareHeight;

	JLayeredPane layeredPane;

	JLabel checkerLabel;

	int xAdjustment;
	int yAdjustment;

	boolean mouseIsPressed;

	boolean checkersPanelEnabled;

	public DragAndDropFrame() {
		this(GuiConstants.TITLE);
	}

	public DragAndDropFrame(String title) {
		super(title);

		Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
		height = (int) screenSize.getHeight() - 160;
		width = height + 100;

		gameParameters = new GameParameters();
		gameParameters.setGuiType(GuiType.DRAG_AND_DROP);
		gameParameters.setNumOfRowsAndColumns(Constants.DEFAULT_NUM_OF_ROWS_AND_COLUMNS);
		newGameParameters = new GameParameters(gameParameters);

		checkersPanelEnabled = true;

		initializeGUI();

		BufferedImage icon;
		try {
			icon = ImageIO.read(ResourceLoader.load(GuiConstants.ICON_PATH));
			super.setIconImage(icon);
		} catch (IOException ex) {
			throw new RuntimeException(ex);
		}

		super.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
		super.pack();
		super.setLocationRelativeTo(null);
		super.setVisible(true);
		super.setResizable(false);

		int cornerPosition = getSquareIndex(checkersBoard.getNumOfRows(), checkersBoard.getNumOfColumns());
		JPanel checkerPanel = (JPanel) checkersPanel.getComponent(cornerPosition);

		squareHeight = (int) checkerPanel.getLocation().getY() / checkersBoard.getNumOfRows();
		squareWidth = (int) checkerPanel.getLocation().getX() / checkersBoard.getNumOfColumns();
	}

	@Override
	void initializeGUI() {
		configureGuiStyle();

		// Set up the main GUI.
		guiPanel.setLayout(new BoxLayout(guiPanel, BoxLayout.Y_AXIS));

		initializeMoveTextPaneBar();
		setMoveText();

		initializeCheckersPanel();

		initializeCapturedCheckersPanel();
		initializeCapturedCheckersImages();

		setScoreAndTimeText();
	}

	@Override
	void initializeCheckersPanel() {
		// Use a Layered Pane for this application

		layeredPane = new JLayeredPane();
		layeredPane.setPreferredSize(new Dimension(width, height));
		layeredPane.addMouseListener(this);
		layeredPane.addMouseMotionListener(this);

		//  Add a checkers board to the Layered Pane on the DEFAULT layer
		checkersPanel = new JPanel();
		checkersPanel.setLayout(new GridLayout(checkersBoard.getNumOfRows() + 2, checkersBoard.getNumOfColumns() + 2));
		checkersPanel.setPreferredSize(new Dimension(width, height));
		checkersPanel.setBounds(0, 0, width, height);
		checkersPanel.setFocusable(false);

		layeredPane.add(checkersPanel, JLayeredPane.DEFAULT_LAYER);
		layeredPane.setFocusable(false);

		// fill the checkers panel
		checkersPanel.add(new JLabel(""));

		// fill the top row
		// Remember: ASCII decimal character code for the character 'A' is 65
		if (flipBoard) {
			for (int j = checkersBoard.getNumOfColumns() - 1; j >= 0; j--) {
				checkersPanel.add(new JLabel(String.valueOf((char) ((int) 'A' + j)), SwingConstants.CENTER));
			}
		} else {
			for (int j = 0; j < checkersBoard.getNumOfColumns(); j++) {
				checkersPanel.add(new JLabel(String.valueOf((char) ((int) 'A' + j)), SwingConstants.CENTER));
			}
		}

		checkersPanel.add(new JLabel(""));

		// Build the Checkers Board squares
		// We use a 8x8 grid, and put a JPanel with BorderLayout on each square.
		for (int i = 0; i < checkersBoard.getNumOfRows(); i++) {
			for (int j = 0; j < checkersBoard.getNumOfColumns() + 1; j++) {
				JPanel square = new JPanel(new BorderLayout());
				square.setBackground(getColorByRowCol(i, j));
				square.setFocusable(false);

				if (j == 0 || j == checkersBoard.getNumOfColumns()) {
					int rankNumber = checkersBoard.getNumOfRows() - i;
					if (flipBoard) {
						rankNumber = i + 1;
					}
					checkersPanel.add(new JLabel(String.valueOf(rankNumber), SwingConstants.CENTER));
				} else {
					checkersPanel.add(square);
				}
				if (j == 0) {
					checkersPanel.add(square);
				}
			}
		}

		// fill the bottom row
		checkersPanel.add(new JLabel(""));

		if (flipBoard) {
			for (int j = checkersBoard.getNumOfColumns() - 1; j >= 0; j--) {
				checkersPanel.add(new JLabel(String.valueOf((char) ((int) 'A' + j)), SwingConstants.CENTER));
			}
		} else {
			for (int j = 0; j < checkersBoard.getNumOfColumns(); j++) {
				checkersPanel.add(new JLabel(String.valueOf((char) ((int) 'A' + j)), SwingConstants.CENTER));
			}
		}

		guiPanel.add(layeredPane, BorderLayout.CENTER);
		super.getContentPane().add(guiPanel);
	}

	@Override
	void undo() {
		if (mouseIsPressed) return;
		if (!undoCheckersBoards.isEmpty()) {
			System.out.println("Undo is pressed!");

			if (gameParameters.getGameMode() != GameMode.AI_VS_AI) {
				if (!checkersPanelEnabled) {
					checkersPanelEnabled = true;
				}
			}

			redoCheckersBoards.push(new CheckersBoard(checkersBoard));
			checkersBoard = undoCheckersBoards.pop();
			redrawCheckersBoard();

			redoCapturedCheckers.push(capturedCheckers.clone());
			capturedCheckers = undoCapturedCheckers.pop();
			resetCapturedCheckersPanel();

			resetScore();
			setScoreAndTimeText();

			setMoveText();

			System.out.println();
			System.out.println(checkersBoard);

			if (undoCheckersBoards.isEmpty()) {
				undoItem.setEnabled(false);
				undoButton.setEnabled(false);
			}

			if (redoItem != null) {
				redoItem.setEnabled(true);
				redoButton.setEnabled(true);
			}

			if (exportFenPositionItem != null) {
				exportFenPositionItem.setEnabled(true);
			}

			if (saveCheckpointItem != null) {
				saveCheckpointItem.setEnabled(true);
			}

			isGameOver = false;
		}
	}

	// NOTE: We are not able to perform a redo,
	// if we are in a terminal state, because the game has ended.
	@Override
	void redo() {
		if (mouseIsPressed) return;
		if (!redoCheckersBoards.isEmpty()) {
			System.out.println("Redo is pressed!");

			undoCheckersBoards.push(new CheckersBoard(checkersBoard));
			checkersBoard = redoCheckersBoards.pop();
			redrawCheckersBoard();

			capturedCheckers = redoCapturedCheckers.pop();
			undoCapturedCheckers.push(capturedCheckers.clone());
			resetCapturedCheckersPanel();

			resetScore();
			setScoreAndTimeText();

			if (redoCheckersBoards.isEmpty()) {
				redoItem.setEnabled(false);
				redoButton.setEnabled(false);
			}

			System.out.println();
			System.out.println(checkersBoard);

			if (undoItem != null) {
				undoItem.setEnabled(true);
				undoButton.setEnabled(true);
			}

			if (!checkForGameOver()) {
				setMoveText();
			}
		}
	}

	@Override
	public void startNewGame() {
		if (newGameParameters.getGuiType() == GuiType.DRAG_AND_DROP) {
			startNewGame(null);
		} else if (newGameParameters.getGuiType() == GuiType.BUTTONS) {
			super.dispose();
			CheckersFrame buttonsFrame = new ButtonsFrame();
			buttonsFrame.newGameParameters = newGameParameters;
			buttonsFrame.startNewGame();
		}
	}

	@Override
	public void startNewGame(String fenPosition) {
		System.out.println("Starting new game!");

		gameParameters = new GameParameters(newGameParameters);

		flipBoard = gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
				&& gameParameters.getHumanAllegiance().isBlack();

		if (undoItem != null) {
			undoItem.setEnabled(false);
			undoButton.setEnabled(false);
		}
		if (redoItem != null) {
			redoItem.setEnabled(false);
			redoButton.setEnabled(false);
		}

		guiPanel.removeAll();

		restoreDefaultValues(fenPosition);

		initializeGUI();

		guiPanel.revalidate();
		guiPanel.repaint();
		super.paint(getGraphics());
		super.repaint();

		redrawCheckersBoard();
		revalidate();

		initializeAI();

		setMoveText();

		System.out.println();
		System.out.println(checkersBoard);

		if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
				&& gameParameters.getHumanAllegiance() == Allegiance.BLACK) {
			aiMove(ai);
		} else if (gameParameters.getGameMode() == GameMode.AI_VS_AI) {
			playAiVsAi();
		}
	}

	// Restores all the default values.
	@Override
	void restoreDefaultValues(String fenPosition) {
		if (fenPosition == null) {
			checkersBoard = new CheckersBoard(
					gameParameters.getNumOfRowsAndColumns(),
					gameParameters.getNumOfCheckers()
			);
		} else {
			checkersBoard = FenUtils.getCheckersBoardFromFenPosition(fenPosition);
		}

		startingPosition = "";
		endingPosition = "";

		undoCheckersBoards.clear();
		redoCheckersBoards.clear();

		initializeCapturedCheckers();

		undoCapturedCheckers.clear();
		redoCapturedCheckers.clear();

		if (fenPosition == null) {
			score = 0;
		} else {
			resetScore();
		}

		whiteCapturedCheckersCounter = 0;
		blackCapturedCheckersCounter = 0;

		mouseIsPressed = false;

		nextPositions = new HashSet<>();

		if (undoItem != null) {
			undoItem.setEnabled(false);
			undoButton.setEnabled(false);
		}
		if (redoItem != null) {
			redoItem.setEnabled(false);
			redoButton.setEnabled(false);
		}
		if (exportFenPositionItem != null) {
			exportFenPositionItem.setEnabled(true);
		}
		if (saveCheckpointItem != null) {
			saveCheckpointItem.setEnabled(true);
		}

		checkersPanelEnabled = true;

		isGameOver = false;

		whiteElapsedSeconds = 0;
		blackElapsedSeconds = 0;
		timeUp = false;
		if (gameParameters.getGameMode() == GameMode.HUMAN_VS_HUMAN && gameParameters.isEnableTimeLimit()) {
			initializeTimers();
		} else {
			if (whiteTimer != null) {
				whiteTimer.stop();
			}
			if (blackTimer != null) {
				blackTimer.stop();
			}
		}
	}

	@Override
	void makeDisplayMove(Move move) {
		String positionStart = move.getPositionStart();
		int rowStart = checkersBoard.getRowFromPosition(positionStart);
		int columnStart = checkersBoard.getColumnFromPosition(positionStart);
		Square startingSquare = checkersBoard.getGameBoard()[rowStart][columnStart];

		String positionEnd = move.getPositionEnd();
		int rowEnd = checkersBoard.getRowFromPosition(positionEnd);

		Set<String> capturePositions = move.getCapturePositions();

		redoCheckersBoards.clear();
		redoCapturedCheckers.clear();

		if (gameParameters.getGameMode() != GameMode.HUMAN_VS_AI
				|| (gameParameters.getHumanAllegiance().isWhite() && checkersBoard.whitePlays()
				|| gameParameters.getHumanAllegiance().isBlack() && checkersBoard.blackPlays())) {
			undoCheckersBoards.push(new CheckersBoard(checkersBoard));
			undoCapturedCheckers.push(capturedCheckers.clone());
		}

		checkersBoard.makeMove(move, true);

		// Remove captured checkers implementation here.
		if (!capturePositions.isEmpty()) {
			for (String capturePosition : capturePositions) {
				if (!capturePosition.equals(positionEnd)) {
					checkersBoard.getCheckersToPlace().put(capturePosition, EmptySquare.getInstance());
				}
			}
		}

		// Implementation of "man promotion" here.
		if (startingSquare.isMan()
				&& (startingSquare.isWhite() && rowEnd == 0
				|| startingSquare.isBlack() && rowEnd == checkersBoard.getNumOfRows() - 1)) {

			for (String position : checkersBoard.getPositionsToRemove()) {
				removeCheckerFromPosition(position);
			}
			for (String position : checkersBoard.getCheckersToPlace().keySet()) {
				removeCheckerFromPosition(position);
				Square squareToPlace = checkersBoard.getCheckersToPlace().get(position);
				placeCheckerToPosition(position, squareToPlace);
			}

			if (startingSquare.isWhite()) {
				JOptionPane.showMessageDialog(
						this,
						"Promoting White Man to King!",
						"White Man Promotion",
						JOptionPane.INFORMATION_MESSAGE
				);
			} else {
				JOptionPane.showMessageDialog(
						this,
						"Promoting Black Man to King!",
						"Black Man Promotion",
						JOptionPane.INFORMATION_MESSAGE
				);
			}

			Square king = new King(startingSquare.getAllegiance());
			checkersBoard.getCheckersToPlace().put(positionEnd, king);
		}

		// Increase halfMove.
		checkersBoard.setHalfMoveNumber(checkersBoard.getHalfMoveNumber() + 1);
		checkersBoard.setPlayer(checkersBoard.getNextPlayer());

		// Add captured checkers to "capturedCheckersPanel".
		if (!capturePositions.isEmpty()) {
			Allegiance capturedCheckersAllegiance = Allegiance.NONE;
			if (startingSquare.isWhite()) {
				capturedCheckersAllegiance = Allegiance.BLACK;
			} else if (startingSquare.isBlack()) {
				capturedCheckersAllegiance = Allegiance.WHITE;
			}
			for (int i = 0; i < capturePositions.size(); i++) {
				updateCapturedCheckers(capturedCheckersAllegiance);
				addCapturedCheckerImage(capturedCheckersAllegiance);
			}
		}

		for (String position : checkersBoard.getPositionsToRemove()) {
			removeCheckerFromPosition(position);
		}
		for (String position : checkersBoard.getCheckersToPlace().keySet()) {
			removeCheckerFromPosition(position);
			Square squareToPlace = checkersBoard.getCheckersToPlace().get(position);
			placeCheckerToPosition(position, squareToPlace);
		}
		checkersBoard.getPositionsToRemove().clear();
		checkersBoard.getCheckersToPlace().clear();

		setMoveText();

		resetScore();
		setScoreAndTimeText();

		System.out.println();
		System.out.println(checkersBoard);
	}

	@Override
	void showNextPositions(Square square) {
		for (String nextPosition : nextPositions) {
			int nextPositionRow = checkersBoard.getRowFromPosition(nextPosition);
			int nextPositionColumn = checkersBoard.getColumnFromPosition(nextPosition);

			if (flipBoard) {
				nextPositionRow = checkersBoard.getNumOfRows() - 1 - nextPositionRow;
				nextPositionColumn = checkersBoard.getNumOfColumns() - 1 - nextPositionColumn;
			}

			int nextPositionIndex = getSquareIndex(nextPositionRow + 1, nextPositionColumn + 1);
			Component nextPositionComponent = checkersPanel.getComponent(nextPositionIndex);
			Square nextPositionSquare = checkersBoard.getCheckerFromPosition(nextPosition);

			Set<String> capturePositions = nextAndCapturePositions.get(nextPosition);
			if (!capturePositions.isEmpty()) {
				nextPositionComponent.setBackground(Color.RED);
			} else if (nextPositionSquare.isEmpty()) {
				nextPositionComponent.setBackground(Color.BLUE);
			}

			if (square.isMan() &&
					(!flipBoard
							&& (square.isWhite()
							&& nextPositionRow == 0
							|| square.isBlack()
							&& nextPositionRow == checkersBoard.getNumOfRows() - 1)
							|| flipBoard
							&& (square.isWhite()
							&& nextPositionRow == checkersBoard.getNumOfRows() - 1
							|| square.isBlack()
							&& nextPositionRow == 0))
			) {
				nextPositionComponent.setBackground(Color.GREEN);
			}
		}
	}

	@Override
	void hideNextPositions() {
		if (startingPosition != null && !startingPosition.isEmpty()) {
			int startingPositionRow = checkersBoard.getRowFromPosition(startingPosition);
			int startingPositionColumn = checkersBoard.getColumnFromPosition(startingPosition);

			if (flipBoard) {
				startingPositionRow = checkersBoard.getNumOfRows() - 1 - startingPositionRow;
				startingPositionColumn = checkersBoard.getNumOfColumns() - 1 - startingPositionColumn;
			}

			startingPositionRow += 1;
			startingPositionColumn += 1;

			int startingIndex = getSquareIndex(startingPositionRow, startingPositionColumn);
			Component startingComponent = checkersPanel.getComponent(startingIndex);
			startingComponent.setBackground(getColorByRowCol(startingPositionRow, startingPositionColumn));
		}
		if (gameParameters.isShowNextMoves()) {
			for (String nextPosition : nextPositions) {
				int nextPositionRow = checkersBoard.getRowFromPosition(nextPosition);
				int nextPositionColumn = checkersBoard.getColumnFromPosition(nextPosition);

				if (flipBoard) {
					nextPositionRow = checkersBoard.getNumOfRows() - 1 - nextPositionRow;
					nextPositionColumn = checkersBoard.getNumOfColumns() - 1 - nextPositionColumn;
				}

				int nextPositionIndex = getSquareIndex(nextPositionRow + 1, nextPositionColumn + 1);
				Component nextPositionComponent = checkersPanel.getComponent(nextPositionIndex);
				nextPositionComponent.setBackground(getColorByRowCol(nextPositionRow, nextPositionColumn));
			}
		}
	}

	@Override
	void redrawCheckersBoard() {
		for (int i = 0; i < checkersBoard.getNumOfRows(); i++) {
			for (int j = 0; j < checkersBoard.getNumOfColumns(); j++) {
				Square square = checkersBoard.getGameBoard()[i][j];
				String position = checkersBoard.getPositionByRowCol(i, j);
				removeCheckerFromPosition(position);
				placeCheckerToPosition(position, square);
			}
		}
	}

	private void addChecker(ImageIcon checker, int row, int column) {
		if (flipBoard) {
			row = checkersBoard.getNumOfRows() - 1 - row;
			column = checkersBoard.getNumOfColumns() - 1 - column;
		}

		int squareIndex = getSquareIndex(row, column);
		squareIndex += 11;  // skip the first row (10 JLabels) + 1 column

		try {
			JPanel checkerPanel = (JPanel) checkersPanel.getComponent(squareIndex);
			JLabel checkerLabel = new JLabel(checker);
			checkerPanel.add(checkerLabel);

			checkerPanel.setBackground(getColorByRowCol(row, column));
		} catch (ClassCastException ignored) {
		}
	}

	// It inserts the given checker to the given position on the board
	// (both the data structure and the GUI).
	@Override
	void placeCheckerToPosition(String position, Square square) {
		int column = checkersBoard.getColumnFromPosition(position);
		int row = checkersBoard.getRowFromPosition(position);
		checkersBoard.getGameBoard()[row][column] = square;

		String imagePath = GuiUtils.getImagePath(square);
		ImageIcon checkerImage = GuiUtils.prepareCheckerIcon(imagePath, GuiConstants.CHECKER_SQUARE_PIXEL_SIZE);
		addChecker(checkerImage, row, column);
	}

	@Override
	void disableCheckersPanelClicks() {
		checkersPanelEnabled = false;
	}

	private int getSquareIndex(int row, int column) {
		return row * (checkersBoard.getNumOfRows() + 2) + column;
	}

	private int getSquareRow(MouseEvent event) {
		return event.getY() / squareHeight;
	}

	private int getSquareColumn(MouseEvent event) {
		return event.getX() / squareWidth;
	}

	// It removes the given checker from the board (both the data structure and the JFrame).
	@Override
	void removeCheckerFromPosition(String position) {
		int row = checkersBoard.getRowFromPosition(position);
		int column = checkersBoard.getColumnFromPosition(position);

		checkersBoard.getGameBoard()[row][column] = EmptySquare.getInstance();

		if (flipBoard) {
			row = checkersBoard.getNumOfRows() - 1 - row;
			column = checkersBoard.getNumOfColumns() - 1 - column;
		}

		int threshold = 4;
		Component component = checkersPanel.findComponentAt(
				(squareWidth + threshold) * (column + 1),
				(squareHeight + threshold) * (row + 1)
		);

		try {
			checkerLabel = (JLabel) component;
			checkerLabel.setVisible(false);
			layeredPane.remove(checkerLabel);
		} catch (ClassCastException ignored) {
		}
	}

	@Override
	void placeCheckersToCheckersBoard(CheckersBoard checkersBoard) {
		for (int i = 0; i < checkersBoard.getNumOfRows(); i++) {
			for (int j = 0; j < checkersBoard.getNumOfColumns(); j++) {
				String checkerPosition = checkersBoard.getPositionByRowCol(i, j);
				placeCheckerToPosition(checkerPosition, checkersBoard.getGameBoard()[i][j]);
			}
		}
	}

	@Override
	void placeCheckersToCheckersBoard(String fenPosition) {
		checkersBoard = FenUtils.getCheckersBoardFromFenPosition(
				fenPosition,
				gameParameters.getNumOfRowsAndColumns(),
				gameParameters.getNumOfCheckers()
		);

		for (int i = 0; i < checkersBoard.getNumOfRows(); i++) {
			for (int j = 0; j < checkersBoard.getNumOfColumns(); j++) {
				String checkerPosition = checkersBoard.getPositionByRowCol(i, j);
				placeCheckerToPosition(checkerPosition, checkersBoard.getGameBoard()[i][j]);
			}
		}
	}

	// Add the selected checker to the dragging layer, so it can be moved.
	@Override
	public void mousePressed(MouseEvent event) {
		if (mouseIsPressed || !checkersPanelEnabled) return;

		// get the component where the user pressed; iff that's not a panel,
		// we'll put it on the dragging layer.
		Component component = checkersPanel.findComponentAt(event.getX(), event.getY());
		try {
			checkerLabel = (JLabel) component;
		} catch (ClassCastException ex) {
			return;
		}

		int row = getSquareRow(event);
		int column = getSquareColumn(event);

		// If the rank and file JLabels are pressed, then return.
		if (row == 0 || row == checkersBoard.getNumOfRows() + 1
				|| column == 0 || column == checkersBoard.getNumOfColumns() + 1) {
			return;
		}

		int startingRow = row;
		int startingColumn = column;
		if (flipBoard) {
			startingRow = (checkersBoard.getNumOfRows() + 2) - 1 - row;
			startingColumn = (checkersBoard.getNumOfColumns() + 2) - 1 - column;
		}

		startingPosition = checkersBoard.getPositionByRowCol(startingRow - 1, startingColumn - 1);
		Square square = checkersBoard.getCheckerFromPosition(startingPosition);

		if (square.isEmpty()) return;

		mouseIsPressed = true;

		boolean captureMoveExists = checkersBoard.checkIfCapturePositionExists(square.getAllegiance());
		nextAndCapturePositions = checkersBoard.getNextAndCapturePositions(startingPosition);
		if (captureMoveExists) {
			checkersBoard.removeNoCapturePositions(nextAndCapturePositions);
		}

		nextPositions = nextAndCapturePositions.keySet();

		if (square.isWhite() && checkersBoard.whitePlays()
				&& (gameParameters.getHumanAllegiance().isWhite()
				|| gameParameters.getGameMode() == GameMode.HUMAN_VS_HUMAN)
				|| square.isBlack() && checkersBoard.blackPlays()
				&& (gameParameters.getHumanAllegiance().isBlack()
				|| gameParameters.getGameMode() == GameMode.HUMAN_VS_HUMAN)) {

			int startingIndex = getSquareIndex(row, column);
			Component startingComponent = checkersPanel.getComponent(startingIndex);
			startingComponent.setBackground(Color.CYAN);

			// Display the next positions.
			if (gameParameters.isShowNextMoves()) {
				showNextPositions(square);
			}
		}

		// Get the location of the panel containing the image panel, i.e.,
		// the square's panel. we adjust the location to which we move the
		// checker by this amount so the checker doesn't 'snap to' the cursor location.
		// Point parentLocation = component.getParent().getLocation();

		Point componentLocation = component.getLocation();
		xAdjustment = componentLocation.x - GuiConstants.CHECKER_SQUARE_PIXEL_SIZE * 2 / 3;
		yAdjustment = componentLocation.y - GuiConstants.CHECKER_SQUARE_PIXEL_SIZE * 2 / 3;
		checkerLabel.setLocation(event.getX() + xAdjustment, event.getY() + yAdjustment);

		// Evidently, this removes it from the default layer also.
		layeredPane.add(checkerLabel, JLayeredPane.DRAG_LAYER);
		layeredPane.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
	}

	//  Move the checker around.
	@Override
	public void mouseDragged(MouseEvent event) {
		removeKeyListener(undoRedoKeyListener);
		if (!mouseIsPressed || checkerLabel == null || startingPosition.isEmpty()) return;

		// The drag location should be within the bounds of the Checkers board.

		int x = event.getX() + xAdjustment;
		int xMax = layeredPane.getWidth() - checkerLabel.getWidth();
		x = Math.min(x, xMax);
		x = Math.max(x, 0);

		int y = event.getY() + yAdjustment;
		int yMax = layeredPane.getHeight() - checkerLabel.getHeight();
		y = Math.min(y, yMax);
		y = Math.max(y, 0);

		// Evidently this works for whatever layer contains the checker.
		// Also, the layout manager of its new home is evidently not the same as lower layers.
		checkerLabel.setLocation(x, y);
	}

	//  Drop the checker back onto the Checkers board.
	@Override
	public void mouseReleased(MouseEvent event) {
		layeredPane.setCursor(null);

		addKeyListener(undoRedoKeyListener);

		if (!mouseIsPressed || checkerLabel == null || startingPosition.isEmpty()) return;

		mouseIsPressed = false;

		int row = getSquareRow(event);
		int column = getSquareColumn(event);

		if (flipBoard) {
			row = (checkersBoard.getNumOfRows() + 2) - 1 - row;
			column = (checkersBoard.getNumOfColumns() + 2) - 1 - column;
		}

		endingPosition = checkersBoard.getPositionByRowCol(row - 1, column - 1);

		// Make sure the checker is no longer painted on the layered pane.
		checkerLabel.setVisible(false);
		layeredPane.remove(checkerLabel);

		// The drop location should be within the bounds of the Checkers board.
		int xMax = layeredPane.getWidth() - checkerLabel.getWidth();
		int x = Math.min(event.getX(), xMax);
		x = Math.max(x, 0);

		int yMax = layeredPane.getHeight() - checkerLabel.getHeight();
		int y = Math.min(event.getY(), yMax);
		y = Math.max(y, 0);

		int rowStart = checkersBoard.getRowFromPosition(startingPosition);
		int columnStart = checkersBoard.getColumnFromPosition(startingPosition);
		Square startingSquare = checkersBoard.getGameBoard()[rowStart][columnStart];

		hideNextPositions();

		if ((startingSquare.isWhite() && checkersBoard.whitePlays()
				&& (gameParameters.getHumanAllegiance().isWhite()
				|| gameParameters.getGameMode() == GameMode.HUMAN_VS_HUMAN)
				|| startingSquare.isBlack() && checkersBoard.blackPlays()
				&& (gameParameters.getHumanAllegiance().isBlack()
				|| gameParameters.getGameMode() == GameMode.HUMAN_VS_HUMAN))
				&& nextPositions.contains(endingPosition)) {
			Component component = checkersPanel.findComponentAt(x, y);
			Container parent;
			if (component instanceof JLabel) {
				// If there's a checker on the square already; remove it from the panel.
				parent = component.getParent();
				parent.remove(0);
			} else {
				parent = (Container) component;
			}
			Set<String> capturePositions = nextAndCapturePositions.get(endingPosition);

			Move move = new Move(startingPosition, endingPosition, capturePositions);
			makeDisplayMove(move);

			if (checkForGameOver()) {
				return;
			} else {
				setMoveText();
			}

			if (gameParameters.isEnableSounds()) {
				if (checkersBoard.isCapture()) {
					SoundUtils.playCaptureSound();
				} else {
					SoundUtils.playMoveSound();
				}
			}

			nextPositions.clear();

			parent.validate();

			if (undoItem != null) {
				undoItem.setEnabled(true);
				undoButton.setEnabled(true);
			}
			if (redoItem != null) {
				redoItem.setEnabled(false);
				redoButton.setEnabled(false);
			}

			if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI) {
				aiMove(ai);
			}
		} else {
			placeCheckerToPosition(startingPosition, startingSquare);
		}

		startingPosition = "";
		checkerLabel = null;
	}

	@Override
	public void mouseClicked(MouseEvent event) {
	}

	@Override
	public void mouseMoved(MouseEvent event) {
	}

	@Override
	public void mouseEntered(MouseEvent event) {
	}

	@Override
	public void mouseExited(MouseEvent event) {
	}

	public static void main(String[] args) {
		CheckersFrame dragAndDropFrame = new DragAndDropFrame();
		dragAndDropFrame.startNewGame();
	}

}
