package org.example.Editor.Modules;

import org.example.Editor.Commands.EditCommand;

/** Tiled objects are identified by their numeric IDs, even when their names repeat. */
public interface MapEditor extends EditorModule {
    EditCommand moveObject(int objectId, double x, double y);
    EditCommand setDialogue(int objectId, String path);
    EditCommand setCutscene(int objectId, String path);
    EditCommand setEvent(int objectId, String eventId, String nextEventId);
}
