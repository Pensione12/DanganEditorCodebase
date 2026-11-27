package org.example.World;

import javafx.scene.image.WritableImage;
import org.example.Dialogue.DialogueManager;
import org.example.Map.Characters.GameMapCharacter;
import org.example.Map.GameMap;
import org.example.Map.Characters.Player;
import org.example.Map.Interactable;
import org.example.States.Chapter;
import org.example.States.GameStates;
import org.example.Trial.EvidenceManager;
import org.example.Trial.TrialManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents the global game world state
 * Stores the player, all loaded maps, and the currently active map
 * It also make basic world operations such as changing maps and
 * retrieving interactable objects near the player
 */
public class GameWorld {
    private static final Logger LOG = LoggerFactory.getLogger(GameWorld.class);

    private final Map<String, GameMap> maps = new HashMap<>();
    private List<GameMapCharacter> characters = new ArrayList<>();

    protected GameMap currentMap;
    private final Player player;

    private GameStates current_phaze = GameStates.DAILYLIFE;

    private Map<String, WritableImage> backgrounds = new HashMap<>();

    private final DialogueManager dialogueManager = new DialogueManager();
    private final TrialManager trialManager = new TrialManager();
    private final EvidenceManager evidenceManager = new EvidenceManager();
    private final StoryManager storyManager = new StoryManager();


    private boolean inventoryOpen = false;

    /**
     * Constructor for GameWorld
     *
     * @param player player instance used in the world
     */
    public GameWorld(Player player) {
        this.player = player;
    }

    /**
     * Registers a map inside the world.
     * Maps are stored by their id so they can later be used for map changes,
     * door transitions, and background lookup.
     *
     * @param map map to register
     */
    public void addMap(GameMap map) {
        if (map == null) {
            LOG.warn("WARNING: Trying to add non map object");
            return;
        }

        maps.put(map.getId(), map);
        LOG.warn("INFO: Map added successfully {}", map.getId());
    }

    public int getCurrent_day() {
        return storyManager.getDay();
    }

    public void setCurrent_day(int day) {
        storyManager.setStoryState(storyManager.getChapter(), day);
    }

    public void nextDay() {
        storyManager.nextDay();
    }

    public List<GameMapCharacter> getCharacters() {
        return characters;
    }

    /**
     * Adds a character to the world if it is not already registered.
     * Registered characters can be found by name and rendered on the current map.
     * Duplicates are ignored.
     *
     * @param character character to add to the world
     */
    public void addCharacter(GameMapCharacter character) {
        if(!characters.contains(character)) {
            characters.add(character);
        }
    }
    public Map<String, WritableImage> getBackgrounds() {
        return backgrounds;
    }

    public Chapter getCurrent_chapter() {
        return storyManager.getChapter();
    }

    public void setCurrent_chapter(Chapter chapter) {
        storyManager.setStoryState(chapter, storyManager.getDay());
    }
    public GameStates getCurrent_phaze() {
        if (trialManager.isActive()) return GameStates.TRIAL;
        if (dialogueManager.isActive()) return GameStates.DIALOGUE;
        return current_phaze;
    }

    public void setCurrent_phaze(GameStates current_phaze) {
        this.current_phaze = current_phaze;
    }

    public DialogueManager getDialogueManager() {
        return dialogueManager;
    }

    public Player getPlayer() {
        return this.player;
    }

    public String getCurrentMapID() {
        return currentMap.getId();
    }

    public Map<String, GameMap> getMaps() {
        return maps;
    }

    public GameMap getCurrentMap() {
        return this.currentMap;
    }

    public TrialManager getTrialManager() {
        return trialManager;
    }

    public EvidenceManager getEvidenceManager() {
        return evidenceManager;
    }

    /**
     * Sets the active map
     * If the map is not yet registered in the world its added automatically
     *
     * @param map map to become active
     */
    public void setCurrentMap(GameMap map) {
        if(!(maps.containsKey(map.getId()))) {
            this.addMap(map);
        }
        this.currentMap = map;

        LOG.info("INFO: Setting map to be {}", map.getId());
    }
    /**
     * Sets active map and moves player to (x,y)
     *
     * @param mapId ID of the destination map
     * @param x target player position on x
     * @param y target player position on y
     */
    public void changeMap(String mapId, double x, double y) {
        currentMap = maps.get(mapId);
        if(!maps.containsKey(mapId)) {
            LOG.error("ERROR: map not found {}", mapId);
        }

        GameMap nextMap = maps.get(mapId);

        LOG.info("Trying to change to: {}", mapId);
        LOG.warn("INFO: Available maps {}", maps.keySet());

        if (nextMap == null) {
            LOG.error("ERROR: map not found: {}", mapId);
            return;
        }

        player.setPosition(x, y);
        LOG.info("INFO: Changed map to {}", nextMap.getId());

    }

    /**
     * Finds the closest interactable object near the player
     *
     * @param x player position on X
     * @param y player position on Y
     * @return nearest interactable object in interaction range, if not found = null
     */
    public Interactable getInteractableAt(double x, double y) {
        return currentMap.getInteractable(x,y);
    }

    public GameMapCharacter getCharacterByName(String name) {
        if (name == null) {
            return null;
        }

        if(currentMap != null) {
            for (GameMapCharacter character : getCharacters()) {
                if (character.getName().equalsIgnoreCase(name)) {
                    return character;
                }
            }
        }

        if(player.getName().equalsIgnoreCase(name)) {
            return player;
        }

        return null;
    }

    public boolean isInventoryOpen() {
        return inventoryOpen;
    }

    /**
     * Opens or closes the inventory overlay.
     * Renderers use the inventory state to decide
     * whether the inventory HUD should draw it
     */
    public void toggleInventory() {
        inventoryOpen = !inventoryOpen;
    }

    public StoryManager getStoryManager() {
        return storyManager;
    }
}

