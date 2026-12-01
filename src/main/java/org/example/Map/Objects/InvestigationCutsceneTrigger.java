package org.example.Map.Objects;

import org.example.Dialogue.DialogueScene;
import org.example.Map.Investigatable;

public class InvestigationCutsceneTrigger extends CutsceneTrigger implements Investigatable {
    private final DialogueScene dialogue;

    public InvestigationCutsceneTrigger(double width, double height, double x, double y, String video) {
        this(width, height, x, y, video, null);
    }

    public InvestigationCutsceneTrigger(double width, double height, double x, double y,
                                        String video, DialogueScene dialogue) {
        super(width, height, x, y, video);
        this.dialogue = dialogue;
    }

    @Override
    public DialogueScene introDialogue() {
        return dialogue;
    }
}