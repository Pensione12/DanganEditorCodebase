package org.example.Editor.Modules;

import com.google.gson.JsonElement;
import org.example.Editor.Commands.EditCommand;

/** Items, character profiles, poses, preferences and music playlists. */
public interface CatalogEditor extends EditorModule {
    EditCommand put(String key, JsonElement entry);
    EditCommand remove(String key);
}
