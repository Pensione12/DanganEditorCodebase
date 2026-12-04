package org.example.utils;

import javafx.application.Platform;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.media.Media;
import javafx.scene.media.MediaException;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.VideoTrack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/** Owns the video track. Call from the JavaFX thread. */
public final class VideoPlayer {
    private static final VideoPlayer INSTANCE = new VideoPlayer();
    private static final Logger LOG = LoggerFactory.getLogger(VideoPlayer.class);
    private static final double DEFAULT_BLACKOUT_SECONDS = 4.5;

    private final ScheduledExecutorService loader = Executors.newSingleThreadScheduledExecutor(
            Thread.ofPlatform().daemon().name("video-loader").factory());
    private final ReadOnlyObjectWrapper<MediaPlayer> player = new ReadOnlyObjectWrapper<>();
    private final ReadOnlyBooleanWrapper active = new ReadOnlyBooleanWrapper();
    private final ReadOnlyBooleanWrapper showingVideo = new ReadOnlyBooleanWrapper();
    private long earliestPlayback;
    private ScheduledFuture<?> startDelay;
    private volatile long generation;
    private Runnable onFinished;

    private VideoPlayer() {}

    public static VideoPlayer getInstance() {
        return INSTANCE;
    }

    public ReadOnlyObjectProperty<MediaPlayer> playerProperty() {
        return player.getReadOnlyProperty();
    }

    public ReadOnlyBooleanProperty activeProperty() {
        return active.getReadOnlyProperty();
    }

    public ReadOnlyBooleanProperty showingVideoProperty() {
        return showingVideo.getReadOnlyProperty();
    }

    public boolean isActive() {
        return active.get();
    }

    public void play(String path) {
        play(path, null);
    }

    public void play(String path, Runnable finished) {
        playAfter(path, DEFAULT_BLACKOUT_SECONDS, finished);
    }

    public void playImmediately(String path) {
        playAfter(path, 0);
    }

    public void playAfter(String path, double seconds) {
        playAfter(path, seconds, null);
    }

    /** Plays when the media is ready and the delay since this request has elapsed. */
    public void playAfter(String path, double seconds, Runnable finished) {
        double delayNanos = seconds * TimeUnit.SECONDS.toNanos(1);
        if (!Double.isFinite(delayNanos) || delayNanos < 0 || delayNanos >= Long.MAX_VALUE) {
            throw new IllegalArgumentException("Video delay must be non-negative and fit in nanoseconds");
        }

        stop();
        onFinished = finished;
        earliestPlayback = System.nanoTime() + Math.round(delayNanos);
        active.set(true);
        long request = generation;
        loader.execute(() -> prepare(path, request, true));
    }

    private void prepare(String path, long request, boolean canRetry) {
        if (request != generation) return;

        try {
            var url = ResourceLoader.find(path);
            if (url == null) throw new IOException("Missing video");
            var current = new MediaPlayer(new Media(url.toExternalForm()));
            if (request != generation) {
                current.dispose();
                return;
            }
            Platform.runLater(() -> startPrepared(path, request, current, canRetry));
        } catch (IOException | RuntimeException | LinkageError exception) {
            Platform.runLater(() -> {
                if (request != generation) return;
                if (canRetry && decoderRejected(exception)) {
                    retry(path, request);
                } else {
                    LOG.warn("Cannot open video {}", path, exception);
                    finish();
                }
            });
        }
    }

    private void startPrepared(String path, long request, MediaPlayer current, boolean canRetry) {
        if (request != generation) {
            loader.execute(current::dispose);
            return;
        }

        var media = current.getMedia();
        player.set(current);
        current.setOnEndOfMedia(() -> {
            if (player.get() == current) finish();
        });
        current.setOnPlaying(() -> {
            if (player.get() == current) showingVideo.set(true);
        });
        Runnable failed = () -> {
            if (player.get() != current) return;
            MediaException error = current.getError() != null ? current.getError() : media.getError();
            if (canRetry && !showingVideo.get() && decoderRejected(error)) {
                cancelStartDelay();
                player.set(null);
                loader.execute(current::dispose);
                retry(path, request);
            } else {
                LOG.warn("Cannot play video {} ({})", path, media.getSource(), error);
                finish();
            }
        };
        current.setOnError(failed);
        current.setOnHalted(failed);
        media.setOnError(failed);

        Runnable ready = () -> {
            if (player.get() != current) return;
            if (media.getTracks().stream().noneMatch(VideoTrack.class::isInstance)) {
                LOG.warn("No video track in {}", path);
                finish();
                return;
            }
            playAfterBlackout(current);
        };
        current.setOnReady(ready);
        if (current.getError() != null || media.getError() != null) failed.run();
        else if (current.getStatus() == MediaPlayer.Status.READY) ready.run();
    }

    private void playAfterBlackout(MediaPlayer current) {
        if (startDelay != null) return;

        long remaining = earliestPlayback - System.nanoTime();
        if (remaining <= 0) {
            current.play();
            return;
        }

        startDelay = loader.schedule(() -> Platform.runLater(() -> {
            if (player.get() != current) return;
            startDelay = null;
            current.play();
        }), remaining, TimeUnit.NANOSECONDS);
    }

    private void cancelStartDelay() {
        if (startDelay != null) {
            startDelay.cancel(false);
            startDelay = null;
        }
    }

    private void retry(String path, long request) {
        LOG.info("Retrying video {} after decoder startup failure", path);
        loader.schedule(() -> prepare(path, request, false), 150, TimeUnit.MILLISECONDS);
    }

    private static boolean decoderRejected(Throwable error) {
        return error instanceof MediaException mediaError
                && mediaError.getMessage() != null
                && mediaError.getMessage().contains("ERROR_MEDIA_INVALID");
    }

    public void finish() {
        var callback = onFinished;
        stop();
        if (callback != null) callback.run();
    }

    public void stop() {
        generation++;
        onFinished = null;
        cancelStartDelay();
        showingVideo.set(false);
        var current = player.get();
        player.set(null);
        active.set(false);
        if (current != null) {
            current.setMute(true);
            loader.execute(current::dispose);
        }
    }
}
