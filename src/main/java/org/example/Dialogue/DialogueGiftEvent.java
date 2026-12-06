package org.example.Dialogue;

import org.example.States.ReactionState;

import java.util.Map;

public record DialogueGiftEvent(String recipient, Map<ReactionState, String> reactionLines) {
    String lineFor(ReactionState reaction, String fallback) {
        return reactionLines == null ? fallback : reactionLines.getOrDefault(reaction, fallback);
    }
}
