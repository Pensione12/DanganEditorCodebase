package org.example.Dialogue;

import org.example.States.DialogueType;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/** A bounded transcript of just the branch the player actually read. */
public final class Backlog {
    public static final int LIMIT = 200;
    private final ArrayDeque<Entry> entries = new ArrayDeque<>();

    public record Entry(String speaker, String text, String voiceId) {
        public Entry {
            speaker = speaker == null || speaker.isBlank() ? "???" : speaker.strip();
            text = text == null ? "" : text.strip();
            voiceId = voiceId == null ? "" : voiceId.strip();
        }

        static Entry from(DialogueLine line, String text) {
            String speaker = line.getSpeaker();
            if (line.getType() == DialogueType.NARRATION) speaker = "Narration";
            else if (line.getType() == DialogueType.THOUGHT || line.getType() == DialogueType.THOUGHTS)
                speaker = speaker == null || speaker.isBlank() ? "Thoughts" : speaker + " (thoughts)";
            else if (line.getType() == DialogueType.HELP) speaker = "Help";
            return new Entry(speaker, text, line.getVoiceId());
        }
    }

    void append(Entry entry) {
        if (entry == null || entry.text().isBlank()) return;
        if (entries.size() == LIMIT) entries.removeFirst();
        entries.addLast(entry);
    }

    public List<Entry> entries() { return List.copyOf(entries); }

    public void restore(List<Entry> history) {
        entries.clear();
        history.forEach(this::append);
    }

    List<Entry> withCurrent(DialogueLine line, String visible) {
        if (line == null || visible.isBlank()) return entries();
        var copy = new ArrayList<>(entries);
        if (copy.size() == LIMIT) copy.removeFirst();
        copy.add(Entry.from(line, visible));
        return List.copyOf(copy);
    }
}
