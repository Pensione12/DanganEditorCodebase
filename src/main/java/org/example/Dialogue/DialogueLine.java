package org.example.Dialogue;

import org.example.States.DialogueType;

/**
 * Represents a dialogue line
 */
public class DialogueLine {

    @com.google.gson.annotations.SerializedName(value = "speaker", alternate = "speakerId")
    private final String speaker;
    private final String poseId;
    private final String text;
    private final DialogueType type;
    private String id;
    private String voiceId;
    private String effect;
    private String background;
    private String nextLineId;
    private DialogueChoiceEvent choice;

    public String getBackground() { return background; }
    public String getId() { return id; }
    public String getVoiceId() { return voiceId; }
    public String getEffect() { return effect; }
    public String getNextLineId() { return nextLineId; }
    public DialogueChoiceEvent getChoice() { return choice; }

    /**
     * Constuctor.
     * @param speaker Name of character speaking (needs to be pretty much precise) .
     * @param poseId Portrait ID from the character catalog.
     * @param text Text of dialogue.
     * @param type Colour of text depending on context of text.
     */
    public DialogueLine(String speaker, String poseId, String text, DialogueType type) {
        this.speaker = speaker;
        this.poseId = poseId;
        this.text = text;
        this.type = type;
    }

    public String getSpeaker() {
        return speaker;
    }

    public String getPoseId() {
        return poseId;
    }

    public String getText() {
        return text;
    }

    public DialogueType getType() {
        return type;
    }

}
