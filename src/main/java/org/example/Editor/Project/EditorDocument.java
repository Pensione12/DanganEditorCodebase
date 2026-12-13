package org.example.Editor.Project;

import com.google.gson.JsonElement;
import org.example.Editor.Commands.EditHistory;

/** One working copy. A document keeps its own history when switching tabs. */
public record EditorDocument(ProjectFile file, JsonElement content, EditHistory history) {}
