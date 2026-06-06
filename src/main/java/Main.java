import domain.AssemblyArea;
import domain.CityMap;
import domain.Incident;
import domain.Resource;
import domain.SafetyStatus;
import domain.Severity;
import facade.DisasterManagementFacade;
import notification.LoggingObserver;
import notification.ReroutingObserver;
import notification.SafetyPublisher;
import notification.SafetySubject;
import reporting.IncidentReporter;
import reporting.IncidentService;
import routing.Router;
import routing.SafetyAwareRouting;
import routing.ShortestPathRouting;
import simulation.CityMapFactory;
import simulation.MapFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * Main.java — Demonstration Suite
 *
 * Each scenario is labeled with the design pattern it demonstrates.
 * The output is structured so that every printed block maps directly
 * to a pattern trigger, making the architecture visible at runtime.
 *
 * Patterns demonstrated:
 *   [FACTORY]   Factory Method  — CityMapFactory / MapFactory
 *   [FACADE]    Facade          — DisasterManagementFacade
 *   [STRATEGY]  Strategy        — ShortestPathRouting / SafetyAwareRouting
 *   [OBSERVER]  Observer        — SafetySubject / LoggingObserver / ReroutingObserver
 */
public class Main {

    // ── Banner helpers ─────────────────────────────────────────────────────────

    private static void banner(String scenarioNum, String pattern, String title) {
        System.out.println();
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.printf( "║  SCENARIO %-3s  [%s]%n", scenarioNum, pattern);
        System.out.printf( "║  %s%n", title);
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
    }

    private static void result(String label, boolean pass) {
        System.out.println(pass
                ? "  ✔  PASS — " + label
                : "  ✘  FAIL — " + label);
    }

