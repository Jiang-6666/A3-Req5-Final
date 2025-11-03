package game.grounds.trees;

import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.Exit;
import edu.monash.fit2099.engine.positions.Location;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Utility class for common tree operations like dropping fruit.
 * Centralizes fruit dropping logic to follow DRY principle.
 *
 * @author Xu Yiyou (REQ1 implementation)
 */
public class TreeHelper {
    /**
     * Drops an item at a random adjacent location.
     * @param location Center location
     * @param item Item to drop
     */
    public static void dropItemAdjacent(Location location, Item item) {
        List<Location> neighbours = new ArrayList<>();
        for (Exit e : location.getExits()) {
            neighbours.add(e.getDestination());
        }
        if (neighbours.isEmpty()) return;

        Location dest = neighbours.get(ThreadLocalRandom.current().nextInt(neighbours.size()));
        dest.addItem(item);
    }
}