package domain;

import java.util.Objects;

public class Road {
    private final String id;
    private final AssemblyArea from;
    private final AssemblyArea to;
    private final double distance;
    private boolean blocked;

    public Road(String id, AssemblyArea from, AssemblyArea to, double distance) {
        this.id = Objects.requireNonNull(id);
        this.from = Objects.requireNonNull(from);
        this.to = Objects.requireNonNull(to);
        this.distance = distance;
        this.blocked = false;
    }

    public String getId() {
        return id;}
    public AssemblyArea getFrom() {
        return from; }
    public AssemblyArea getTo() {
        return to; }
    public double getDistance() {
        return distance; }
    public boolean isBlocked() {
        return blocked; }
    public void setBlocked(boolean blocked) {
        this.blocked = blocked; }

    public AssemblyArea other(AssemblyArea area) {
        if (from.equals(area)) return to;
        if (to.equals(area)) return from;
        return null;
    }

    @Override public String toString() {
        return id + "[" + from.getId() + "<->" + to.getId() + ", d=" + distance + (blocked ? ", BLOCKED" : "") + "]";
    }
}