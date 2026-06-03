package routing;

import domain.Road;

public class SafetyAwareRouting extends ShortestPathRouting {

    @Override public String name() {
        return "SafetyAware"; }

    @Override
    protected boolean usable(Road road) {
        if (road.isBlocked())
            return false;
        return road.getFrom().isSafe() && road.getTo().isSafe();
    }
}