package notification;

import domain.AssemblyArea;
import domain.SafetyStatus;

public interface SafetyObserver {
    void onSafetyChanged(AssemblyArea area, SafetyStatus newStatus);
}