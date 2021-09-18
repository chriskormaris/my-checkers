package checker;

import java.util.*;

import checker_board.CheckerBoard;
import enumeration.Allegiance;


public class EmptyTile extends Checker {

    public EmptyTile() {
        super(Allegiance.EMPTY);
    }

    @Override
    public Checker makeCopy() {
        return new EmptyTile();
    }

    @Override
    public Map<String, Set<String>> getNextAndCapturePositions(String position, CheckerBoard checkerBoard) {
        return new HashMap<>();
    }

}
