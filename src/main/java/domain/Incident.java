package domain;

import java.util.Objects;

/**
 * Represents a reported disaster incident.
 * GAP 6: severity is now a type-safe Severity enum, not a raw String.
 */
public class Incident {
    private final String       id;
    private final AssemblyArea location;
    private final String       type;
    private final Severity     severity; // GAP 6
    private final long         timestamp;

    public Incident(String id, AssemblyArea location, String type, Severity severity, long timestamp) {
        this.id        = Objects.requireNonNull(id);
        this.location  = Objects.requireNonNull(location);
        this.type      = Objects.requireNonNull(type);
        this.severity  = Objects.requireNonNull(severity);
        this.timestamp = timestamp;
    }

    public String       getId()        { return id; }
    public AssemblyArea getLocation()  { return location; }
    public String       getType()      { return type; }
    public Severity     getSeverity()  { return severity; }
    public long         getTimestamp() { return timestamp; }

    /** Deduplication key: same area + same type (case-insensitive) = duplicate. */
    public String fingerprint() {
        return (location.getId() + "|" + type).toLowerCase();
    }

    @Override
    public String toString() {
        return "Incident(" + id + ", " + type + "@" + location.getId() + ", sev=" + severity + ")";
    }
}
