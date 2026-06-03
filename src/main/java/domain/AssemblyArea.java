package domain;

import java.util.Objects;

public class AssemblyArea {
    private final String id;
    private final String name;
    private final int capacity;
    private SafetyStatus safetyStatus;

    public AssemblyArea(String id, String name, int capacity) {
        this.id = Objects.requireNonNull(id);
        this.name = Objects.requireNonNull(name);
        this.capacity = capacity;
        this.safetyStatus = SafetyStatus.SAFE;
    }

    public String getId()
    {return id;}
    public String getName()
    {return name;}
    public int getCapacity()
    {return capacity;}
    public SafetyStatus getSafetyStatus()
    {return safetyStatus;}
    public void setSafetyStatus(SafetyStatus status)
    {this.safetyStatus = Objects.requireNonNull(status);}
    public boolean isSafe()
    {return safetyStatus == SafetyStatus.SAFE || safetyStatus == SafetyStatus.CLEARED;}

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof AssemblyArea))
            return false;
        return id.equals(((AssemblyArea) o).id);
    }
    @Override
    public int hashCode()
    {return id.hashCode(); }
    @Override
    public String toString()
    {return name + "(" + id + ", " + safetyStatus + ")"; }
}
