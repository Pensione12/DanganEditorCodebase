package org.example.Editor.Commands;

public interface EditHistory {
    void execute(EditCommand command);
    void undo();
    void redo();

    boolean canUndo();
    boolean canRedo();
    boolean isModified();
    void markSaved();
}
