package simulation;

import domain.AssemblyArea;
import domain.CityMap;
import domain.Incident;
import domain.Resource;
import domain.Road;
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
import routing.ShortestPathRouting;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Interactive CLI front-end.
 * All business operations go through DisasterManagementFacade (GAP 4),
 * demonstrating that any future UI (web, mobile) can wire in the same way.
 */
public class ConsoleApp {
    private final CityMap                 map;
    private final Router                  router;
    private final DisasterManagementFacade facade;
    private final List<Resource>          resources;
    private final Scanner                 in;
    private int incidentCounter = 0;

    public ConsoleApp() {
        // GAP 3: Factory Method — program to MapFactory abstraction
        MapFactory      factory  = new CityMapFactory();
        this.map                 = factory.buildMap();
        this.router              = new Router(new ShortestPathRouting());
        this.resources           = new ArrayList<>();
        this.in                  = new Scanner(System.in);

        // GAP 7: typed as SafetyPublisher interface
        SafetyPublisher  safety   = new SafetySubject();
        // GAP 5: typed as IncidentReporter interface
        IncidentReporter incidents = new IncidentService();

        safety.registerObserver(new LoggingObserver());
        safety.registerObserver(new ReroutingObserver(router, map));

        // Seed initial resources
        List<AssemblyArea> areas = new ArrayList<>(map.getAreas());
        resources.add(new Resource("RES-001", "MedicalKit",  areas.get(0)));
        resources.add(new Resource("RES-002", "FoodSupply",  areas.get(1)));
        resources.add(new Resource("RES-003", "Tent",        areas.get(2)));
        resources.add(new Resource("RES-004", "SearchTeam",  areas.get(3)));
        resources.add(new Resource("RES-005", "WaterTanker", areas.get(4)));

        // GAP 4: Facade wraps all subsystems
        this.facade = new DisasterManagementFacade(map, router, safety, incidents, resources);
    }

    public void run() {
        System.out.println("Post-Earthquake Disaster Management:");
        boolean running = true;
        while (running) {
            printMenu();
            String choice = in.nextLine().trim();
            switch (choice) {
                case "1": reportIncident();   break;
                case "2": requestRoute();     break;
                case "3": changeSafety();     break;
                case "4": viewStatus();       break;
                case "5": manageResources();  break;
                case "0": running = false;    break;
                default:  System.out.println("Unknown option.");
            }
        }
        System.out.println("Goodbye.");
    }

    // ── Menu ───────────────────────────────────────────────────────────────────

    private void printMenu() {
        System.out.println();
        System.out.println("MAIN MENU:");
        System.out.println("1) Report an incident");
        System.out.println("2) Request a route");
        System.out.println("3) Mark area unsafe / block road");
        System.out.println("4) View map status");
        System.out.println("5) Manage resources");
        System.out.println("0) Exit");
        System.out.print("Choose an option: ");
    }

    // ── Actions ────────────────────────────────────────────────────────────────

    private void reportIncident() {
        AssemblyArea area = pickArea("Where did the incident happen?");
        if (area == null) return;

        System.out.print("Incident type: ");
        String type = in.nextLine().trim();
        if (type.isEmpty()) { System.out.println("Type cannot be empty. Cancelled."); return; }

        System.out.print("Severity (LOW / MEDIUM / HIGH / CRITICAL): ");
        Severity severity = Severity.from(in.nextLine().trim()); // GAP 6

        incidentCounter++;
        Incident incident = new Incident("I" + incidentCounter, area, type, severity, System.currentTimeMillis());
        facade.reportIncident(incident); // GAP 4+5
    }

    private void requestRoute() {
        AssemblyArea from = pickArea("Start area?");
        if (from == null) return;
        AssemblyArea to = pickArea("Destination area?");
        if (to == null) return;

        System.out.println("[ROUTE] Strategy: " + router.getStrategy().name());
        List<AssemblyArea> route = facade.requestRoute(from, to); // GAP 4
        if (route.isEmpty()) {
            System.out.println("[ROUTE] No route available.");
            return;
        }
        StringBuilder sb = new StringBuilder("[ROUTE] ");
        double total = 0;
        for (int i = 0; i < route.size(); i++) {
            sb.append(route.get(i).getId());
            if (i < route.size() - 1) {
                double hop = distanceBetween(route.get(i), route.get(i + 1));
                sb.append(" -(").append(hop).append("km)-> ");
                total += hop;
            }
        }
        System.out.println(sb);
        System.out.println("[ROUTE] Total distance: " + total + " km");
    }

    private void changeSafety() {
        System.out.println("  1) Change area safety status");
        System.out.println("  2) Block / unblock a road");
        System.out.print("Choose: ");
        String what = in.nextLine().trim();
        if (what.equals("1")) {
            AssemblyArea area = pickArea("Which area?");
            if (area == null) return;
            SafetyStatus status = pickStatus();
            if (status == null) return;
            facade.updateAreaSafety(area, status); // GAP 4+7
        } else if (what.equals("2")) {
            Road road = pickRoad();
            if (road == null) return;
            System.out.print("Block this road? (y/n): ");
            boolean blocked = in.nextLine().trim().toLowerCase().startsWith("y");
            road.setBlocked(blocked);
            System.out.println("[ROUTE] Road " + road.getId() + (blocked ? " BLOCKED." : " cleared."));
        } else {
            System.out.println("Cancelled.");
        }
    }

