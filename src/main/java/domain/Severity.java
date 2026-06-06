package domain;

/**
 * GAP 6: Type-safe severity levels for Incident — replaces raw String.
 */
public enum Severity {
    LOW, MEDIUM, HIGH, CRITICAL;

    /** Parses a string safely; defaults to LOW on unknown input. */
    public static Severity from(String s) {
        if (s == null) return LOW;
        try { return valueOf(s.trim().toUpperCase()); }
        catch (IllegalArgumentException e) { return LOW; }
    }
}
