package simulation;

import domain.AssemblyArea;
import domain.CityMap;
import domain.Incident;
import domain.Road;
import domain.SafetyStatus;
import notification.LoggingObserver;
import notification.ReroutingObserver;
import notification.SafetySubject;
import reporting.IncidentService;
import routing.Router;
import routing.ShortestPathRouting;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ConsoleApp {
    private final CityMap map;
    private final Router router;
    private final SafetySubject safety;
    private final IncidentService incidents;
    private final Scanner in;
    private int incidentCounter = 0;

    public ConsoleApp() {
        this.map = CityMapFactory.buildSampleCity();
        this.router = new Router(new ShortestPathRouting());
        this.safety = new SafetySubject();
        this.incidents = new IncidentService();
        this.in = new Scanner(System.in);

        safety.registerObserver(new LoggingObserver());
        safety.registerObserver(new ReroutingObserver(router, map));
    }

    public void run() {
        System.out.println("Post-Earthquake Disaster Management:");
        boolean running = true;
        while (running) {
            printMenu();
            String choice = in.nextLine().trim();
            switch (choice) {
                case "1": reportIncident(); break;
                case "2": requestRoute(); break;
                case "3": changeSafety(); break;
                case "4": viewStatus(); break;
                case "0": running = false; break;
                default: System.out.println("Unknown option. Please enter a number from the menu.");
            }
        }
        System.out.println("Goodbye.");
    }

    private void printMenu() {
        System.out.println();
        System.out.println("MAIN MENU:");
        System.out.println("1) Report an incident");
        System.out.println("2) Request a route");
        System.out.println("3) Mark an area unsafe/block the road");
        System.out.println("4) View map status");
        System.out.println("0) Exit");
        System.out.print("Choose an option: ");
    }

    private void reportIncident() {
        AssemblyArea area = pickArea("Where did the incident happen?");
        if (area == null) {
            return;
        }
        System.out.print("Incident type: ");
        String type = in.nextLine().trim();
        if (type.isEmpty()) {System.out.println("Type cannot be empty. Cancelled."); return; }
        System.out.print("Severity: ");
        String severity = in.nextLine().trim();
        if (severity.isEmpty()) severity = "UNKNOWN";

        incidentCounter++;
        Incident incident = new Incident("I" + incidentCounter, area, type, severity, System.currentTimeMillis());
        incidents.report(incident);
    }

    private void requestRoute() {
        AssemblyArea from = pickArea("Start area?");
        if (from == null) return;
        AssemblyArea to = pickArea("Destination area?");
        if (to == null) return;
        System.out.println("[ROUTE]Strategy in use: " + router.getStrategy().name());
        List<AssemblyArea> route = router.route(map, from, to);
        if (route.isEmpty()) {
            System.out.println("[ROUTE]No route available between " + from.getId() + " and " + to.getId() + ".");
        } else {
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
            System.out.println("[ROUTE]Total distance: " + total + " km");
        }
    }

    private double distanceBetween(AssemblyArea a, AssemblyArea b) {
        for (Road r : map.roadsFrom(a)) {
            if (b.equals(r.other(a))) return r.getDistance();
        }
        return 0;
    }

    private void changeSafety() {
        System.out.println("What do you want to change?");
        System.out.println("  1) An assembly area's safety status");
        System.out.println("  2) A road's blocked status");
        System.out.print("Choose: ");
        String what = in.nextLine().trim();
        if (what.equals("1")) {
            AssemblyArea area = pickArea("Which area?");
            if (area == null) return;
            SafetyStatus status = pickStatus();
            if (status == null) return;
            safety.updateSafety(area, status);
        } else if (what.equals("2")) {
            Road road = pickRoad();
            if (road == null) return;
            System.out.print("Block this road? (y/n): ");
            String yn = in.nextLine().trim().toLowerCase();
            boolean blocked = yn.startsWith("y");
            road.setBlocked(blocked);
            System.out.println("[ROUTE] Road " + road.getId() + (blocked ? " marked BLOCKED." : " cleared."));
        } else {
            System.out.println("Cancelled.");
        }
    }

    private void viewStatus() {
        System.out.println();
        System.out.println("ASSEMBLY AREAS");
        for (AssemblyArea a : map.getAreas()) {
            System.out.println("  " + a.getId() + " " + a.getName()
                    + " | capacity=" + a.getCapacity() + " | status=" + a.getSafetyStatus());
        }
        System.out.println("ROADS");
        for (Road r : map.getRoads()) {
            System.out.println("  " + r.getId() + " " + r.getFrom().getId() + "<->" + r.getTo().getId()
                    + " | distance=" + r.getDistance() + (r.isBlocked() ? " | BLOCKED" : ""));
        }
        System.out.println("ACCEPTED INCIDENTS(" + incidents.acceptedCount() + ") ----");
        for (Incident i : incidents.getAccepted()) {
            System.out.println("  " + i);
        }
    }

    private AssemblyArea pickArea(String prompt) {
        List<AssemblyArea> areas = new ArrayList<>(map.getAreas());
        System.out.println(prompt);
        for (int i = 0; i < areas.size(); i++) {
            AssemblyArea a = areas.get(i);
            System.out.println("  " + (i + 1) + ") " + a.getId() + " - " + a.getName() + " [" + a.getSafetyStatus() + "]");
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
            System.out.println("  " + (i + 1) + ") " + r.getId() + " " + r.getFrom().getId() + "<->" + r.getTo().getId()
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
        String line = in.nextLine().trim();
        try { return Integer.parseInt(line); }
        catch (NumberFormatException e) { return -1; }
    }
}