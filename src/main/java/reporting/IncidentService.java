package reporting;

import domain.Incident;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * GAP 5: Implements IncidentReporter — callers depend on the interface, not this class.
 * Handles deduplication via fingerprint hashing.
 */
public class IncidentService implements IncidentReporter {
    private final Set<String>    seenFingerprints = new HashSet<>();
    private final List<Incident> accepted         = new ArrayList<>();

    @Override
    public boolean report(Incident incident) {
        if (incident == null) {
            System.out.println("[INTAKE] Rejected: null report");
            return false;
        }
        String fp = incident.fingerprint();
        if (seenFingerprints.contains(fp)) {
            System.out.println("[DEDUP]  Duplicate ignored: " + incident);
            return false;
        }
        seenFingerprints.add(fp);
        accepted.add(incident);
        System.out.println("[INTAKE] Accepted: " + incident);
        return true;
    }

    @Override public List<Incident> getAccepted() { return accepted; }
    @Override public int acceptedCount()           { return accepted.size(); }
}
