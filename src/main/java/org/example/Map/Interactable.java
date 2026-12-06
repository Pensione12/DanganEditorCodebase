package org.example.Map;

/**
 * Implementing this interface implies that object has some kind of interaction behind it
 * Interactable objects define whether interaction is currently possible
 * and what happens when the interaction is triggered
 * The implementation for exact interaction logic is behind class which implements it
 */
public interface Interactable {

    /**
     * Determines if object is currently able to be Interacted with
     * @return true if interaction is possible
     */
    boolean canBeInteracted();

    /**
     * Handles interaction with the object
     *
     * @param interaction typeof Interaction
     * interaction connects player and model and allows us to call interact methods
     */
    void interact(Interaction interaction);

    default void interact(Interaction interaction, Runnable after) {
        interact(interaction);
        after.run();
    }

    double getX();
    double getY();

}
