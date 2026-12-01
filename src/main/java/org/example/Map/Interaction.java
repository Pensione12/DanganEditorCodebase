package org.example.Map;

import org.example.Map.Characters.Player;
import org.example.World.GameWorld;

/**
 * Represents the context of a player interaction.
 * Interaction objects carry both the player and the world so interactable
 * objects can modify world stats
 */
public record Interaction(Player player, GameWorld world){

    /**
     * Executes interaction with the given object.
     * If the object is null, nothing happens. Otherwise the object receives this
     * interaction context and decides how to react.
     *
     * @param obj object the player is trying to interact with
     */
    public void doInteraction(Interactable obj) {
        if(obj == null) {
            return;
        }
        if (obj instanceof Investigatable investigation) {
            Runnable start = () -> investigation.startInvestigation(this);
            Cutsceneable cutscene = obj instanceof Cutsceneable withVideo ? withVideo : null;
            Runnable after = cutscene == null ? start : () -> cutscene.playCutscene(start);
            if (!world.getDialogueManager().startDialogue(investigation.introDialogue(), after, cutscene != null)) {
                after.run();
            }
        } else {
            obj.interact(this);
        }
    }
}
