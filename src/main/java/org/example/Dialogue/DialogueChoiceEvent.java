package org.example.Dialogue;

import java.util.List;

public record DialogueChoiceEvent(List<Option> options) {
    public record Option(String text, String nextLineId, DialogueGiftEvent gift) {
        public Option(String text, String nextLineId) {
            this(text, nextLineId, null);
        }
    }
}
