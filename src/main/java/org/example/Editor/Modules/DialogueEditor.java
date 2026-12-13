package org.example.Editor.Modules;

import org.example.Dialogue.DialogueChoiceEvent;
import org.example.Editor.Commands.EditCommand;

/** Story, Free Time and trial scenes share the same dialogue format. Line IDs are optional. */
public interface DialogueEditor extends EditorModule {
    EditCommand insertLine(int index);
    EditCommand removeLine(int index);
    EditCommand moveLine(int from, int to);
    EditCommand setLineId(int line, String id);
    EditCommand setText(int line, String text);
    EditCommand setSpeaker(int line, String speaker, String poseId);
    EditCommand setNextLine(int line, String nextLineId);
    EditCommand setChoice(int line, DialogueChoiceEvent choice);
    EditCommand setBackground(int line, String path);
    EditCommand setEndVideo(String path);
}
