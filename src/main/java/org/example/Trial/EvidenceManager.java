package org.example.Trial;

import org.example.Map.GameMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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
        if (evidence == null) {
            return;
        }

        evidenceList.add(evidence);
    }

    /**
     * Finds evidence by its id
     *
     * @param id ID
     * @return matching evidence, or null if not found
     */
    public Evidence getEvidenceById(String id) {
        if (id == null) {
            return null;
        }

        for (Evidence evidence : evidenceList) {
            if (id.equals(evidence.getId())) {
                return evidence;
            }
        }

        return null;
    }

    public List<Evidence> getEvidenceList() {
        return evidenceList;
    }
}