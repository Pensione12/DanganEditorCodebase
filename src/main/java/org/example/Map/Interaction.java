package org.example.Map;

import org.example.Dialogue.DialogueScene;
import org.example.Map.Characters.NPC;
import org.example.Map.Characters.Player;
import org.example.States.GameStates;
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
        if (obj == null || !world.isInteractionAvailable(obj)) return;

        if (obj instanceof NPC npc
                && world.getFreeTimeManager().tryStartMeeting(npc.getName())) {
            return;
        }

        var daytime = world.getDaytimeEvents();
        var event = daytime.eventFor(obj);
        if (obj instanceof Investigatable investigation) {
            Runnable start = () -> investigation.startInvestigation(this);
            Cutsceneable cutscene = obj instanceof Cutsceneable withVideo ? withVideo : null;
            Runnable after = cutscene == null ? start : () -> cutscene.playCutscene(start);
            playDialogue(investigation.introDialogue(), after, cutscene != null);
        } else if (event == null) {
            obj.interact(this);
        } else if (daytime.isActive(obj)) {
            obj.interact(this, () -> {
                if (world.getCurrent_phaze() == GameStates.DAILYLIFE) daytime.complete(obj, event);
            });
        }
    }

    public void playDialogue(DialogueScene scene, Runnable after) {
        playDialogue(scene, after, false);
    }

    private void playDialogue(DialogueScene scene, Runnable after, boolean pauseMusic) {
        if (scene == null) after.run();
        else world.getDialogueManager().startDialogue(scene, after, pauseMusic);
    }
}
