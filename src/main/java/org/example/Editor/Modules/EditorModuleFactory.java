package org.example.Editor.Modules;

import org.example.Editor.Project.EditorDocument;

/** Route by content type. Trial and Free Time dialogues use the ordinary dialogue editor. */
public abstract class EditorModuleFactory {
    public final EditorModule create(EditorDocument document) {
        return switch (document.file().type()) {
            case UI_LAYOUT -> layout(document);
            case STORY -> story(document);
            case TILED_MAP -> map(document);
            case DIALOGUE -> dialogue(document);
            case TRIAL -> trial(document);
            case DEBATE, REBUTTAL, TRIAL_CHOICE -> minigame(document);
            case ITEMS, PREFERENCES, REPORT_CARDS, POSES, PLAYLISTS -> catalog(document);
        };
    }

    protected abstract LayoutEditor layout(EditorDocument document);
    protected abstract StoryEditor story(EditorDocument document);
    protected abstract MapEditor map(EditorDocument document);
    protected abstract DialogueEditor dialogue(EditorDocument document);
    protected abstract TrialEditor trial(EditorDocument document);
    protected abstract MinigameEditor minigame(EditorDocument document);
    protected abstract CatalogEditor catalog(EditorDocument document);
}
