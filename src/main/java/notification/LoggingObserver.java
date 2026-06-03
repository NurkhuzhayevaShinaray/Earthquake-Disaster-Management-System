package notification;

import domain.AssemblyArea;
import domain.SafetyStatus;

public class LoggingObserver implements SafetyObserver {
    @Override
    public void onSafetyChanged(AssemblyArea area, SafetyStatus newStatus){
        System.out.println("Safety change: " + area.getName() + " (" + area.getId() + ") is now " + newStatus);
    }
}