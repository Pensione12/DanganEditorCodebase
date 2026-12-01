package org.example.utils;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import javafx.application.Platform;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.example.States.TrialState;
import org.example.States.GameStates;

import java.io.IOException;
import java.net.URL;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadLocalRandom;

/** Owns one looping playlist for the current game phase, on the JavaFX thread. */
public final class GameMusic {
    private static final Logger LOG = LoggerFactory.getLogger(GameMusic.class);
    private final Map<GameStates, List<String>> gamePlaylists = new EnumMap<>(GameStates.class);
    private final Map<TrialState, List<String>> trialPlaylists = new EnumMap<>(TrialState.class);
    private static final ExecutorService loader = Executors.newSingleThreadExecutor(
            Thread.ofPlatform().daemon().name("music-loader").factory());
    private static final GameMusic INSTANCE = new GameMusic();

    private List<String> menuTracks = List.of();
    private long generation;
    private MediaPlayer player;
    private boolean paused;
    private List<String> tracks = List.of();
    private final Map<List<String>, Integer> nextTrack = new HashMap<>();
    private String currentTrack;

    public static GameMusic getInstance() {
        return INSTANCE;
    }

    private GameMusic() {
        try (var reader = ResourceLoader.openReader("/Sounds/playlists.json")) {
            if (reader == null) return;
            var config = JsonParser.parseReader(reader).getAsJsonObject();
            var menu = config.getAsJsonArray("Menu");
            if (menu != null) menuTracks = menu.asList().stream().map(entry -> entry.getAsString()).toList();
            loadPlaylists(config.getAsJsonObject("GameStates"), GameStates.values(), gamePlaylists);
            loadPlaylists(config.getAsJsonObject("TrialState"), TrialState.values(), trialPlaylists);
        } catch (IOException | RuntimeException ex) {
            LOG.warn("Unable to load music playlists", ex);
        }
    }

    private static <E extends Enum<E>> void loadPlaylists(JsonObject section, E[] states, Map<E, List<String>> target) {
        if (section == null) return;
        for (E state : states) {
            var entries = section.getAsJsonArray(state.name());
            if (entries != null) target.put(state, entries.asList().stream()
                    .map(entry -> entry.getAsString()).toList());
        }
    }


    public void playMenu() {
        playPlaylist(menuTracks);
    }

    public void play(GameStates state, TrialState step) {
        play(state, step, null);
    }

    public void play(GameStates state, TrialState step, String music) {
        var next = gamePlaylists.getOrDefault(state, gamePlaylists.getOrDefault(GameStates.DAILYLIFE, List.of()));
        if (state == GameStates.TRIAL) {
            if (music != null && !music.isBlank()) {
                next = List.of(music.strip());
            } else {
                next = trialPlaylists.getOrDefault(step, next);
            }
        }
        playPlaylist(next);
    }

    private void playPlaylist(List<String> next) {
        if (tracks.equals(next)) return;
        generation++;
        release();
        tracks = next;
        setCurrentTrack(null);
        playTrack(0);
    }

    private void playTrack(int skipped) {
        if (skipped >= tracks.size()) return;
        int index = nextTrack.computeIfAbsent(tracks, list -> ThreadLocalRandom.current().nextInt(list.size()));
        String name = tracks.get(index);
        setCurrentTrack(name);
        nextTrack.put(tracks, (index + 1) % tracks.size());
        long request = generation;
        loader.execute(() -> {
            try {
                URL url = GameMusic.class.getResource("/Sounds/" + name);
                if (url == null) throw new IllegalArgumentException("File missing");
                MediaPlayer prepared = new MediaPlayer(new Media(url.toExternalForm()));
                Platform.runLater(() -> startPrepared(request, prepared, name, skipped));
            } catch (RuntimeException | LinkageError ex) {
                LOG.warn("Cannot load {}", name, ex);
                Platform.runLater(() -> {
                    if (generation == request) playTrack(skipped + 1);
                });
            }
        });
    }

    public String getCurrentTrack() {
        return currentTrack;
    }

    private void setCurrentTrack(String track) {
        currentTrack = track;
    }

    private void startPrepared(long request, MediaPlayer current, String name, int skipped) {
        if (generation != request) {
            current.dispose();
            return;
        }
        player = current;
        current.setVolume(.30);
        Runnable failed = () -> {
            if (player != current) return;
            LOG.warn("Cannot play music {} ({})", name, current.getMedia().getSource(), current.getError());
            release();
            playTrack(skipped + 1);
        };
        current.setOnError(failed);
        if (current.getError() != null) {
            failed.run();
            return;
        }
        if (tracks.size() == 1) current.setCycleCount(MediaPlayer.INDEFINITE);
        else current.setOnEndOfMedia(() -> {
            if (player != current) return;
            release();
            playTrack(0);
        });
        if (!paused) current.play();
    }

    public void setPaused(boolean paused) {
        if (this.paused == paused) return;
        this.paused = paused;
        if (player == null) return;

        if (paused) player.pause();
        else player.play();
    }

    private void release() {
        var old = player;
        player = null;
        if (old != null) old.dispose();
    }

    public void stop() {
        paused = false;
        generation++;
        tracks = List.of();
        nextTrack.clear();
        setCurrentTrack(null);
        release();
    }
}
