package org.example.utils;

import javafx.scene.media.AudioClip;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

public final class SoundEffects {
    private static final Logger LOG = LoggerFactory.getLogger(SoundEffects.class);
    private final Map<String, AudioClip> clips = new HashMap<>();

    public void preload(String file) {
        if (clips.containsKey(file)) return;
        AudioClip clip = null;
        try {
            var url = SoundEffects.class.getResource("/Sounds/" + file);
            if (url == null) throw new IllegalArgumentException("File missing");
            clip = new AudioClip(url.toExternalForm());
        } catch (RuntimeException | LinkageError ex) {
            LOG.warn("Cannot load effect {}", file, ex);
        }
        clips.put(file, clip);
    }

    public void play(String file, double volume) {
        preload(file);
        var clip = clips.get(file);
        if (clip != null) clip.play(Math.clamp(volume, 0, 1));
    }

    public void stop() {
        for (var clip : clips.values()) if (clip != null) clip.stop();
    }

    public void preloadAll() {
        preload("shot.wav");
        preload("hit2.wav");
        preload("hit1.wav");
        preload("wronghit.wav");
        preload("bulletswitch.wav");
        preload("thatswrong.wav");
        preload("thatswrongsup.wav");
        preload("switching.wav");
        preload("textadvance.wav");
        preload("slice.wav");
        preload("finalslice.wav");
    }
}
