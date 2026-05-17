package org.example.Dialogue;

import org.example.States.DialogueType;
import org.example.States.SpriteStates;

/**
 * Represents a dialogue line
 */
public class DialogueLine {

    private String speaker;
    private SpriteStates emotion;
    private String text;
    private DialogueType type;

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