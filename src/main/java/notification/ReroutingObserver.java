package notification;

import domain.AssemblyArea;
import domain.CityMap;
import domain.SafetyStatus;
import routing.Router;
import routing.SafetyAwareRouting;

public class ReroutingObserver implements SafetyObserver {
    private final Router router;
    private final CityMap map;

    public ReroutingObserver(Router router, CityMap map) {
        this.router = router;
        this.map = map;
    }

    @Override
    public void onSafetyChanged(AssemblyArea area, SafetyStatus newStatus) {
        if (newStatus == SafetyStatus.UNSAFE || newStatus == SafetyStatus.AT_RISK) {
            if (!(router.getStrategy() instanceof SafetyAwareRouting)) {
                router.setStrategy(new SafetyAwareRouting());
                System.out.println("[NOTIFY] " + area.getId() + " -> " + newStatus
                        + "; Router switched to SafetyAware strategy.");
            } else {
                System.out.println("[NOTIFY] " + area.getId() + " -> " + newStatus
                        + "; recomputing safe routes.");
            }
        }
    }
}