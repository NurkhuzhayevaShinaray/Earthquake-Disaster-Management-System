package notification;

import domain.AssemblyArea;
import domain.SafetyStatus;
import java.util.ArrayList;
import java.util.List;

public class SafetySubject {
    private final List<SafetyObserver> observers = new ArrayList<>();

    public void registerObserver(SafetyObserver o) {
        if (!observers.contains(o)) observers.add(o); }
    public void removeObserver(SafetyObserver o) {
        observers.remove(o); }

    public void updateSafety(AssemblyArea area, SafetyStatus newStatus) {
        area.setSafetyStatus(newStatus);
        notifyObservers(area, newStatus);
    }

    protected void notifyObservers(AssemblyArea area, SafetyStatus newStatus) {
        for (SafetyObserver o : observers) {
            o.onSafetyChanged(area, newStatus);
        }
    }
}