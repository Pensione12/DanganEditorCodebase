package org.example.Dialogue;

import org.example.States.SpriteStates;

/**
 * Represents a dialogue line
 */
public class DialogueLine {

    private String speaker;
    private SpriteStates emotion;
    private String text;

    public DialogueLine(String speaker, SpriteStates emotion, String text) {
        this.speaker = speaker;
        this.emotion = emotion;
        this.text = text;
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
}