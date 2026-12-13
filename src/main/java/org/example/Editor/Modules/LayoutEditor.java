package org.example.Editor.Modules;

import org.example.Editor.Commands.EditCommand;

/** Sections of GameAssets/HUD/layout.json, including the menu and minigame HUDs. */
public interface LayoutEditor extends EditorModule {
    EditCommand move(String section, String xKey, String yKey, double x, double y);
    EditCommand setNumber(String section, String key, double value);
    EditCommand setText(String section, String key, String value);
    EditCommand setAsset(String section, String key, String path);
    EditCommand resetProperty(String section, String key);
}
