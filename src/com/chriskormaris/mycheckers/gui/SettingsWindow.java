package com.chriskormaris.mycheckers.gui;


import com.chriskormaris.mycheckers.api.enumeration.AiType;
import com.chriskormaris.mycheckers.api.enumeration.Allegiance;
import com.chriskormaris.mycheckers.api.enumeration.GameMode;
import com.chriskormaris.mycheckers.api.util.Constants;
import com.chriskormaris.mycheckers.gui.enumeration.GuiStyle;
import com.chriskormaris.mycheckers.gui.util.GameParameters;
import com.chriskormaris.mycheckers.gui.util.GuiConstants;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;


public class SettingsWindow extends JFrame {

    public static int width = 450;
    public static int height = 525;

    private final JComboBox<String> gui_style_drop_down;
    private final JCheckBox enable_sounds_check_box;
    private final JComboBox<String> human_player_allegiance_drop_down;
    private final JComboBox<String> game_mode_drop_down;
    private final JComboBox<String> ai1_type_drop_down;
    private final JComboBox<String> ai2_type_drop_down;
    private final JComboBox<Integer> max_depth1_drop_down;
    private final JComboBox<Integer> max_depth2_drop_down;
    private final JComboBox<String> white_tile_color_drop_down;
    // private final JComboBox<Integer> num_of_rows_and_columns_drop_down;
    private final JComboBox<String> black_tile_color_drop_down;
    private final JComboBox<Integer> num_of_checkers_drop_down;

    private final JButton apply;
    private final JButton cancel;


    public SettingsWindow(Component parentComponent) {
        super("Settings");

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null);
        setSize(width, height);
        setLocationRelativeTo(parentComponent);
        setResizable(false);

        EventHandler handler = new EventHandler();

        GuiStyle selectedGuiStyle = CheckersGUI.gameParameters.getGuiStyle();
        boolean enableSounds = CheckersGUI.gameParameters.isEnableSounds();
        Allegiance humanPlayerAllegiance = CheckersGUI.gameParameters.getHumanPlayerAllegiance();
        GameMode selectedGameMode = CheckersGUI.gameParameters.getGameMode();
        AiType selectedAi1Mode = CheckersGUI.gameParameters.getAi1Type();
        AiType selectedAi2Mode = CheckersGUI.gameParameters.getAi2Type();
        int maxDepth1 = CheckersGUI.gameParameters.getAi1MaxDepth() - 1;
        int maxDepth2 = CheckersGUI.gameParameters.getAi2MaxDepth() - 1;
        Color selectedWhiteTileColor = CheckersGUI.gameParameters.getWhiteTileColor();
        Color selectedBlackTileColor = CheckersGUI.gameParameters.getBlackTileColor();
        int numOfCheckers = CheckersGUI.gameParameters.getNumOfCheckers();
        // int numOfRowsAndColumns = CheckersGUI.gameParameters.getNumOfRowsAndColumns();

        JLabel guiStyleLabel = new JLabel("GUI style");
        JLabel enableSoundsLabel = new JLabel("Sounds");
        JLabel humanPlayerAllegianceLabel = new JLabel("Human Player Allegiance");
        JLabel gameModeLabel = new JLabel("Game mode");
        JLabel ai1TypeLabel = new JLabel("AI 1 type");
        JLabel ai2TypeLabel = new JLabel("AI 2 type (AIvsAI)");
        JLabel maxDepth1Label = new JLabel("Minimax AI 1 depth");
        JLabel maxDepth2Label = new JLabel("Minimax AI 2 depth (AIvsAI)");
        JLabel whiteTileColorLabel = new JLabel("White tile color");
        JLabel blackTileColorLabel = new JLabel("Black tile color");
        JLabel numOfCheckersLabel = new JLabel("Number of checkers");
        // JLabel numOfRowsAndColumnsLabel = new JLabel("Number of rows & columns");

        add(guiStyleLabel);
        add(enableSoundsLabel);
        add(humanPlayerAllegianceLabel);
        add(gameModeLabel);
        add(ai1TypeLabel);
        add(ai2TypeLabel);
        add(maxDepth1Label);
        add(maxDepth2Label);
        add(whiteTileColorLabel);
        add(blackTileColorLabel);
        add(numOfCheckersLabel);
        // add(numOfRowsAndColumnsLabel);

