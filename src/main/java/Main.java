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

public class Main {

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("  POST-EARTHQUAKE SYSTEM — TEST SUITE  ");
        System.out.println("========================================\n");

        int passed = 0;
        int failed = 0;

        // ── Setup: Factory Method (GAP 3) ──────────────────────────────────────
        MapFactory    factory  = new CityMapFactory();       // program to abstraction
        CityMap       map      = factory.buildMap();
        Router        router   = new Router(new ShortestPathRouting());
        SafetyPublisher safety = new SafetySubject();        // GAP 7: typed as interface
        IncidentReporter reporter = new IncidentService();   // GAP 5: typed as interface

        safety.registerObserver(new LoggingObserver());
        safety.registerObserver(new ReroutingObserver(router, map));

        List<AssemblyArea> areas = new ArrayList<>(map.getAreas());
        AssemblyArea sis = map.getArea("SIS");
        AssemblyArea kad = map.getArea("KAD");
        AssemblyArea usk = map.getArea("USK");

        List<Resource> resources = new ArrayList<>();
        resources.add(new Resource("RES-001", "MedicalKit", areas.get(0)));
        resources.add(new Resource("RES-002", "FoodSupply", areas.get(1)));
        resources.add(new Resource("RES-003", "SearchTeam", areas.get(2)));

        // ── Facade (GAP 4) ─────────────────────────────────────────────────────
        DisasterManagementFacade facade =
                new DisasterManagementFacade(map, router, safety, reporter, resources);

        // ── TEST 1: Shortest path routing ──────────────────────────────────────
        System.out.println("--- TEST 1: Shortest path SIS -> KAD ---");
        List<AssemblyArea> route1 = facade.requestRoute(sis, kad);
        boolean test1 = !route1.isEmpty()
                && route1.get(0).getId().equals("SIS")
                && route1.get(route1.size() - 1).getId().equals("KAD");
        System.out.println("Route: " + formatRoute(route1));
        System.out.println(test1 ? "PASS\n" : "FAIL\n");
        if (test1) passed++; else failed++;

        // ── TEST 2: Blocked road avoided (GAP 1 precondition) ─────────────────
        System.out.println("--- TEST 2: Block direct SIS<->KAD road, route must detour ---");
        map.getRoads().stream()
                .filter(r -> r.getId().equals("R3"))
                .forEach(r -> r.setBlocked(true));
        List<AssemblyArea> route2 = facade.requestRoute(sis, kad);
        boolean test2 = !route2.isEmpty() && route2.size() > 2;
        System.out.println("Route after block: " + formatRoute(route2));
        System.out.println(test2 ? "PASS\n" : "FAIL\n");
        if (test2) passed++; else failed++;
        map.getRoads().stream().filter(r -> r.getId().equals("R3")).forEach(r -> r.setBlocked(false));

        // ── TEST 3: Observer switches strategy on UNSAFE ───────────────────────
        System.out.println("--- TEST 3: Safety update on USK triggers strategy switch ---");
        facade.updateAreaSafety(usk, SafetyStatus.UNSAFE);
        boolean test3 = router.getStrategy() instanceof SafetyAwareRouting;
        System.out.println("Strategy is now: " + router.getStrategy().name());
        System.out.println(test3 ? "PASS\n" : "FAIL\n");
        if (test3) passed++; else failed++;

        // ── TEST 4: SafetyAware routing avoids UNSAFE area ─────────────────────
        System.out.println("--- TEST 4: SafetyAware route SIS -> KAD avoids UNSAFE USK ---");
        List<AssemblyArea> route4 = facade.requestRoute(sis, kad);
        boolean test4 = !route4.isEmpty()
                && route4.stream().noneMatch(a -> a.getId().equals("USK"));
        System.out.println("Route: " + formatRoute(route4));
        System.out.println(test4 ? "PASS\n" : "FAIL\n");
        if (test4) passed++; else failed++;
        // Reset for next tests
        facade.updateAreaSafety(usk, SafetyStatus.SAFE);
        router.setStrategy(new ShortestPathRouting());

        // ── TEST 5: Incident deduplication + Severity enum (GAP 6) ────────────
        System.out.println("--- TEST 5: Duplicate incident rejected; Severity enum used ---");
        Incident i1 = new Incident("I1", sis, "Aftershock", Severity.HIGH,   System.currentTimeMillis());
        Incident i2 = new Incident("I2", sis, "aftershock", Severity.MEDIUM, System.currentTimeMillis());
        boolean accepted1 = facade.reportIncident(i1);
        boolean accepted2 = facade.reportIncident(i2); // same fingerprint — must be rejected
        boolean test5 = accepted1 && !accepted2 && reporter.acceptedCount() == 1;
        System.out.println(test5 ? "PASS\n" : "FAIL\n");
        if (test5) passed++; else failed++;

        // ── TEST 6: Resource dispatch via routed path (GAP 1) ─────────────────
        System.out.println("--- TEST 6: Dispatch MedicalKit (SIS) -> KAD via routed path ---");
        Resource res       = resources.get(0); // MedicalKit at SIS
        List<AssemblyArea> dispatchRoute = facade.dispatchResource(res, kad);
        boolean test6 = !dispatchRoute.isEmpty()
                && res.getLocation().getId().equals("KAD")
                && !res.isAvailable()
                && kad.getCurrentOccupancy() == 1;
        System.out.println("[RESOURCE] " + res.getId() + " -> " + res.getLocation().getId()
                + " | available=" + res.isAvailable()
                + " | KAD occupancy=" + kad.getCurrentOccupancy() + "/" + kad.getCapacity());
        System.out.println(test6 ? "PASS\n" : "FAIL\n");
        if (test6) passed++; else failed++;

        // ── TEST 7: Capacity enforcement (GAP 2) ──────────────────────────────
        System.out.println("--- TEST 7: Fill KAD to capacity, then reject next dispatch ---");
        // Fill remaining slots
        int fill = kad.getAvailableCapacity();
        kad.addOccupants(fill);
        boolean atCap = !kad.hasCapacity();
        // Attempt to dispatch FoodSupply (at BES) to full KAD — must be rejected
        Resource res2 = resources.get(1); // FoodSupply at BES
        List<AssemblyArea> rejected = facade.dispatchResource(res2, kad);
        boolean test7 = atCap && rejected.isEmpty();
        System.out.println("KAD at capacity: " + atCap + " | Dispatch rejected: " + rejected.isEmpty());
        System.out.println(test7 ? "PASS\n" : "FAIL\n");
        if (test7) passed++; else failed++;

        // ── Summary ────────────────────────────────────────────────────────────
        System.out.println("========================================");
        System.out.println("  RESULTS: " + passed + " passed, " + failed + " failed");
        System.out.println("========================================");
    }

    private static String formatRoute(List<AssemblyArea> route) {
        if (route.isEmpty()) return "(no route)";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < route.size(); i++) {
            if (i > 0) sb.append(" -> ");
            sb.append(route.get(i).getId());
        }
        return sb.toString();
    }
}
