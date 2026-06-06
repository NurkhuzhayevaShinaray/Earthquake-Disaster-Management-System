package notification;

import domain.AssemblyArea;
import domain.SafetyStatus;

/**
 * GAP 7: DIP-compliant abstraction for the Observable side of the Observer pattern.
 * Callers depend on this interface, not the concrete SafetySubject.
 */
public interface SafetyPublisher {
    void registerObserver(SafetyObserver observer);
    void removeObserver(SafetyObserver observer);
    void updateSafety(AssemblyArea area, SafetyStatus newStatus);
}