        gui_style_drop_down = new JComboBox<>();
        gui_style_drop_down.addItem("Cross-platform style");
        gui_style_drop_down.addItem("Nimbus style");

        if (selectedGuiStyle == GuiStyle.CROSS_PLATFORM_STYLE) {
            gui_style_drop_down.setSelectedIndex(0);
        } else if (selectedGuiStyle == GuiStyle.NIMBUS_STYLE) {
            gui_style_drop_down.setSelectedIndex(1);
        }

        enable_sounds_check_box = new JCheckBox();
        enable_sounds_check_box.setSelected(enableSounds);

        human_player_allegiance_drop_down = new JComboBox<>();
        human_player_allegiance_drop_down.addItem("White");
        human_player_allegiance_drop_down.addItem("Black");

        if (humanPlayerAllegiance == Allegiance.WHITE) {
            human_player_allegiance_drop_down.setSelectedIndex(0);
        } else if (humanPlayerAllegiance == Allegiance.BLACK) {
            human_player_allegiance_drop_down.setSelectedIndex(1);
        }

        game_mode_drop_down = new JComboBox<>();
        game_mode_drop_down.addItem("Human Vs AI");
        game_mode_drop_down.addItem("Human Vs Human");
        game_mode_drop_down.addItem("AI Vs AI");

        if (selectedGameMode == GameMode.HUMAN_VS_AI) {
            game_mode_drop_down.setSelectedIndex(0);
        } else if (selectedGameMode == GameMode.HUMAN_VS_HUMAN) {
            game_mode_drop_down.setSelectedIndex(1);
        } else if (selectedGameMode == GameMode.AI_VS_AI) {
            game_mode_drop_down.setSelectedIndex(2);
        }

        ai1_type_drop_down = new JComboBox<>();
        ai1_type_drop_down.addItem("Minimax AI");
        ai1_type_drop_down.addItem("Random AI");

        if (selectedAi1Mode == AiType.MINIMAX_AI) {
            ai1_type_drop_down.setSelectedIndex(0);
        } else if (selectedAi1Mode == AiType.RANDOM_AI) {
            ai1_type_drop_down.setSelectedIndex(1);
        }

        ai2_type_drop_down = new JComboBox<>();
        ai2_type_drop_down.addItem("Minimax AI");
        ai2_type_drop_down.addItem("Random AI");

        if (selectedAi2Mode == AiType.MINIMAX_AI) {
            ai2_type_drop_down.setSelectedIndex(0);
        } else if (selectedAi2Mode == AiType.RANDOM_AI) {
            ai2_type_drop_down.setSelectedIndex(1);
        }

        max_depth1_drop_down = new JComboBox<>();
        max_depth1_drop_down.addItem(1);
        max_depth1_drop_down.addItem(2);
        max_depth1_drop_down.addItem(3);
        max_depth1_drop_down.addItem(4);
        max_depth1_drop_down.addItem(5);

        max_depth1_drop_down.setSelectedIndex(maxDepth1);

        max_depth2_drop_down = new JComboBox<>();
        max_depth2_drop_down.addItem(1);
        max_depth2_drop_down.addItem(2);
        max_depth2_drop_down.addItem(3);
        max_depth2_drop_down.addItem(4);
        max_depth2_drop_down.addItem(5);

        max_depth2_drop_down.setSelectedIndex(maxDepth2);

        white_tile_color_drop_down = new JComboBox<>();
        white_tile_color_drop_down.addItem("White");
        white_tile_color_drop_down.addItem("Pink");

        if (selectedWhiteTileColor == Color.WHITE) {
            white_tile_color_drop_down.setSelectedIndex(0);
        } else if (selectedWhiteTileColor == GuiConstants.BRIGHT_PINK) {
            white_tile_color_drop_down.setSelectedIndex(1);
        }

        black_tile_color_drop_down = new JComboBox<>();
        black_tile_color_drop_down.addItem("Brown");
        black_tile_color_drop_down.addItem("Dark Green");
        black_tile_color_drop_down.addItem("Black");
        black_tile_color_drop_down.addItem("Dark Gray");
        black_tile_color_drop_down.addItem("Gray");

