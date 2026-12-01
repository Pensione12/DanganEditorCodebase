package org.example.Map.Objects;

import org.example.Map.Cutsceneable;

public class CutsceneTrigger extends GameMapObject implements Cutsceneable {
    private final String video;

    public CutsceneTrigger(double width, double height, double x, double y, String video) {
        super(width, height, x, y);
        this.video = video;
    }

    @Override
    public String video() {
        return video;
    }
}
