package org.example.UI.View.Renderers.HUD.Records;

import javafx.geometry.Point2D;
import org.example.Trial.SlashRebuttal;

public record RebuttalStrike(SlashRebuttal round, RebuttalPhrase phrase, int section, Point2D start, Point2D end,
                      SlashRebuttal.Strike result, long time) {}
