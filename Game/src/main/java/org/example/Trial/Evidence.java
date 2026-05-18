package org.example.Trial;

import org.example.Trial.TruthBullet;

/**
 * Represents a piece of evidence collected during investigation using {@link org.example.Map.Objects.Item}
 * Evidence can later be used in trial minimodes
 */
public class Evidence {

    private final String id;
    private final String title;
    private final String description;
    private final boolean hidden;

    /**
     * Constructor for Evidence
     *
     * @param id unique evidence identifier
     * @param title short evidence title
     * @param description detailed evidence description
     * @param hidden whether the evidence is initially hidden
     */
    public Evidence(String id, String title, String description, boolean hidden) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.hidden = hidden;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public boolean isHidden() {
        return hidden;
    }
}