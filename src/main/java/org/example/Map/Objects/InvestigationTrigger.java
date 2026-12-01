package org.example.Map.Objects;

import org.example.Dialogue.DialogueScene;
import org.example.Map.Interaction;
import org.example.Map.Investigatable;

public class InvestigationTrigger extends GameMapObject implements Investigatable {
    private final DialogueScene dialogue;

    public InvestigationTrigger(double width, double height, double x, double y) {
        this(width, height, x, y, null);
    }

    public InvestigationTrigger(double width, double height, double x, double y, DialogueScene dialogue) {
        super(width, height, x, y);
        this.dialogue = dialogue;
    }

    @Override
    public DialogueScene introDialogue() {
        return dialogue;
    }

    @Override
    public boolean canBeInteracted() {
        return true;
    }

    @Override
    public void interact(Interaction interaction) {
        startInvestigation(interaction);
    }
}
