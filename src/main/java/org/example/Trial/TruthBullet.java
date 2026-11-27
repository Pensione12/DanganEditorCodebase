package org.example.Trial;

/**
 * Represents evidence used as a truth bullet during Nonstopdebate
 * A truth bullet is based on collected evidence but is used for nonstopdebate mechanics
 */
public class TruthBullet {

    private final Evidence evidence;

    public TruthBullet(Evidence evidence) {
        this.evidence = evidence;
    }

    public String getId() {
        return evidence == null ? null : evidence.getId();
    }

    public String getTitle() {
        return evidence == null ? "???" : evidence.getTitle();
    }

    public String getDescription() {
        return evidence == null ? "" : evidence.getDescription();
    }

    public String getImage() {
        return evidence == null ? null : evidence.getImage();
    }

    public String getEvidenceId() {
        return evidence == null ? null : evidence.getId();
    }
}
