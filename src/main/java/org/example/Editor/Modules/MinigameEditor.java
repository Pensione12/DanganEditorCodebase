package org.example.Editor.Modules;

import com.google.gson.JsonObject;
import org.example.Editor.Commands.EditCommand;

/** Individual debate statements, rebuttal rounds or trial choices. */
public interface MinigameEditor extends EditorModule {
    EditCommand insertEntry(int index, JsonObject entry);
    EditCommand replaceEntry(int index, JsonObject entry);
    EditCommand moveEntry(int from, int to);
    EditCommand removeEntry(int index);
}
