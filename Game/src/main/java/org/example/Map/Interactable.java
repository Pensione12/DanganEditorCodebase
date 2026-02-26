package org.example.Map;

import org.example.Map.Interaction;

public interface Interactable {
    boolean canBeInteracted();
    void interact(Interaction interaction);
}