        if (selectedBlackTileColor == GuiConstants.BROWN) {
            black_tile_color_drop_down.setSelectedIndex(0);
        } else if (selectedBlackTileColor == GuiConstants.DARK_GREEN) {
            black_tile_color_drop_down.setSelectedIndex(1);
        } else if (selectedBlackTileColor == Color.BLACK) {
            black_tile_color_drop_down.setSelectedIndex(2);
        } else if (selectedBlackTileColor == Color.DARK_GRAY) {
            black_tile_color_drop_down.setSelectedIndex(3);
        } else if (selectedBlackTileColor == Color.GRAY) {
            black_tile_color_drop_down.setSelectedIndex(4);
        }

        num_of_checkers_drop_down = new JComboBox<>();
        num_of_checkers_drop_down.addItem(8);
        num_of_checkers_drop_down.addItem(12);

        if (numOfCheckers == 8) {
            num_of_checkers_drop_down.setSelectedIndex(0);
        } else if (numOfCheckers == 12) {
            num_of_checkers_drop_down.setSelectedIndex(1);
        }
        // else if (numOfCheckers == 20) {
        //	num_of_checkers_drop_down.setSelectedIndex(2);
        // }
        // else if (numOfCheckers == 30) {
        //	num_of_checkers_drop_down.setSelectedIndex(3);
        // }

		/*
		num_of_rows_and_columns_drop_down = new JComboBox<>();
		num_of_rows_and_columns_drop_down.addItem(8);
		num_of_rows_and_columns_drop_down.addItem(12);

		if (numOfRowsAndColumns == 8) {
			num_of_rows_and_columns_drop_down.setSelectedIndex(0);
		} else if (numOfRowsAndColumns == 10) {
			num_of_rows_and_columns_drop_down.setSelectedIndex(1);
		} else if (numOfRowsAndColumns == 12) {
			num_of_rows_and_columns_drop_down.setSelectedIndex(2);
		}
		*/

        add(gui_style_drop_down);
        add(enable_sounds_check_box);
        add(human_player_allegiance_drop_down);
        add(game_mode_drop_down);
        add(ai1_type_drop_down);
        add(ai2_type_drop_down);
        add(max_depth1_drop_down);
        add(max_depth2_drop_down);
        add(white_tile_color_drop_down);
        add(black_tile_color_drop_down);
        add(num_of_checkers_drop_down);
        // add(num_of_rows_and_columns_drop_down);

        guiStyleLabel.setBounds(25, 25, 205, 25);
        enableSoundsLabel.setBounds(25, 60, 205, 25);
        humanPlayerAllegianceLabel.setBounds(25, 95, 205, 25);
        gameModeLabel.setBounds(25, 130, 205, 25);
        ai1TypeLabel.setBounds(25, 165, 205, 25);
        ai2TypeLabel.setBounds(25, 200, 205, 25);
        maxDepth1Label.setBounds(25, 235, 205, 25);
        maxDepth2Label.setBounds(25, 270, 205, 25);
        whiteTileColorLabel.setBounds(25, 305, 205, 25);
        blackTileColorLabel.setBounds(25, 340, 205, 25);
        numOfCheckersLabel.setBounds(25, 375, 205, 25);
        // numOfRowsAndColumnsLabel.setBounds(25, 405, 205, 25);

        gui_style_drop_down.setBounds(225, 25, 180, 25);
        enable_sounds_check_box.setBounds(225, 60, 180, 25);
        human_player_allegiance_drop_down.setBounds(225, 95, 180, 25);
        game_mode_drop_down.setBounds(225, 130, 180, 25);
        ai1_type_drop_down.setBounds(225, 165, 180, 25);
        ai2_type_drop_down.setBounds(225, 200, 180, 25);
        max_depth1_drop_down.setBounds(225, 235, 180, 25);
        max_depth2_drop_down.setBounds(225, 270, 180, 25);
        white_tile_color_drop_down.setBounds(225, 305, 180, 25);
        black_tile_color_drop_down.setBounds(225, 340, 180, 25);
        num_of_checkers_drop_down.setBounds(225, 375, 180, 25);
        // num_of_rows_and_columns_drop_down.setBounds(225, 405, 180, 25);

