package PaooGame;

import javax.sound.sampled.*;
import java.io.File;

public class AudioPlayer {

    private Clip clip;
    private FloatControl volumeControl;

    public void load(String path) {
        try {
            AudioInputStream audioIn = AudioSystem.getAudioInputStream(new File(path));

            clip = AudioSystem.getClip();
            clip.open(audioIn);

            // volume control (if supported)
            if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                volumeControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void stop() {
        if (clip != null && clip.isRunning()) {
            clip.stop();
        }
    }

    public void play(boolean loop) {
        if (clip == null) return;

        clip.setFramePosition(0);

        if (loop) {
            clip.loop(Clip.LOOP_CONTINUOUSLY);
        } else {
            clip.start();
        }
    }

    public void setVolume(float volume) {
        if (volumeControl == null) return;

        float min = volumeControl.getMinimum();
        float max = volumeControl.getMaximum();

        float dB = min + (max - min) * volume; // linear mapping

        volumeControl.setValue(dB);
    }
}