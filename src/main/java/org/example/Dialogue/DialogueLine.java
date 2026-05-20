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