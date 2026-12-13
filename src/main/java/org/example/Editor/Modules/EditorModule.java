package org.example.Editor.Modules;

import org.example.Editor.Project.EditorDocument;

import java.util.List;

/** Module methods prepare changes. Only the document's history executes them. */
public interface EditorModule {
    EditorDocument document();
    List<String> validate();
}
