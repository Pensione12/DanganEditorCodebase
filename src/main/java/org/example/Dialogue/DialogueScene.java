package org.example.Dialogue;
import java.util.List;

/**
 * Represents a complete dialogue scene consisting of multiple {@link DialogueLine}
 */
public class DialogueScene {

    private final String id;
    private final List<DialogueLine> lines;

    /**
     * Handles dialogue scene behavior.
     * @param id textid, currently not using, but can extend it to better refering
     *           to dialogues.
     * @param lines list of {@link DialogueLine}.
     */
    public DialogueScene(String id, List<DialogueLine> lines) {
        this.id = id;
        this.lines = lines;
    }

    public String getId() {
        return id;
    }

    public List<DialogueLine> getLines() {
        return lines;
    }
}

