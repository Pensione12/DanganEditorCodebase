package org.example.Map;

import org.example.utils.VideoPlayer;

public interface Cutsceneable extends Interactable {
    String video();

    @Override
    default boolean canBeInteracted() {
        String path = video();
        return path != null && !path.isBlank();
    }

    default void playCutscene(Runnable after) {
        var player = VideoPlayer.getInstance();
        if (canBeInteracted() && !player.isActive()) player.play(video(), after);
    }

    @Override
    default void interact(Interaction interaction) {
        playCutscene(null);
    }

    @Override
    default void interact(Interaction interaction, Runnable after) {
        playCutscene(after);
    }
}
