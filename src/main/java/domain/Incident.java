package domain;

import java.util.Objects;

public class Incident {
    private final String id;
    private final AssemblyArea location;
    private final String type;
    private final String severity;
    private final long timestamp;

    public Incident(String id, AssemblyArea location, String type, String severity, long timestamp) {
        this.id = Objects.requireNonNull(id);
        this.location = Objects.requireNonNull(location);
        this.type = Objects.requireNonNull(type);
        this.severity = Objects.requireNonNull(severity);
        this.timestamp = timestamp;
    }

    public String fingerprint()
    {return (location.getId() + "|" + type).toLowerCase();}

    @Override
    public String toString() {
        return "Incident(" + id + ", " + type + "@" + location.getId() + ", sev=" + severity + ")";
    }
}