        apply = new JButton("Apply");
        cancel = new JButton("Cancel");
        add(apply);
        add(cancel);

        int distance = 10;
        apply.setBounds((width / 2) - 110 - (distance / 2), 435, 100, 30);
        apply.addActionListener(handler);
        cancel.setBounds((width / 2) - 10 + (distance / 2), 435, 100, 30);
        cancel.addActionListener(handler);
    }


    private class EventHandler implements ActionListener {

        @Override
        public void actionPerformed(ActionEvent ev) {

            if (ev.getSource() == cancel) {
                dispose();
            } else if (ev.getSource() == apply) {
                try {

                    GuiStyle guiStyle = GuiStyle.valueOf(gui_style_drop_down.getSelectedItem().toString().toUpperCase()
                            .replace("-", "_").replace(" ", "_"));
                    boolean enableSounds = enable_sounds_check_box.isSelected();
                    Allegiance humanPlayerAllegiance = Allegiance.valueOf(human_player_allegiance_drop_down
                            .getSelectedItem().toString().toUpperCase());
                    GameMode gameMode = GameMode.valueOf(game_mode_drop_down.getSelectedItem().toString().toUpperCase()
                            .replace(" ", "_"));
                    AiType ai1Type = AiType.valueOf(ai1_type_drop_down.getSelectedItem().toString().toUpperCase()
                            .replace(" ", "_"));
                    AiType ai2Type = AiType.valueOf(ai2_type_drop_down.getSelectedItem().toString().toUpperCase()
                            .replace(" ", "_"));
                    int maxDepth1 = (int) max_depth1_drop_down.getSelectedItem();
                    int maxDepth2 = (int) max_depth2_drop_down.getSelectedItem();
                    int whiteTileColorDropdownIndex = white_tile_color_drop_down.getSelectedIndex();
                    int blackTileColorDropdownIndex = black_tile_color_drop_down.getSelectedIndex();
                    int numOfCheckers = Integer.parseInt(num_of_checkers_drop_down.getSelectedItem().toString());
                    // int numOfRowsAndColumns = (int) num_of_rows_and_columns_drop_down.getValue();
                    // numOfRowsAndColumns = Math.max(numOfRowsAncColumns, 8);

                    Color whiteTileColor = null;
                    if (whiteTileColorDropdownIndex == 0) {
                        whiteTileColor = Color.WHITE;
                    } else if (whiteTileColorDropdownIndex == 1) {
                        whiteTileColor = GuiConstants.BRIGHT_PINK;
                    }

                    Color blackTileColor = null;
                    if (blackTileColorDropdownIndex == 0) {
                        blackTileColor = GuiConstants.BROWN;
                    } else if (blackTileColorDropdownIndex == 1) {
                        blackTileColor = GuiConstants.DARK_GREEN;
                    } else if (blackTileColorDropdownIndex == 2) {
                        blackTileColor = Color.BLACK;
                    } else if (blackTileColorDropdownIndex == 3) {
                        blackTileColor = Color.DARK_GRAY;
                    } else if (blackTileColorDropdownIndex == 4) {
                        blackTileColor = Color.GRAY;
                    }

                    // Change game parameters based on the settings.
                    CheckersGUI.newGameParameters = new GameParameters(
                            guiStyle,
                            enableSounds,
                            humanPlayerAllegiance,
                            gameMode,
                            ai1Type,
                            ai2Type,
                            maxDepth1,
                            maxDepth2,
                            whiteTileColor,
                            blackTileColor,
                            numOfCheckers,
                            Constants.DEFAULT_NUM_OF_ROWS_AND_COLUMNS
                    );

                    JOptionPane.showMessageDialog(
                            CheckersGUI.frame,
                            "Game settings have been changed.\n" +
                                    "The changes will be applied in the next new game.",
                            "",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                    dispose();
                } catch (Exception e) {
                    System.err.println("ERROR: " + e.getMessage());
                }

            }  // else if.

        }  // action performed.

    }  // inner class.

}  // class end.
