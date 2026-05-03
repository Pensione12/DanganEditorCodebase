package org.example.Trial;

import java.util.ArrayList;
import java.util.List;

/**
 * Manager of all {@link Evidence} found
 */
public class EvidenceManager {

    private final List<Evidence> evidenceList = new ArrayList<>();

    /**
     * Adds evidence
     *
     * @param evidence evidence for adding
     */
    public void addEvidence(Evidence evidence) {
    }

    /**
     * Finds evidence by its id
     *
     * @param id ID
     * @return matching evidence, or null if not found
     */
    public Evidence getEvidenceById(String id) {
    }

    public List<Evidence> getEvidenceList() {
        return evidenceList;
    }
}