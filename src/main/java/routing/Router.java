package routing;

import domain.AssemblyArea;
import domain.CityMap;
import java.util.List;
import java.util.Objects;

public class Router {
    private RoutingStrategy strategy;

    public Router(RoutingStrategy strategy) {
        this.strategy = Objects.requireNonNull(strategy); }

    public void setStrategy(RoutingStrategy strategy) {
        this.strategy = Objects.requireNonNull(strategy); }
    public RoutingStrategy getStrategy() {
        return strategy; }

    public List<AssemblyArea> route(CityMap map, AssemblyArea from, AssemblyArea to) {
        return strategy.findRoute(map, from, to);
    }
}