package gui2;

import java.awt.Color;

import javax.swing.JButton;

import gui.CheckersGUI;


public class CheckersButton extends JButton {

    /**
     *
     */
    private static final long serialVersionUID = -2648374001583797093L;

    static int N = 8;

    public CheckersButton(int i) {
        // super(7 - i / N + ", " + i % N);
        super();

        this.setOpaque(true);
        // this.setBorderPainted(false);

        if ((i / N + i % N) % 2 == 1) {
            this.setBackground(CheckersGUI.gameParameters.getBlackTileColor());
        } else {
            this.setBackground(CheckersGUI.gameParameters.getWhiteTileColor());
        }

    }


    public CheckersButton(int i, int j) {
        // super(i + ", " + j);
        super();

        this.setOpaque(true);
        // this.setBorderPainted(false);

        Color color = CheckersGUI.getColorByRowCol(i, j);
        this.setBackground(color);

    }

}
