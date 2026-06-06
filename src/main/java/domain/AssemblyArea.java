package domain;

import java.util.Objects;

/**
 * Represents a post-earthquake assembly area.
 * GAP 2: Tracks current occupancy against a fixed capacity ceiling.
 */
public class AssemblyArea {
    private final String id;
    private final String name;
    private final int    capacity;
    private SafetyStatus safetyStatus;
    private int          currentOccupancy; // GAP 2

    public AssemblyArea(String id, String name, int capacity) {
        this.id               = Objects.requireNonNull(id);
        this.name             = Objects.requireNonNull(name);
        this.capacity         = capacity;
        this.safetyStatus     = SafetyStatus.SAFE;
        this.currentOccupancy = 0;
    }

    // ── Identity ───────────────────────────────────────────────────────────────
    public String getId()   { return id; }
    public String getName() { return name; }

    // ── Capacity (GAP 2) ───────────────────────────────────────────────────────
    public int getCapacity()          { return capacity; }
    public int getCurrentOccupancy()  { return currentOccupancy; }
    public int getAvailableCapacity() { return capacity - currentOccupancy; }

    /** Returns true if at least one slot is still free. */
    public boolean hasCapacity() { return currentOccupancy < capacity; }

    public void addOccupants(int count) {
        if (count < 0) throw new IllegalArgumentException("count must be >= 0");
        currentOccupancy = Math.min(currentOccupancy + count, capacity);
    }

    public void removeOccupants(int count) {
        if (count < 0) throw new IllegalArgumentException("count must be >= 0");
        currentOccupancy = Math.max(0, currentOccupancy - count);
    }

    // ── Safety ─────────────────────────────────────────────────────────────────
    public SafetyStatus getSafetyStatus()            { return safetyStatus; }
    public void setSafetyStatus(SafetyStatus status) { this.safetyStatus = Objects.requireNonNull(status); }
    public boolean isSafe() {
        return safetyStatus == SafetyStatus.SAFE || safetyStatus == SafetyStatus.CLEARED;
    }

    // ── Object ─────────────────────────────────────────────────────────────────
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AssemblyArea)) return false;
        return id.equals(((AssemblyArea) o).id);
    }
    @Override public int hashCode() { return id.hashCode(); }
    @Override public String toString() {
        return name + "(" + id + ", " + safetyStatus
                + ", occ=" + currentOccupancy + "/" + capacity + ")";
    }
}
