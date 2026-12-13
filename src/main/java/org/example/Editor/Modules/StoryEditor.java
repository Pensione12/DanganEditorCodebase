package org.example.Editor.Modules;

import org.example.Editor.Commands.EditCommand;
import org.example.States.Chapter;
import org.example.States.GameStates;

import java.util.List;

/** Chapters, days and their links to maps, events and trials in story.json. */
public interface StoryEditor extends EditorModule {
    record Day(Chapter chapter, String name) {}

    EditCommand addDay(Day day);
    EditCommand setMaps(Day day, List<String> paths);
    EditCommand setPhase(Day day, GameStates phase);
    EditCommand setStartMap(Day day, String mapId);
    EditCommand setStartEvent(Day day, String eventId);
    EditCommand setFreeTime(Day day, List<String> characters);
    EditCommand setTrial(Chapter chapter, String path);
}