    private void viewStatus() {
        System.out.println("\nASSEMBLY AREAS");
        for (AssemblyArea a : map.getAreas()) {
            System.out.println("  " + a.getId() + " " + a.getName()
                    + " | capacity=" + a.getCapacity()
                    + " | occupancy=" + a.getCurrentOccupancy()  // GAP 2
                    + " | status=" + a.getSafetyStatus());
        }
        System.out.println("ROADS");
        for (Road r : map.getRoads()) {
            System.out.println("  " + r.getId() + " " + r.getFrom().getId()
                    + "<->" + r.getTo().getId()
                    + " | " + r.getDistance() + "km"
                    + (r.isBlocked() ? " | BLOCKED" : ""));
        }
        System.out.println("INCIDENTS (" + facade.getIncidentReporter().acceptedCount() + ")");
        for (Incident i : facade.getIncidentReporter().getAccepted()) {
            System.out.println("  " + i);
        }
        System.out.println("RESOURCES");
        for (Resource r : facade.getResources()) {
            System.out.println("  " + r + " | available=" + r.isAvailable());
        }
    }

    private void manageResources() {
        System.out.println("RESOURCE MANAGEMENT:");
        System.out.println("  1) View resources");
        System.out.println("  2) Dispatch resource to area");
        System.out.println("  3) Release resource");
        System.out.print("Choose: ");
        String choice = in.nextLine().trim();

        if (choice.equals("1")) {
            listResources();
        } else if (choice.equals("2")) {
            listResources();
            System.out.print("Select resource (0 to cancel): ");
            int ri = readInt();
            if (ri <= 0 || ri > resources.size()) { System.out.println("Cancelled."); return; }
            Resource res = resources.get(ri - 1);
            AssemblyArea target = pickArea("Dispatch to which area?");
            if (target == null) return;
            facade.dispatchResource(res, target); // GAP 1+2+4
        } else if (choice.equals("3")) {
            listResources();
            System.out.print("Select resource to release (0 to cancel): ");
            int ri = readInt();
            if (ri <= 0 || ri > resources.size()) { System.out.println("Cancelled."); return; }
            facade.releaseResource(resources.get(ri - 1)); // GAP 4
        } else {
            System.out.println("Cancelled.");
        }
    }

    // ── Helpers ────────────────────────────────────────────────────────────────

    private void listResources() {
        for (int i = 0; i < resources.size(); i++) {
            Resource r = resources.get(i);
            System.out.println("  " + (i + 1) + ") " + r + " | available=" + r.isAvailable());
        }
    }

    private double distanceBetween(AssemblyArea a, AssemblyArea b) {
        for (Road r : map.roadsFrom(a)) {
            if (b.equals(r.other(a))) return r.getDistance();
        }
        return 0;
    }

    private AssemblyArea pickArea(String prompt) {
        List<AssemblyArea> areas = new ArrayList<>(map.getAreas());
        System.out.println(prompt);
        for (int i = 0; i < areas.size(); i++) {
            AssemblyArea a = areas.get(i);
            System.out.println("  " + (i + 1) + ") " + a.getId()
                    + " - " + a.getName()
                    + " [" + a.getSafetyStatus() + "]"
                    + " occ=" + a.getCurrentOccupancy() + "/" + a.getCapacity());
        }
        System.out.print("Enter number (or 0 to cancel): ");
        int idx = readInt();
        if (idx <= 0 || idx > areas.size()) { System.out.println("Cancelled."); return null; }
        return areas.get(idx - 1);
    }

    private Road pickRoad() {
        List<Road> roads = map.getRoads();
        System.out.println("Which road?");
        for (int i = 0; i < roads.size(); i++) {
            Road r = roads.get(i);
            System.out.println("  " + (i + 1) + ") " + r.getId()
                    + " " + r.getFrom().getId() + "<->" + r.getTo().getId()
                    + (r.isBlocked() ? " [BLOCKED]" : ""));
        }
        System.out.print("Enter number (or 0 to cancel): ");
        int idx = readInt();
        if (idx <= 0 || idx > roads.size()) { System.out.println("Cancelled."); return null; }
        return roads.get(idx - 1);
    }

    private SafetyStatus pickStatus() {
        SafetyStatus[] values = SafetyStatus.values();
        System.out.println("New status?");
        for (int i = 0; i < values.length; i++) {
            System.out.println("  " + (i + 1) + ") " + values[i]);
        }
        System.out.print("Enter number (or 0 to cancel): ");
        int idx = readInt();
        if (idx <= 0 || idx > values.length) { System.out.println("Cancelled."); return null; }
        return values[idx - 1];
    }

    private int readInt() {
        try { return Integer.parseInt(in.nextLine().trim()); }
        catch (NumberFormatException e) { return -1; }
    }
}
