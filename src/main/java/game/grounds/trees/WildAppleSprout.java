package game.grounds.trees;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.items.fruits.Apple;

/**
 * Wild Apple Sprout (,) - Initial growth stage of Wild Apple Tree.
 *
 * Forest map: After 3 turns → Wild Apple Sapling
 * Plains map: After 3 turns → Wild Apple Tree (skips sapling)
 *             Produces apple every turn while as sprout
 *
 * @author Xu Yiyou (REQ1 implementation)
 */
public class WildAppleSprout extends GrowableTree {
    /**
     * Number of turns before growing to next stage
     */
    private static final int GROWTH_TURNS = 3;

    /**
     * Production interval for Plains map (every turn)
     */
    private static final int PLAINS_PRODUCTION_INTERVAL = 1;

    public WildAppleSprout() {
        super(',', "Wild Apple Sprout");
    }

    @Override
    public boolean canActorEnter(Actor actor) {
        return false;
    }

    @Override
    protected Ground getNextStage(Location location) {
        if (age >= GROWTH_TURNS) {
            // Plains: skip sapling, go straight to tree
            if (isOnMap(location, PLAINS_MAP)) {
                return new WildAppleTree();
            }
            // Forest: grow into sapling
            else if (isOnMap(location, FOREST_MAP)) {
                return new WildAppleSapling();
            }
        }
        return null;
    }

    @Override
    protected void produceItem(Location location) {
        // Only produce fruit on Plains map (every turn)
        if (isOnMap(location, PLAINS_MAP) && age % PLAINS_PRODUCTION_INTERVAL == 0 && age > 0) {
            TreeHelper.dropItemAdjacent(location, new Apple());
        }
    }
}