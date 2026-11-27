package org.example.States;

/**
 * Represents cur. phaze of trial
 */

public enum TrialState {
    DIALOGUE,
    @com.google.gson.annotations.SerializedName(value = "NONSTOP_DEBATE", alternate = "START_DEBATE")
    NONSTOP_DEBATE,
    REBUTTAL,
    CHOICE,
    CLOSING_ARGUMENT
}