package com.chriskormaris.mycheckers.gui.util;

import com.chriskormaris.mycheckers.api.util.Utilities;
import lombok.experimental.UtilityClass;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.net.URL;

@UtilityClass
public class SoundUtils {

	private final String CHECKER_MOVE_SOUND = "checker_move.wav";
	private final String WIN_SOUND = "win.wav";

	public void playMoveSound() {
		playSound(CHECKER_MOVE_SOUND);
	}

	public void playWinSound() {
		playSound(WIN_SOUND);
	}

	private synchronized void playSound(final String path) {
		try {
			URL defaultSound = Utilities.class.getResource("/sounds/" + path);

			// File soundFile = new File(defaultSound.toURI());
			// System.out.println("soundFile: " + soundFile);    // check the URL!

			AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(defaultSound);
			Clip clip = AudioSystem.getClip();
			clip.open(audioInputStream);
			clip.start();
		} catch (Exception ex) {
			// ex.printStackTrace();
			System.err.println(ex.getMessage());
		}
	}

}
