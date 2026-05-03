package org.example.Map.Characters;

import org.example.Dialogue.DialogueLoader;
import org.example.Dialogue.DialogueScene;
import org.example.Map.Colideable;
import org.example.Map.Interactable;
import org.example.Map.Interaction;
import org.example.States.SpriteStates;
import org.example.World.GameWorld;

import java.util.Map;

public class NPC extends GameMapCharacter implements Interactable, Colideable {

    /**
     * Constructor for NPC
     * @param width character width
     * @param height character height
     * @param x characters position on x
     * @param y characters position on y
     * @param sprites dictionary containing path for sprite and its corresponding State
     * @param dialoguePath path to dialogue for npc
     */
    private DialogueScene dialogueScene;

    public NPC(int width, int height, int x, int y, Map<SpriteStates, String> sprites, DialogueScene dialoguePath) {
        super(width, height, x, y, sprites);
        this.dialogueScene = DialogueLoader.load(dialoguePath.getId());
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
     *
     * Interaction with NPC starts dialogue
     *
     * @param interaction typeof Interaction
     * interaction connects player and model and allows us to call interact methods
     */
    @Override
    public void interact(Interaction interaction) {
        if (dialogueScene != null) {
            interaction.world().getDialogueManager().startDialogue(dialogueScene);
        }
    }

    /**
     * NPC implements interface {@link Colideable}, so it can block movement,
     */
    @Override
    public boolean blocksMovement() {
        return true;
    }
}