    private static String route(List<AssemblyArea> r) {
        if (r.isEmpty()) return "(no route)";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < r.size(); i++) {
            if (i > 0) sb.append(" -> ");
            sb.append(r.get(i).getId());
        }
        return sb.toString();
    }

    // ── Main ───────────────────────────────────────────────────────────────────

    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║     POST-EARTHQUAKE DISASTER MANAGEMENT — ENGINE DEMO       ║");
        System.out.println("║     SEN3006 Design Pattern Project  •  Backend Engine       ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        System.out.println();
        System.out.println("  Architecture: Facade  ·  Strategy  ·  Observer  ·  Factory");
        System.out.println("  Each scenario below isolates one pattern's runtime behavior.");

        int passed = 0;
        int failed = 0;

        // ══════════════════════════════════════════════════════════════════════
        // SCENARIO 1 — [FACTORY METHOD]
        // CityMapFactory implements the abstract MapFactory interface.
        // The caller programs to MapFactory — it never knows which concrete
        // factory (e.g., TestMapFactory, ProductionMapFactory) is used.
        // ══════════════════════════════════════════════════════════════════════
        banner("1", "FACTORY METHOD", "Abstract map construction via MapFactory interface");

        MapFactory factory = new CityMapFactory();         // program to abstraction
        CityMap    map     = factory.buildMap();

        System.out.println("  [FACTORY] MapFactory.buildMap() called — concrete: CityMapFactory");
        System.out.println("  [FACTORY] Areas produced: " + map.getAreas().size());
        map.getAreas().forEach(a ->
            System.out.println("    • " + a.getId() + " — " + a.getName()
                    + "  capacity=" + a.getCapacity()
                    + "  status=" + a.getSafetyStatus()));
        System.out.println("  [FACTORY] Roads produced: " + map.getRoads().size());
        map.getRoads().forEach(r ->
            System.out.println("    • " + r.getId() + "  "
                    + r.getFrom().getId() + " <-> " + r.getTo().getId()
                    + "  dist=" + r.getDistance() + " km"));

        boolean s1 = !map.getAreas().isEmpty() && !map.getRoads().isEmpty();
        result("Factory produced a non-empty map", s1);
        if (s1) passed++; else failed++;

        // ══════════════════════════════════════════════════════════════════════
        // SCENARIO 2 — [FACADE]
        // DisasterManagementFacade is the single entry point for all subsystems.
        // A future REST controller or Android activity would call only this class.
        // Here we show that one facade.requestRoute() call silently coordinates
        // Router + RoutingStrategy + CityMap internally.
        // ══════════════════════════════════════════════════════════════════════
        banner("2", "FACADE", "Single entry point: facade.requestRoute() hides subsystem wiring");

        Router           router   = new Router(new ShortestPathRouting());
        SafetyPublisher  safety   = new SafetySubject();
        IncidentReporter reporter = new IncidentService();

        safety.registerObserver(new LoggingObserver());
        safety.registerObserver(new ReroutingObserver(router, map));

        List<AssemblyArea> areas     = new ArrayList<>(map.getAreas());
        AssemblyArea       sis       = map.getArea("SIS");
        AssemblyArea       kad       = map.getArea("KAD");
        AssemblyArea       usk       = map.getArea("USK");

        List<Resource> resources = new ArrayList<>();
        resources.add(new Resource("RES-001", "MedicalKit",  areas.get(0)));
        resources.add(new Resource("RES-002", "FoodSupply",  areas.get(1)));
        resources.add(new Resource("RES-003", "SearchTeam",  areas.get(2)));

        DisasterManagementFacade facade =
                new DisasterManagementFacade(map, router, safety, reporter, resources);

        System.out.println("  [FACADE]   Client calls: facade.requestRoute(SIS, KAD)");
        System.out.println("  [FACADE]   Internally delegates to: Router -> RoutingStrategy -> CityMap");
        System.out.println("  [STRATEGY] Active strategy: " + router.getStrategy().name());

        List<AssemblyArea> route2 = facade.requestRoute(sis, kad);
        System.out.println("  [FACADE]   Result route: " + route(route2));

        boolean s2 = !route2.isEmpty()
                && route2.get(0).getId().equals("SIS")
                && route2.get(route2.size() - 1).getId().equals("KAD");
        result("Facade routed SIS -> KAD successfully", s2);
        if (s2) passed++; else failed++;

        // ══════════════════════════════════════════════════════════════════════
        // SCENARIO 3 — [STRATEGY]
        // The Strategy pattern lets Router swap its routing algorithm at runtime.
        // Blocking road R3 (the direct SIS<->KAD road) forces a detour,
        // proving the algorithm is encapsulated and interchangeable.
        // ══════════════════════════════════════════════════════════════════════
        banner("3", "STRATEGY", "ShortestPath re-routes around a blocked road (R3 blocked)");

        System.out.println("  [STRATEGY] Strategy: " + router.getStrategy().name());
        System.out.println("  [STRATEGY] Blocking road R3 (direct SIS <-> KAD link)...");
        map.getRoads().stream()
                .filter(r -> r.getId().equals("R3"))
                .forEach(r -> r.setBlocked(true));

        List<AssemblyArea> route3 = facade.requestRoute(sis, kad);
        System.out.println("  [STRATEGY] Route after block: " + route(route3));

        boolean s3 = !route3.isEmpty() && route3.size() > 2;
        result("Detour found when direct road is blocked (path length > 2)", s3);
        if (s3) passed++; else failed++;
        map.getRoads().stream()
                .filter(r -> r.getId().equals("R3"))
                .forEach(r -> r.setBlocked(false));
        System.out.println("  [STRATEGY] Road R3 restored.");

        // ══════════════════════════════════════════════════════════════════════
        // SCENARIO 4 — [OBSERVER + STRATEGY]
        // When facade.updateAreaSafety() marks USK as UNSAFE, the SafetySubject
        // notifies all registered observers. The ReroutingObserver reacts by
        // calling router.setStrategy(new SafetyAwareRouting()) — zero coupling
        // between the safety subsystem and the routing subsystem.
        // ══════════════════════════════════════════════════════════════════════
        banner("4", "OBSERVER + STRATEGY", "Safety event auto-upgrades routing strategy");

        System.out.println("  [OBSERVER] Registered observers: LoggingObserver, ReroutingObserver");
        System.out.println("  [FACADE]   facade.updateAreaSafety(USK, UNSAFE) called...");
        System.out.println("             ↓  SafetySubject.notifyObservers() fires:");

        facade.updateAreaSafety(usk, SafetyStatus.UNSAFE);

        System.out.println("  [STRATEGY] Router strategy is now: " + router.getStrategy().name());

        boolean s4 = router.getStrategy() instanceof SafetyAwareRouting;
        result("ReroutingObserver switched Router to SafetyAwareRouting on UNSAFE event", s4);
        if (s4) passed++; else failed++;

        // ══════════════════════════════════════════════════════════════════════
        // SCENARIO 5 — [STRATEGY]
        // SafetyAwareRouting extends ShortestPathRouting but overrides usable()
        // to exclude roads touching UNSAFE areas. USK is still UNSAFE from
        // Scenario 4 — the route SIS->KAD must not pass through it.
        // ══════════════════════════════════════════════════════════════════════
        banner("5", "STRATEGY", "SafetyAwareRouting excludes UNSAFE area USK from route");

        System.out.println("  [STRATEGY] Active strategy: SafetyAwareRouting");
        System.out.println("  [STRATEGY] USK status: UNSAFE (set in Scenario 4)");
        System.out.println("  [STRATEGY] SafetyAwareRouting.usable(road) returns false for roads touching USK");

        List<AssemblyArea> route5 = facade.requestRoute(sis, kad);
        System.out.println("  [STRATEGY] Route: " + route(route5));
        boolean touchesUsk = route5.stream().anyMatch(a -> a.getId().equals("USK"));
        System.out.println("  [STRATEGY] Route contains USK: " + touchesUsk + "  (must be false)");

        boolean s5 = !route5.isEmpty() && !touchesUsk;
        result("SafetyAware route avoids UNSAFE USK", s5);
        if (s5) passed++; else failed++;

        // Reset for next scenarios
        facade.updateAreaSafety(usk, SafetyStatus.SAFE);
        router.setStrategy(new ShortestPathRouting());
        System.out.println("  [RESET]    USK restored to SAFE; strategy reset to ShortestPath.");

        // ══════════════════════════════════════════════════════════════════════
        // SCENARIO 6 — [FACADE]
        // IncidentService deduplicates incidents by (area + normalised type).
        // Reporting the same incident twice must accept the first and reject
        // the second — enforcing data integrity at the engine layer.
        // ══════════════════════════════════════════════════════════════════════
        banner("6", "FACADE", "Incident deduplication: same fingerprint rejected by IncidentService");

        Incident i1 = new Incident("I1", sis, "Aftershock", Severity.HIGH,   System.currentTimeMillis());
        Incident i2 = new Incident("I2", sis, "aftershock", Severity.MEDIUM, System.currentTimeMillis());

        System.out.println("  [FACADE]   Reporting I1: area=SIS type='Aftershock' severity=HIGH");
        boolean acc1 = facade.reportIncident(i1);
        System.out.println("             → accepted: " + acc1);

        System.out.println("  [FACADE]   Reporting I2: area=SIS type='aftershock' severity=MEDIUM");
        System.out.println("             (same fingerprint — case-insensitive match)");
        boolean acc2 = facade.reportIncident(i2);
        System.out.println("             → accepted: " + acc2 + "  (must be false)");
        System.out.println("  [FACADE]   Total accepted incidents: " + reporter.acceptedCount());

        boolean s6 = acc1 && !acc2 && reporter.acceptedCount() == 1;
        result("First incident accepted, duplicate rejected", s6);
        if (s6) passed++; else failed++;

        // ══════════════════════════════════════════════════════════════════════
        // SCENARIO 7 — [FACADE + STRATEGY]
        // Resource dispatch flows through the Facade: it checks capacity,
        // computes a route via the active Strategy, then updates both the
        // Resource and the target AssemblyArea's occupancy atomically.
        // ══════════════════════════════════════════════════════════════════════
        banner("7", "FACADE + STRATEGY", "Resource dispatch: route + capacity check in one facade call");

        Resource res = resources.get(0); // MedicalKit at SIS
        System.out.println("  [FACADE]   facade.dispatchResource(RES-001 MedicalKit, KAD)");
        System.out.println("  [STRATEGY] Using strategy: " + router.getStrategy().name());

        List<AssemblyArea> dispatchRoute = facade.dispatchResource(res, kad);

        System.out.println("  [FACADE]   Dispatch route: " + route(dispatchRoute));
        System.out.println("  [FACADE]   RES-001 location: " + res.getLocation().getId()
                + "  available: " + res.isAvailable());
        System.out.println("  [FACADE]   KAD occupancy: " + kad.getCurrentOccupancy()
                + " / " + kad.getCapacity());

        boolean s7 = !dispatchRoute.isEmpty()
                && res.getLocation().getId().equals("KAD")
                && !res.isAvailable()
                && kad.getCurrentOccupancy() == 1;
        result("MedicalKit dispatched to KAD; location, availability, occupancy all updated", s7);
        if (s7) passed++; else failed++;

        // ══════════════════════════════════════════════════════════════════════
        // SCENARIO 8 — [FACADE]
        // AssemblyArea.hasCapacity() is a hard gate inside the Facade.
        // Fill KAD to its limit, then attempt another dispatch — Facade must
        // return an empty route and leave the resource untouched.
        // ══════════════════════════════════════════════════════════════════════
        banner("8", "FACADE", "Capacity enforcement: dispatch to full area must be rejected");

        int fill = kad.getAvailableCapacity();
        kad.addOccupants(fill);
        System.out.println("  [FACADE]   Filled KAD to capacity: "
                + kad.getCurrentOccupancy() + "/" + kad.getCapacity());
        System.out.println("  [FACADE]   hasCapacity(): " + kad.hasCapacity() + "  (must be false)");

        Resource res2 = resources.get(1); // FoodSupply
        System.out.println("  [FACADE]   Attempting facade.dispatchResource(RES-002 FoodSupply, KAD)...");
        List<AssemblyArea> rejected = facade.dispatchResource(res2, kad);

        System.out.println("  [FACADE]   Returned route: " + route(rejected)
                + "  (must be empty)");

        boolean s8 = !kad.hasCapacity() && rejected.isEmpty();
        result("Dispatch to full KAD rejected; route list is empty", s8);
        if (s8) passed++; else failed++;

        // ══════════════════════════════════════════════════════════════════════
        // SUMMARY
        // ══════════════════════════════════════════════════════════════════════
        System.out.println();
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.printf( "║  RESULTS: %d/%d scenarios passed%-29s║%n",
                passed, passed + failed, "");
        System.out.println("╠══════════════════════════════════════════════════════════════╣");
        System.out.println("║  Patterns exercised:                                         ║");
        System.out.println("║    [FACTORY METHOD]  Scenario 1 — CityMapFactory             ║");
        System.out.println("║    [FACADE]          Scenarios 2, 6, 7, 8                    ║");
        System.out.println("║    [STRATEGY]        Scenarios 3, 5 — route algorithm swap   ║");
        System.out.println("║    [OBSERVER]        Scenario 4 — safety event propagation   ║");
        System.out.println("║    [OBSERVER+STRAT]  Scenario 4 — cross-pattern cascade      ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");

        if (failed > 0) {
            System.out.println("\n  " + failed + " scenario(s) FAILED — review output above.");
            System.exit(1);
        }
    }
}
