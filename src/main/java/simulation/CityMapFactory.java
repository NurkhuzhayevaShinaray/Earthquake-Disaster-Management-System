package simulation;

import domain.AssemblyArea;
import domain.CityMap;
import domain.Road;

/**
 * GAP 3: Concrete Factory Method implementation.
 *
 * Extends MapFactory and overrides createMap() to produce the
 * Istanbul post-earthquake grid. Additional city layouts can be added
 * by creating new subclasses of MapFactory (e.g. AnkaraMapFactory)
 * without touching this class — satisfying OCP.
 */
public class CityMapFactory extends MapFactory {

    @Override
    protected String getMapName() {
        return "Istanbul Post-Earthquake Grid";
    }

    @Override
    public CityMap createMap() {
        CityMap map = new CityMap();

        AssemblyArea sis = new AssemblyArea("SIS", "Şişli (European)",    600);
        AssemblyArea bes = new AssemblyArea("BES", "Beşiktaş (European)", 450);
        AssemblyArea fat = new AssemblyArea("FAT", "Fatih (European)",     700);
        AssemblyArea kad = new AssemblyArea("KAD", "Kadıköy (Asian)",      550);
        AssemblyArea usk = new AssemblyArea("USK", "Üsküdar (Asian)",      500);

        for (AssemblyArea a : new AssemblyArea[]{sis, bes, fat, kad, usk}) {
            map.addArea(a);
        }

        map.addRoad(new Road("R1",  sis, bes, 5));
        map.addRoad(new Road("R2",  sis, fat, 7));
        map.addRoad(new Road("R3",  sis, kad, 18));
        map.addRoad(new Road("R4",  sis, usk, 20));
        map.addRoad(new Road("R5",  bes, fat, 8));
        map.addRoad(new Road("R6",  bes, kad, 16));
        map.addRoad(new Road("R7",  bes, usk, 18));
        map.addRoad(new Road("R8",  fat, kad, 19));
        map.addRoad(new Road("R9",  fat, usk, 21));
        map.addRoad(new Road("R10", kad, usk, 6));

        return map;
    }
}
