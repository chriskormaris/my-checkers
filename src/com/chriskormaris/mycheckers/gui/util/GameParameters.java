package com.chriskormaris.mycheckers.gui.util;

import com.chriskormaris.mycheckers.api.enumeration.AiType;
import com.chriskormaris.mycheckers.api.enumeration.Allegiance;
import com.chriskormaris.mycheckers.api.enumeration.GameMode;
import com.chriskormaris.mycheckers.api.util.Constants;
import com.chriskormaris.mycheckers.gui.enumeration.GuiStyle;

import java.awt.*;

public class GameParameters {

    private GuiStyle guiStyle;

    private boolean enableSounds;

    private Allegiance humanPlayerAllegiance;

    private GameMode gameMode;

    private AiType ai1Type;
    private AiType ai2Type;

    private int ai1MaxDepth;
    private int ai2MaxDepth;

    private Color whiteTileColor;

    private Color blackTileColor;

    private int numOfCheckers;

    private int numOfRowsAndColumns;

    // Default constructor
    public GameParameters() {
        /* Default values */
        this.guiStyle = GuiStyle.CROSS_PLATFORM_STYLE;
        // this.guiStyle = GuiStyle.NIMBUS_STYLE;

        this.enableSounds = true;

        this.humanPlayerAllegiance = Allegiance.WHITE;

        this.gameMode = GameMode.HUMAN_VS_AI;
        // this.gameMode = GameMode.HUMAN_VS_HUMAN;
        // this.gameMode = GameMode.AI_VS_AI;

        this.ai1Type = AiType.MINIMAX_AI;
        // this.ai1Type = AiType.RANDOM_AI;

        this.ai2Type = AiType.MINIMAX_AI;
        // this.ai2Type = AiType.RANDOM_AI;

        this.ai1MaxDepth = Constants.DEFAULT_MAX_DEPTH;
        this.ai2MaxDepth = Constants.DEFAULT_MAX_DEPTH;

        this.whiteTileColor = Color.WHITE;
        // this.whiteTileColor = Color.PINK;

        this.blackTileColor = GuiConstants.BROWN;
        // this.blackTileColor = GuiConstants.DARK_GREEN;
        // this.blackTileColor = Color.BLACK;
        // this.blackTileColor = Color.DARK_GRAY;
        // this.blackTileColor = Color.GRAY;

        this.numOfCheckers = Constants.DEFAULT_NUM_OF_CHECKERS;

        this.numOfRowsAndColumns = Constants.DEFAULT_NUM_OF_ROWS_AND_COLUMNS;
    }

    // Copy constructor
    public GameParameters(GameParameters otherGameParameters) {
        this.guiStyle = otherGameParameters.getGuiStyle();
        this.enableSounds = otherGameParameters.isEnableSounds();
        this.humanPlayerAllegiance = otherGameParameters.getHumanPlayerAllegiance();
        this.gameMode = otherGameParameters.getGameMode();
        this.ai1Type = otherGameParameters.getAi1Type();
        this.ai2Type = otherGameParameters.getAi2Type();
        this.ai1MaxDepth = otherGameParameters.getAi1MaxDepth();
        this.ai2MaxDepth = otherGameParameters.getAi2MaxDepth();
        this.whiteTileColor = otherGameParameters.getWhiteTileColor();
        this.blackTileColor = otherGameParameters.getBlackTileColor();
        this.numOfCheckers = otherGameParameters.getNumOfCheckers();
        this.numOfRowsAndColumns = otherGameParameters.getNumOfRowsAndColumns();
    }


    public GameParameters(
            GuiStyle guiStyle,
            boolean enableSounds,
            Allegiance humanPlayerAllegiance,
            GameMode gameMode,
            AiType ai1Type,
            AiType ai2Type,
            int maxDepth1,
            int maxDepth2,
            Color whiteTileColor,
            Color blackTileColor,
            int numOfCheckers,
            int numOfRows
    ) {
        this.guiStyle = guiStyle;
        this.enableSounds = enableSounds;
        this.humanPlayerAllegiance = humanPlayerAllegiance;
        this.gameMode = gameMode;
        this.ai1Type = ai1Type;
        this.ai2Type = ai2Type;
        this.ai1MaxDepth = maxDepth1;
        this.ai2MaxDepth = maxDepth2;
        this.whiteTileColor = whiteTileColor;
        this.blackTileColor = blackTileColor;
        this.numOfCheckers = numOfCheckers;
        this.numOfRowsAndColumns = numOfRows;
    }

    public GuiStyle getGuiStyle() {
        return guiStyle;
    }

    public void setGuiStyle(GuiStyle guiStyle) {
        this.guiStyle = guiStyle;
    }

    public boolean isEnableSounds() {
        return enableSounds;
    }

    public void setEnableSounds(boolean enableSounds) {
        this.enableSounds = enableSounds;
    }

    public Allegiance getHumanPlayerAllegiance() {
        return humanPlayerAllegiance;
    }

    public void setHumanPlayerAllegiance(Allegiance humanPlayerAllegiance) {
        this.humanPlayerAllegiance = humanPlayerAllegiance;
    }

    public GameMode getGameMode() {
        return gameMode;
    }

    public void setGameMode(GameMode gameMode) {
        this.gameMode = gameMode;
    }

    public AiType getAi1Type() {
        return ai1Type;
    }

    public void setAi1Type(AiType ai1Type) {
        this.ai1Type = ai1Type;
    }

    public AiType getAi2Type() {
        return ai2Type;
    }

    public void setAi2Type(AiType ai2Type) {
        this.ai2Type = ai1Type;
    }

    public int getAi1MaxDepth() {
        return ai1MaxDepth;
    }

    public void setAi1MaxDepth(int ai1MaxDepth) {
        this.ai1MaxDepth = ai1MaxDepth;
    }

    public int getAi2MaxDepth() {
        return ai2MaxDepth;
    }

    public void setAi2MaxDepth(int ai2MaxDepth) {
        this.ai2MaxDepth = ai2MaxDepth;
    }

    public Color getWhiteTileColor() {
        return whiteTileColor;
    }

    public void setWhiteTileColor(Color whiteTileColor) {
        this.whiteTileColor = whiteTileColor;
    }

    public Color getBlackTileColor() {
        return blackTileColor;
    }

    public void setBlackTileColor(Color blackTileColor) {
        this.blackTileColor = blackTileColor;
    }

    public int getNumOfCheckers() {
        return numOfCheckers;
    }

    public void setNumOfCheckers(int numOfCheckers) {
        this.numOfCheckers = numOfCheckers;
    }

    public int getNumOfRowsAndColumns() {
        return numOfRowsAndColumns;
    }

    public void setNumOfRowsAndColumns(int numOfRowsAndColumns) {
        this.numOfRowsAndColumns = numOfRowsAndColumns;
    }

}
