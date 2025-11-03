package game.grounds.trees;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.items.fruits.YewBerry;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Yew Berry Sapling (b) - Initial growth stage of Yew Berry Tree.
 *
 * 50% chance every 3 turns to grow into Yew Berry Tree.
 * Forest map: Cannot produce yewberries
 * Plains map: Produces yewberry every 2 turns
 *
 * @author Xu Yiyou (REQ1 implementation)
 */
public class YewBerrySapling extends GrowableTree {
    private static final int GROWTH_CHECK_INTERVAL = 3;
    private static final double GROWTH_CHANCE = 0.5;
    private static final int PLAINS_PRODUCTION_INTERVAL = 2;

    public YewBerrySapling() {
        super('b', "Yew Berry Sapling");
    }

    @Override
    public boolean canActorEnter(Actor actor) {
        return false;
    }

    @Override
    protected Ground getNextStage(Location location) {
        // Every 3 turns, 50% chance to grow into tree
        if (age % GROWTH_CHECK_INTERVAL == 0 && age > 0) {
            if (ThreadLocalRandom.current().nextDouble() < GROWTH_CHANCE) {
                return new YewBerryTree();
            }
        }
        return null;
    }

    @Override
    protected void produceItem(Location location) {
        // Forest: no production
        // Plains: produce every 2 turns
        if (isOnMap(location, PLAINS_MAP)) {
            if (age % PLAINS_PRODUCTION_INTERVAL == 0 && age > 0) {
                TreeHelper.dropItemAdjacent(location, new YewBerry());
            }
        }
    }
}