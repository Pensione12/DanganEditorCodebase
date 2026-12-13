package org.example.Editor.Project;

import java.nio.file.Path;

/** Path relative to the project's resource directory. A trial can reference several file types. */
public record ProjectFile(Path path, Type type) {
    public enum Type {
        UI_LAYOUT,
        STORY, TILED_MAP, DIALOGUE,
        TRIAL, DEBATE, REBUTTAL, TRIAL_CHOICE,
        ITEMS, PREFERENCES, REPORT_CARDS, POSES, PLAYLISTS
    }
}
