package org.example.Dialogue;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a complete dialogue scene consisting of multiple {@link DialogueLine}
 */
public class DialogueScene {

    private String id;
    private String start;
    private String end;
    private List<DialogueLine> lines = new ArrayList<>();

    public DialogueScene() {
    }

    public DialogueScene(String id, String start, String end, List<DialogueLine> lines) {
        this.id = id;
        this.start = start;
        this.end = end;
        this.lines = lines;
    }

    public String getId() {
        return id;
    }

    public String getStart() {
        return start;
    }

    public String getEnd() {
        return end;
    }

    public List<DialogueLine> getLines() {
        return lines;
    }
}
