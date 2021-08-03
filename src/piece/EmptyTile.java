package piece;

import java.util.*;

import checkers.CheckersBoard;
import enumeration.Allegiance;


public class EmptyTile extends CheckersPiece {
	
	public EmptyTile() {
		super(Allegiance.EMPTY);
	}
	
	@Override
	public CheckersPiece makeCopy() {
		return new EmptyTile();
	}
	
	@Override
	public Map<String, Set<String>> getNextAndCapturePositions(String position, CheckersBoard checkersBoard, boolean returnCovers) {
		return new HashMap<>();
	}

}
