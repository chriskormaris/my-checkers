package com.chriskormaris.mycheckers.gui.util;

import com.chriskormaris.mycheckers.api.checker.Checker;
import com.chriskormaris.mycheckers.api.checker.King;
import com.chriskormaris.mycheckers.api.checker.Piece;
import com.chriskormaris.mycheckers.api.enumeration.Allegiance;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

import javax.swing.*;
import javax.swing.text.MutableAttributeSet;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import java.awt.*;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class GuiUtils {

	public static ImageIcon prepareCheckerIcon(String imagePath, int size) {
		ImageIcon checkerIcon = new ImageIcon(ResourceLoader.load(imagePath));
		Image image = checkerIcon.getImage();  // transform it
		// scale it the smooth way
		Image newImg = image.getScaledInstance(size, size, java.awt.Image.SCALE_SMOOTH);
		checkerIcon = new ImageIcon(newImg);  // transform it back
		return checkerIcon;
	}

	public static String getImagePath(Checker checker) {
		String imagePath = "";

		if (checker.getAllegiance() == Allegiance.WHITE) {
			if (checker instanceof Piece) {
				imagePath = GuiConstants.WHITE_PIECE_IMG_PATH;
			} else if (checker instanceof King) {
				imagePath = GuiConstants.WHITE_KING_IMG_PATH;
			}
		} else if (checker.getAllegiance() == Allegiance.BLACK) {
			if (checker instanceof Piece) {
				imagePath = GuiConstants.BLACK_PIECE_IMG_PATH;
			} else if (checker instanceof King) {
				imagePath = GuiConstants.BLACK_KING_IMG_PATH;
			}
		}

		return imagePath;
	}

	public static void centerTextPaneAndMakeBold(JTextPane textPane) {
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

}
