package com.chriskormaris.mycheckers.gui.util;

import com.chriskormaris.mycheckers.api.enumeration.AiType;
import com.chriskormaris.mycheckers.api.enumeration.Allegiance;
import com.chriskormaris.mycheckers.api.enumeration.GameMode;
import com.chriskormaris.mycheckers.api.util.Constants;
import com.chriskormaris.mycheckers.gui.enumeration.GuiStyle;
import com.chriskormaris.mycheckers.gui.enumeration.GuiType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.awt.*;

@Getter
@Setter
@AllArgsConstructor
public class GameParameters {

	private GuiType guiType;
	private GuiStyle guiStyle;

	private boolean enableSounds;

	private Allegiance humanPlayerAllegiance;

	private GameMode gameMode;

	private AiType ai1Type;
	private AiType ai2Type;

	private int ai1MaxDepth;
	private int ai2MaxDepth;

	private Color whiteSquareColor;

	private Color blackSquareColor;

	private int numOfCheckers;

	private int numOfRowsAndColumns;

	private boolean showNextMoves;

	private boolean enableTimeLimit;
	private int timeLimitSeconds;

	// Default constructor
	public GameParameters() {
		/* Default values */

		// Other values: GuiType.BUTTONS
		this.guiType = GuiType.DRAG_AND_DROP;

		// Other values: GuiStyle.SYSTEM, GuiStyle.NIMBUS
		this.guiStyle = GuiStyle.CROSS_PLATFORM;

		this.enableSounds = true;

		this.humanPlayerAllegiance = Allegiance.WHITE;

		// Other values: GameMode.HUMAN_VS_HUMAN, GameMode.AI_VS_AI
		this.gameMode = GameMode.HUMAN_VS_AI;

		// Other values: AiType.RANDOM_AI
		this.ai1Type = AiType.MINIMAX_AI;
		this.ai2Type = AiType.MINIMAX_AI;

		this.ai1MaxDepth = Constants.DEFAULT_MAX_DEPTH;
		this.ai2MaxDepth = Constants.DEFAULT_MAX_DEPTH;

		// Other values: GuiConstants.BRIGHT_PINK
		this.whiteSquareColor = Color.WHITE;

		/* Other values:
		 * GuiConstants.DARK_GREEN
		 * Color.BLACK
		 * Color.DARK_GRAY
		 * Color.GRAY */
		this.blackSquareColor = GuiConstants.BROWN;

		this.numOfCheckers = Constants.DEFAULT_NUM_OF_CHECKERS;

		this.numOfRowsAndColumns = Constants.DEFAULT_NUM_OF_ROWS_AND_COLUMNS;

		this.showNextMoves = true;

		this.enableTimeLimit = true;
		this.timeLimitSeconds = Constants.DEFAULT_TIME_LIMIT_SECONDS;
	}

	// Copy constructor
	public GameParameters(GameParameters otherGameParameters) {
		this.guiType = otherGameParameters.getGuiType();
		this.guiStyle = otherGameParameters.getGuiStyle();
		this.enableSounds = otherGameParameters.isEnableSounds();
		this.humanPlayerAllegiance = otherGameParameters.getHumanPlayerAllegiance();
		this.gameMode = otherGameParameters.getGameMode();
		this.ai1Type = otherGameParameters.getAi1Type();
		this.ai2Type = otherGameParameters.getAi2Type();
		this.ai1MaxDepth = otherGameParameters.getAi1MaxDepth();
		this.ai2MaxDepth = otherGameParameters.getAi2MaxDepth();
		this.whiteSquareColor = otherGameParameters.getWhiteSquareColor();
		this.blackSquareColor = otherGameParameters.getBlackSquareColor();
		this.numOfCheckers = otherGameParameters.getNumOfCheckers();
		this.numOfRowsAndColumns = otherGameParameters.getNumOfRowsAndColumns();
		this.showNextMoves = otherGameParameters.isShowNextMoves();
		this.enableTimeLimit = otherGameParameters.isEnableTimeLimit();
		this.timeLimitSeconds = otherGameParameters.getTimeLimitSeconds();
	}

}
