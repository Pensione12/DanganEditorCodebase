package org.example.World;

import javafx.scene.image.WritableImage;
import org.example.Dialogue.DialogueManager;
import org.example.Inventory.InventoryItem;
import org.example.Inventory.ItemType;
import org.example.Inventory.Preferences;
import org.example.Map.Characters.GameMapCharacter;
import org.example.Map.Characters.NPC;
import org.example.Map.GameMap;
import org.example.Map.Characters.Player;
import org.example.Map.Interactable;
import org.example.States.Chapter;
import org.example.States.GameStates;
import org.example.Trial.EvidenceManager;
import org.example.Trial.TrialManager;
import org.example.utils.InventoryItemsLoader;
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
    private static final Map<String, InventoryItem> ITEM_CATALOG = InventoryItemsLoader.load("/GameAssets/Items/items.json");

    private static final Preferences GIFT_PREFERENCES = Preferences.load();

    private final Map<String, GameMap> maps = new HashMap<>();
    private List<GameMapCharacter> characters = new ArrayList<>();

    protected GameMap currentMap;
    private final Player player;

    private GameStates current_phaze = GameStates.DAILYLIFE;

    private Map<String, WritableImage> backgrounds = new HashMap<>();

    private final DialogueManager dialogueManager;
    private final TrialManager trialManager = new TrialManager();
    private final EvidenceManager evidenceManager = new EvidenceManager();
    private final StoryManager storyManager = new StoryManager();
    private final FreeTimeManager freeTime = new FreeTimeManager(this);
    private final DaytimeEvents daytimeEvents = new DaytimeEvents();



    private boolean inventoryOpen = false;

    /**
     * Constructor for GameWorld
     *
     * @param player player instance used in the world
     */
    public GameWorld(Player player) {
        this.player = player;
        this.dialogueManager = new DialogueManager(this::giveItem);
    }

    public Preferences getPreferences() {
        return GIFT_PREFERENCES;
    }

    public List<InventoryItem> giftItems() {
        return player.getInventory().stream().filter(item -> item.type() == ItemType.GIFT).toList();
    }

    public boolean giveDialogueGift(InventoryItem item) {
        var gift = dialogueManager.pendingGift();
        if (gift == null || item == null || item.type() != ItemType.GIFT
                || !player.getInventory().remove(item)) return false;

        freeTime.rememberGift(gift.recipient(), item.id());
        dialogueManager.completeGift(getPreferences().reactionFor(gift.recipient(), item.id()));
        return true;
    }

    public InventoryItem findItem(String id) {
        return id == null ? null : ITEM_CATALOG.get(id);
    }

    public boolean giveItem(String id) {
        var item = findItem(id);
        if (item == null) {
            LOG.warn("Unknown item ID: {}", id);
            return false;
        }
        return player.addItem(item);
    }

    public void giveAllGifts() {
        ITEM_CATALOG.values().stream()
                .filter(item -> item.type() == ItemType.GIFT)
                .forEach(player::addItem);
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
        return getBasePhase();
    }

    public GameStates getBasePhase() {
        return current_phaze;
    }

    public void setCurrent_phaze(GameStates current_phaze) {
        this.current_phaze = current_phaze;
    }

    public DaytimeEvents getDaytimeEvents() {
        return daytimeEvents;
    }

    public FreeTimeManager getFreeTimeManager() {
        return freeTime;
    }

    public boolean isFreeTime() {
        return getCurrent_phaze() == GameStates.DAILYLIFE && daytimeEvents.activeId().isEmpty();
    }

    public boolean isInteractionAvailable(Interactable object) {
        return daytimeEvents.eventFor(object) == null
                || (getCurrent_phaze() == GameStates.DAILYLIFE && daytimeEvents.isActive(object))
                || (object instanceof NPC npc && freeTime.isAvailable(npc.getName()));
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
        GameMap nextMap = maps.get(mapId);
        if (nextMap == null) {
            LOG.error("Map not found: {}", mapId);
            return;
        }

        currentMap = nextMap;
        player.setPosition(x, y);
    }

    /**
     * Finds the closest interactable object near the player
     *
     * @param x player position on X
     * @param y player position on Y
     * @return nearest interactable object in interaction range, if not found = null
     */
    public Interactable getInteractableAt(double x, double y) {
        return currentMap.getInteractable(x, y, this::isInteractionAvailable);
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
