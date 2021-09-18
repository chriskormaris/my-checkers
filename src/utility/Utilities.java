package utility;

// import java.io.File;

import java.net.URL;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

import checker.Checker;
import checker.King;


public class Utilities {


    public static String getPositionByRowCol(int row, int column) {
        String columnString = (char) (column + 65) + "";

        // We add '0' which is equal to 48 in decimal,
        // so that we get the correct number.
        String rowString = (row + 1) + "";

        String position = columnString + rowString;

        return position;
    }

    // ALTERNATIVE
	/*
	public static String getPositionByRowCol(int row, int column) {
		return Constants.checkersPositions[row][column];
	}
	*/

    public static int getRowFromPosition(String position) {
        // example: A2, column = 0, row = 1
        int row = Integer.parseInt(position.substring(1)) - 1;
        return row;
    }


    public static int getColumnFromPosition(String position) {
        // example: B1, column = 1, row = 0
        int column = (int) position.charAt(0) - 65;
        return column;
    }


    public static Checker getCheckerFromPosition(Checker[][] gameBoard, String position) {
        int row = getRowFromPosition(position);
        int column = getColumnFromPosition(position);
        return gameBoard[row][column];
    }


    public static Checker[][] copyGameBoard(Checker[][] otherGameBoard) {
        int n1 = otherGameBoard.length;
        int n2 = otherGameBoard[0].length;

        Checker[][] newGameBoard = new Checker[n1][n2];
        for (int i = 0; i < n1; i++) {
            for (int j = 0; j < n2; j++) {
                newGameBoard[i][j] = otherGameBoard[i][j].makeCopy();
            }
        }
        return newGameBoard;
    }


    public static boolean checkEqualGameBoards(Checker[][] gameBoard, Checker[][] otherGameBoard) {
        int n1 = gameBoard.length;
        int n2 = gameBoard[0].length;

        for (int i = 0; i < n1; i++) {
            for (int j = 0; j < n2; j++) {
                if (!(gameBoard[i][j].getAllegiance() == otherGameBoard[i][j].getAllegiance()
                        && gameBoard[i][j].getCheckerChar() == otherGameBoard[i][j].getCheckerChar())) {
                    return false;
                }
            }
        }
        return true;
    }

    public static synchronized void playSound(final String path) {

        try {
            URL defaultSound = Utilities.class.getResource("/sounds/" + path);

            // File soundFile = new File(defaultSound.toURI());
            // System.out.println("soundFile: " + soundFile);  // check the URL!

            AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(defaultSound);
            Clip clip = AudioSystem.getClip();
            clip.open(audioInputStream);
            clip.start();
        } catch (Exception ex) {
            // ex.printStackTrace();
            System.err.println(ex.getMessage());
        }

    }


    public static double getCheckerValue(Checker checker) {
        double value = 0;
        if (checker instanceof checker.Piece) {
            value = Constants.PIECE_VALUE;
        } else if (checker instanceof King) {
            value = Constants.KING_VALUE;
        }
        return value;
    }


}
