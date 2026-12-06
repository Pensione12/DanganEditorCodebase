package org.example.Map.Characters;

import org.example.Dialogue.DialogueScene;
import org.example.Map.Colideable;
import org.example.Map.Interactable;
import org.example.Map.Interaction;
import org.example.States.SpriteStates;

import java.util.List;
import java.util.Map;

public class NPC extends GameMapCharacter implements Interactable, Colideable {

    private final DialogueScene dialogueScene;
    private final List<String> requiredItemNames;
    private final DialogueScene missingItemDialogueScene;

    /**
     * Constructor for NPC
     * @param width character width
     * @param height character height
     * @param x characters position on x
     * @param y characters position on y
     * @param sprites dictionary containing image and its corresponding State
     * @param dialogueScene dialogue scene for npc
     * @param name npcs name
     */
    public NPC(int width, int height, double x, double y, Map<SpriteStates, String> sprites, DialogueScene dialogueScene, String name,
               List<String> requiredItemNames, DialogueScene missingItemDialogueScene) {
        super(width, height, x, y, sprites, name);
        this.dialogueScene = dialogueScene;
        this.requiredItemNames = requiredItemNames;
        this.missingItemDialogueScene = missingItemDialogueScene;
    }

    /**
     * NPC implements interface {@link Interactable}, so we can interact with it
     */
    @Override
    public boolean canBeInteracted() {
        return true;
    }

    /**
     * NPC implements interface {@link Interactable}, so it has interaction
     * Interaction with NPC starts dialogue
     *
     * @param interaction typeof Interaction
     * interaction connects player and model and allows us to call interact methods
     */
    @Override
    public void interact(Interaction interaction) {
        interact(interaction, () -> {});
    }

    @Override
    public void interact(Interaction interaction, Runnable after) {
        if (!requiredItemNames.isEmpty() && !hasAllRequiredItems(interaction)) {
            if (missingItemDialogueScene != null) {
                interaction.world().getDialogueManager().startDialogue(missingItemDialogueScene);
                for(String name : requiredItemNames) {
                    interaction.player().removeItemByName(name);
                }
            }
            return;
        }

        interaction.playDialogue(dialogueScene, after);
    }

    /**
     * NPC implements interface {@link Colideable}, so it can block movement,
     */
    @Override
    public boolean blocksMovement() {
        return true;
    }

    private boolean hasAllRequiredItems(Interaction interaction) {
        for (String itemName : requiredItemNames) {
            if (!interaction.player().hasItem(itemName)) {
                return false;
            }
        }

        return true;
    }
}
