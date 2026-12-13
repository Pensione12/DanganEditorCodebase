package org.example.Editor.Commands;

/** One reversible change, for example an entire drag of a HUD element. */
public interface EditCommand {
    void execute();
    void undo();
}
