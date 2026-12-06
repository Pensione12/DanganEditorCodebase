package org.example.UI.View.Renderers.HUD.Records;

public record DialogueChoiceLayout(double x, double y, double width, double rowHeight,
                                   double pitch, int first, int count) {
    public Box row(int index) {
        return new Box(x, y + (index - first) * pitch, width, rowHeight);
    }
}
