package notification;

import domain.AssemblyArea;
import domain.SafetyStatus;
import java.util.ArrayList;
import java.util.List;

/**
 * GAP 7: Concrete Observable — now implements SafetyPublisher.
 * Callers reference SafetyPublisher (the interface), never this class directly.
 */
public class SafetySubject implements SafetyPublisher {
    private final List<SafetyObserver> observers = new ArrayList<>();

    @Override
    public void registerObserver(SafetyObserver o) {
        if (!observers.contains(o)) observers.add(o);
    }

    @Override
    public void removeObserver(SafetyObserver o) {
        observers.remove(o);
    }

    @Override
    public void updateSafety(AssemblyArea area, SafetyStatus newStatus) {
        area.setSafetyStatus(newStatus);
        for (SafetyObserver o : observers) {
            o.onSafetyChanged(area, newStatus);
        }
    }
}
