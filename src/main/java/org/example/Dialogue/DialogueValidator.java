package org.example.Dialogue;

import java.util.ArrayList;
import java.util.List;

public final class DialogueValidator {
    private DialogueValidator() {}

    public static List<String> validate(DialogueScene scene) {
        if (scene == null) return List.of("Missing dialogue");
        var lines = scene.getLines();
        if (lines == null || lines.isEmpty()) return List.of("Dialogue has no lines");

        List<String> errors = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            var line = lines.get(i);
            String location = "Line " + (i + 1);
            if (line == null) {
                errors.add(location + " is null");
                continue;
            }

            if (line.getId() != null && !line.getId().isBlank()) location += " (" + line.getId() + ")";
            if (line.getNextLineId() != null) {
                validateTarget(errors, lines, location, line.getNextLineId());
            }
            var choice = line.getChoice();
            if (choice == null) continue;
            if (choice.options() == null || choice.options().isEmpty()) {
                errors.add(location + " has no choice options");
                continue;
            }
            for (int option = 0; option < choice.options().size(); option++) {
                validateOption(errors, lines, location + ", option " + (option + 1), choice.options().get(option));
            }
        }
        return List.copyOf(errors);
    }

    private static void validateOption(List<String> errors, List<DialogueLine> lines,
                                       String location, DialogueChoiceEvent.Option option) {
        if (option == null) {
            errors.add(location + " is null");
            return;
        }
        if (option.text() == null || option.text().isBlank()) errors.add(location + " has no text");
        validateTarget(errors, lines, location, option.nextLineId());

        var gift = option.gift();
        if (gift == null) return;
        if (gift.recipient() == null || gift.recipient().isBlank()) errors.add(location + " has no gift recipient");
        if (gift.reactionLines() == null) return;
        gift.reactionLines().forEach((reaction, target) -> {
            if (reaction == null) errors.add(location + " has an unknown gift reaction");
            else validateTarget(errors, lines, location + " (" + reaction + ")", target);
        });
    }

    private static void validateTarget(List<String> errors, List<DialogueLine> lines, String location, String id) {
        if (id == null || id.isBlank()) errors.add(location + " has no nextLineId");
        else if (findLine(lines, id) < 0) errors.add(location + " points to a missing or ambiguous line: " + id);
    }

    static int findLine(List<DialogueLine> lines, String id) {
        int match = -1;
        for (int i = 0; i < lines.size(); i++) {
            var line = lines.get(i);
            if (line == null || !id.equals(line.getId())) continue;
            if (match >= 0) return -1;
            match = i;
        }
        return match;
    }
}
