package game.grounds.trees;

import edu.monash.fit2099.engine.GameEngineException;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;

/**
 * Abstract base class for trees that can grow through different stages.
 * Supports map-aware behavior for production and growth.
 *
 * @author Xu Yiyou (REQ1 implementation)
 */
public abstract class GrowableTree extends Ground {
    /**
     * Current age of the tree in game turns
     */
    protected int age = 0;

    /**
     * Map name constants to avoid magic strings (reduces Connascence of Value)
     */
    protected static final String FOREST_MAP = "Forest";
    protected static final String PLAINS_MAP = "Plains";

    public GrowableTree(char displayChar, String name) {
        super(displayChar, name);
    }

    @Override
    public void tick(Location location) throws GameEngineException {
        super.tick(location);
        age++;

        // Check if should grow to next stage
        Ground nextStage = getNextStage(location);
        if (nextStage != null) {
            location.setGround(nextStage);
            return;
        }

        // Handle fruit production for current stage
        produceItem(location);
    }

    /**
     * Determines if this tree should grow into the next stage.
     * @param location Current location for map-aware decisions
     * @return Next growth stage Ground, or null if no growth should occur
     */
    protected abstract Ground getNextStage(Location location);

    /**
     * Handles item production (fruit dropping) for this growth stage.
     * @param location Current location for map-aware decisions
     */
    protected abstract void produceItem(Location location);

    /**
     * Checks if we're on a specific map type by name.
     * @param location Current location
     * @param mapName Name of the map to check
     * @return true if on the specified map
     */
    protected boolean isOnMap(Location location, String mapName) {
        return location.map().toString().equalsIgnoreCase(mapName);
    }
}