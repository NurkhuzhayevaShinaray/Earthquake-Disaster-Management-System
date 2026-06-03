package routing;

import domain.AssemblyArea;
import domain.CityMap;
import domain.Road;

import java.util.*;

public class ShortestPathRouting implements RoutingStrategy {

    @Override
    public String name() {
        return "ShortestPath"; }

    @Override
    public List<AssemblyArea> findRoute(CityMap map, AssemblyArea from, AssemblyArea to) {
        Map<AssemblyArea, Double> dist = new HashMap<>();
        Map<AssemblyArea, AssemblyArea> prev = new HashMap<>();
        for (AssemblyArea a : map.getAreas()) dist.put(a, Double.POSITIVE_INFINITY);
        dist.put(from, 0.0);

        PriorityQueue<AssemblyArea> pq = new PriorityQueue<>(Comparator.comparingDouble(dist::get));
        pq.add(from);

        while (!pq.isEmpty()) {
            AssemblyArea u = pq.poll();
            if (u.equals(to)) break;
            for (Road r : map.roadsFrom(u)) {
                if (!usable(r)) continue;
                AssemblyArea v = r.other(u);
                if (v == null) continue;
                double nd = dist.get(u) + r.getDistance();
                if (nd < dist.get(v)) {
                    dist.put(v, nd);
                    prev.put(v, u);
                    pq.remove(v);
                    pq.add(v);
                }
            }
        }
        return reconstruct(prev, from, to, dist);
    }

    protected boolean usable(Road road) {
        return !road.isBlocked(); }

    protected List<AssemblyArea> reconstruct(Map<AssemblyArea, AssemblyArea> prev,
                                             AssemblyArea from, AssemblyArea to,
                                             Map<AssemblyArea, Double> dist) {
        if (dist.getOrDefault(to, Double.POSITIVE_INFINITY).isInfinite() && !from.equals(to)) {
            return new ArrayList<>();
        }
        List<AssemblyArea> path = new ArrayList<>();
        for (AssemblyArea at = to; at != null; at = prev.get(at)) {
            path.add(at);
            if (at.equals(from)) break;
        }
        Collections.reverse(path);
        if (path.isEmpty() || !path.get(0).equals(from))
            return new ArrayList<>();
        return path;
    }
}