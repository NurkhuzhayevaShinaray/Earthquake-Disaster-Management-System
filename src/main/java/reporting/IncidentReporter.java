package reporting;

import domain.Incident;
import java.util.List;

/**
 * GAP 5: DIP-compliant abstraction for incident intake.
 * Callers depend on this interface, not the concrete IncidentService.
 */
public interface IncidentReporter {
    boolean report(Incident incident);
    List<Incident> getAccepted();
    int acceptedCount();
}
