package org.example.Dialogue;

import org.example.States.DialogueType;
import org.example.States.SpriteStates;

/**
 * Represents a dialogue line
 */
public class DialogueLine {

    private final String speaker;
    private final SpriteStates emotion;
    private final String text;
    private final DialogueType type;

    /**
     * Constuctor.
     * @param speaker Name of character speaking (needs to be pretty much precise) .
     * @param emotion Its sprite to use.
     * @param text Text of dialogue.
     * @param type Colour of text depending on context of text.
     */
    public DialogueLine(String speaker, SpriteStates emotion, String text, DialogueType type) {
        this.speaker = speaker;
        this.emotion = emotion;
        this.text = text;
        this.type = type;
    }

    public String getSpeaker() {
        return speaker;
    }

    public SpriteStates getEmotion() {
        return emotion;
    }

    public String getText() {
        return text;
    }

    public DialogueType getType() {
        return type;
    }

}