package org.example.Trial;

/**
 * Represents a piece of evidence collected during investigation using {@link org.example.Inventory.InventoryItem}
 * Evidence can later be used in trial minimodes
 */
public class Evidence {

    private final String id;
    private final String title;
    private final String description;
    private final boolean hidden;
    private final String image;

    /**
     * Constructor for Evidence
     *
     * @param id unique evidence identifier
     * @param title short evidence title
     * @param description detailed evidence description
     * @param hidden whether the evidence is initially hidden
     */
    public Evidence(String id, String title, String description, boolean hidden) {
        this(id, title, description, hidden, null);
    }

    public Evidence(String id, String title, String description, boolean hidden, String image) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.hidden = hidden;
        this.image = image;
    }

    public String getImage() { return image; }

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
