package reporting;

import domain.Incident;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class IncidentService {
    private final Set<String> seenFingerprints = new HashSet<>();
    private final List<Incident> accepted = new ArrayList<>();

    public boolean report(Incident incident) {
        if (incident == null) {
            System.out.println("[INTAKE]Rejected: null report");
            return false;
        }
        String fp = incident.fingerprint();
        if (seenFingerprints.contains(fp)) {
            System.out.println("[DEDUP]Duplicate ignored: " + incident);
            return false;
        }
        seenFingerprints.add(fp);
        accepted.add(incident);
        System.out.println("[INTAKE]Accepted: " + incident);
        return true;
    }

    public List<Incident> getAccepted() {
        return accepted; }
    public int acceptedCount() {
        return accepted.size(); }
}
