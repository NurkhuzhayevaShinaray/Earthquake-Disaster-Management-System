package simulation;

import domain.CityMap;

/**
 * GAP 3: Factory Method pattern — abstract creator.
 *
 * Subclasses override createMap() to supply a region-specific CityMap
 * without changing the template logic in buildMap().
 * This allows future developers to plug in any city layout
 * (e.g., AnkaraMapFactory, IzmirMapFactory) without touching core code.
 */
public abstract class MapFactory {

    public abstract CityMap createMap();
    protected abstract String getMapName();
    public final CityMap buildMap() {
        CityMap map = createMap();
        System.out.println("[FACTORY] Map initialised: " + getMapName());
        return map;
    }
}
