package org.example.Trial;
import org.example.Dialogue.DialogueScene;

public class Choice {

    private final String text;
    private final boolean correct;
    private DialogueScene wrong_dialogue;

    public Choice(String text, boolean correct) {
        this.text = text;
        this.correct = correct;
    }

    public Choice(String text, boolean correct, DialogueScene wrong_dialogue) {
        this.text = text;
        this.correct = correct;
        this.wrong_dialogue = wrong_dialogue;
    }

    public String getText() {
        return text;
    }

    public boolean isCorrect() {
        return correct;
    }

    public DialogueScene getWrong_dialogue() {
        return wrong_dialogue;
    }
}