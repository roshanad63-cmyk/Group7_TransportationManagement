package controller;

import java.io.BufferedInputStream;
import java.net.URL;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

/** Plays the bundled notification ding. */
public final class NotificationSound {

    private NotificationSound() {
    }

    public static void play() {
        URL sound = NotificationSound.class.getResource("/images/ding.wav");
        if (sound == null) return;
        try (AudioInputStream audio = AudioSystem.getAudioInputStream(new BufferedInputStream(sound.openStream()));
             Clip clip = AudioSystem.getClip()) {
            clip.open(audio);
            clip.start();
        } catch (Exception e) {
            System.err.println("Could not play notification sound: " + e.getMessage());
        }
    }
}
