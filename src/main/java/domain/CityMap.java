package domain;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CityMap {
    private final Map<String, AssemblyArea> areas = new LinkedHashMap<>();
    private final List<Road> roads = new ArrayList<>();

    public void addArea(AssemblyArea area)
    {areas.put(area.getId(), area);}
    public void addRoad(Road road)
    {roads.add(road);}

    public AssemblyArea getArea(String id)
    {return areas.get(id);}
    public Collection<AssemblyArea> getAreas()
    {return areas.values();}
    public List<Road> getRoads()
    {return roads;}

    public List<Road> roadsFrom(AssemblyArea area) {
        List<Road> result = new ArrayList<>();
        for (Road r : roads) {
            if (r.getFrom().equals(area) || r.getTo().equals(area)) result.add(r);
        }
        return result;
    }
}