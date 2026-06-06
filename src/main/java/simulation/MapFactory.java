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

    /**
     * Factory Method — must be overridden by each concrete factory.
     * Returns a fully populated, region-specific CityMap.
     */
    public abstract CityMap createMap();

    /** Human-readable region label used for logging. */
    protected abstract String getMapName();

    /**
     * Template method: logs initialisation, then delegates to the factory method.
     * Callers always call buildMap(), never createMap() directly.
     */
    public final CityMap buildMap() {
        CityMap map = createMap();
        System.out.println("[FACTORY] Map initialised: " + getMapName());
        return map;
    }
}
