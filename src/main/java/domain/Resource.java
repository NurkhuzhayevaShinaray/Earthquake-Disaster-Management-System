package domain;

import java.util.Objects;

public class Resource {
    private final String id;
    private final String type;
    private AssemblyArea location;
    private boolean available;

    public Resource(String id, String type, AssemblyArea location) {
        this.id = Objects.requireNonNull(id);
        this.type = Objects.requireNonNull(type);
        this.location = Objects.requireNonNull(location);
        this.available = true;
    }

    public String getId() {
        return id;}
    public String getType() {
        return type;}
    public AssemblyArea getLocation() {
        return location; }
    public void setLocation(AssemblyArea location) {
        this.location = Objects.requireNonNull(location); }
    public boolean isAvailable() {
        return available;}
    public void setAvailable(boolean available) {
        this.available = available; }

    @Override
    public String toString() {
        return type + "(" + id + ")@" + location.getId(); }
}