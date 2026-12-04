package org.example.UI.View.Renderers.HUD.Records;

public record Box(double x, double y, double w, double h) {
    public boolean contains(double px, double py) {
        return px >= x && px < x + w && py >= y && py < y + h;
    }
}
