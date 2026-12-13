package org.example.Editor.Modules;

import org.example.Editor.Commands.EditCommand;
import org.example.States.TrialState;
import org.example.Trial.ClosingArgument;

import java.util.List;

/** Trial timeline. Referenced scenes and minigames open as separate documents. */
public interface TrialEditor extends EditorModule {
    EditCommand insertStep(int index, TrialState type);
    EditCommand removeStep(int index);
    EditCommand moveStep(int from, int to);
    EditCommand setStepPath(int index, String path);
    EditCommand setPanels(int index, List<ClosingArgument.Panel> panels);
    EditCommand setStepMusic(int index, String track);
}
