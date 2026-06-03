package routing;

import domain.AssemblyArea;
import domain.CityMap;
import java.util.List;

public interface RoutingStrategy {
    List<AssemblyArea> findRoute(CityMap map, AssemblyArea from, AssemblyArea to);
    String name();
}