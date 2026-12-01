package org.example.Map;

import org.example.Dialogue.DialogueScene;
import org.example.States.GameStates;

public interface Investigatable extends Interactable {
    default DialogueScene introDialogue() {
        return null;
    }
    default void startInvestigation(Interaction interaction) {
        interaction.world().setCurrent_phaze(GameStates.INVESTIGATION);
    }
}
