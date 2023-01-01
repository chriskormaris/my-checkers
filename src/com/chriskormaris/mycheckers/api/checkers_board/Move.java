package com.chriskormaris.mycheckers.api.checkers_board;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/* A class describing a move in the board
 * Every produced child corresponds to a move,
 * and we need to keep the moves as well as the states.
 */
public class Move {

    private double value;

    // In this list we are going to keep 2 String objects.
    // The first one is starting position and
    // the second one is the ending position.
    private List<String> positions;

    private Set<String> capturePositions;

    public Move() {
        this.positions = new ArrayList<>();
        this.positions.add("A1");
        this.positions.add("A1");
        this.capturePositions = new HashSet<>();
        this.value = 0;
    }

    public Move(List<String> positions, Set<String> capturePositions) {
        this.positions = new ArrayList<>(positions);
        if (capturePositions != null) {
            this.capturePositions = new HashSet<>(capturePositions);
        } else {
            this.capturePositions = new HashSet<>();
        }
        this.value = 0;
    }

    public Move(String startingPosition, String endingPosition, Set<String> capturePositions) {
        this.positions = new ArrayList<>();
        this.positions.add(startingPosition);
        this.positions.add(endingPosition);
        if (capturePositions != null) {
            this.capturePositions = new HashSet<>(capturePositions);
        } else {
            this.capturePositions = new HashSet<>();
        }
        this.value = 0;
    }

    public Move(String startingPosition, String endingPosition, Set<String> capturePositions, double value) {
        this.positions = new ArrayList<>();
        this.positions.add(startingPosition);
        this.positions.add(endingPosition);
        if (capturePositions != null) {
            this.capturePositions = new HashSet<>(capturePositions);
        } else {
            this.capturePositions = new HashSet<>();
        }
        this.value = value;
    }

    public Move(int value) {
        this.positions = new ArrayList<>();
        this.positions.add("A1");
        this.positions.add("A1");
        this.capturePositions = new HashSet<>();
        this.value = value;
    }

    public Move(Move otherMove) {
        this.positions = new ArrayList<>(otherMove.positions);
        if (otherMove.capturePositions != null) {
            this.capturePositions = new HashSet<>(otherMove.capturePositions);
        } else {
            this.capturePositions = new HashSet<>();
        }
        this.value = otherMove.value;
    }

    public double getValue() {
        return value;
    }

    public void setValue(double value) {
        this.value = value;
    }

    public List<String> getPositions() {
        return positions;
    }

    public void setPositions(List<String> positions) {
        this.positions = positions;
    }

    public Set<String> getCapturePositions() {
        return capturePositions;
    }

    public void setCapturePositions(Set<String> capturePositions) {
        this.capturePositions = new HashSet<>(capturePositions);
    }

    @Override
    public String toString() {
        return "startingPosition: " + positions.get(0) + ", endingPosition: " + positions.get(1)
                + ", capturePositions: " + capturePositions + ", value: " + value;
    }

}
