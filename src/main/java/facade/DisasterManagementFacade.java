package facade;

import domain.AssemblyArea;
import domain.CityMap;
import domain.Incident;
import domain.Resource;
import domain.SafetyStatus;
import notification.SafetyPublisher;
import reporting.IncidentReporter;
import routing.Router;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * GAP 4: Facade pattern.
 *
 * Single, simplified entry point over the four subsystems:
 *   - Routing (Router + RoutingStrategy)
 *   - Incident intake (IncidentReporter)
 *   - Safety management (SafetyPublisher + Observer chain)
 *   - Resource dispatch (Resource + CityMap)
 *
 * This makes the backend platform-agnostic: any future web or mobile
 * controller only needs to depend on this class, not on the subsystems directly.
 */
public class DisasterManagementFacade {

    private final CityMap          map;
    private final Router           router;
    private final SafetyPublisher  safetyPublisher;
    private final IncidentReporter incidentReporter;
    private final List<Resource>   resources;

    public DisasterManagementFacade(CityMap map,
                                    Router router,
                                    SafetyPublisher safetyPublisher,
                                    IncidentReporter incidentReporter,
                                    List<Resource> resources) {
        this.map              = map;
        this.router           = router;
        this.safetyPublisher  = safetyPublisher;
        this.incidentReporter = incidentReporter;
        this.resources        = new ArrayList<>(resources);
    }

    // ── Resource Dispatch ──────────────────────────────────────────────────────

    /**
     * GAP 1 + GAP 2: Dispatches a resource to a target area.
     *
     * - Uses the active RoutingStrategy to find a valid path (respects blocked roads).
     * - Enforces target capacity before committing the dispatch.
     *
     * @return the routed path taken, or an empty list if dispatch was rejected.
     */
    public List<AssemblyArea> dispatchResource(Resource resource, AssemblyArea target) {
        AssemblyArea origin = resource.getLocation();

        if (origin.equals(target)) {
            System.out.println("[FACADE] " + resource.getId() + " is already at " + target.getId() + ".");
            return Collections.singletonList(target);
        }

        // GAP 2: capacity gate
        if (!target.hasCapacity()) {
            System.out.println("[FACADE] " + target.getId()
                    + " is at full capacity (" + target.getCapacity() + ") — dispatch aborted.");
            return Collections.emptyList();
        }

        // GAP 1: route gate
        List<AssemblyArea> route = router.route(map, origin, target);
        if (route.isEmpty()) {
            System.out.println("[FACADE] No viable route " + origin.getId()
                    + " -> " + target.getId() + " — dispatch aborted.");
            return Collections.emptyList();
        }

        resource.setLocation(target);
        resource.setAvailable(false);
        target.addOccupants(1);

        System.out.println("[FACADE] Dispatched " + resource.getId()
                + " (" + resource.getType() + ") via: " + formatRoute(route));
        return route;
    }

    /** Releases a dispatched resource and decrements the area's occupancy. */
    public void releaseResource(Resource resource) {
        resource.getLocation().removeOccupants(1);
        resource.setAvailable(true);
        System.out.println("[FACADE] Released " + resource.getId()
                + " at " + resource.getLocation().getId());
    }

    // ── Incident Reporting ─────────────────────────────────────────────────────

    public boolean reportIncident(Incident incident) {
        return incidentReporter.report(incident);
    }

    // ── Routing ────────────────────────────────────────────────────────────────

    public List<AssemblyArea> requestRoute(AssemblyArea from, AssemblyArea to) {
        return router.route(map, from, to);
    }

    // ── Safety Management ──────────────────────────────────────────────────────

    public void updateAreaSafety(AssemblyArea area, SafetyStatus status) {
        safetyPublisher.updateSafety(area, status);
    }

    // ── Accessors ──────────────────────────────────────────────────────────────

    public CityMap           getMap()              { return map; }
    public Router            getRouter()           { return router; }
    public List<Resource>    getResources()        { return resources; }
    public IncidentReporter  getIncidentReporter() { return incidentReporter; }

    // ── Utility ────────────────────────────────────────────────────────────────

    private String formatRoute(List<AssemblyArea> route) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < route.size(); i++) {
            if (i > 0) sb.append(" -> ");
            sb.append(route.get(i).getId());
        }
        return sb.toString();
    }
}
