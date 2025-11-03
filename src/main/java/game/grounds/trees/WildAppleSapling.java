package game.grounds.trees;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.items.fruits.Apple;

/**
 * Wild Apple Sapling (t) - Intermediate growth stage.
 *
 * Only appears on Forest map.
 * Produces apples every 2 turns.
 * After 5 turns → Wild Apple Tree
 *
 * @author Xu Yiyou (REQ1 implementation)
 */
public class WildAppleSapling extends GrowableTree {
    private static final int GROWTH_TURNS = 5;
    private static final int PRODUCTION_INTERVAL = 2;

    public WildAppleSapling() {
        super('t', "Wild Apple Sapling");
    }

    @Override
    public boolean canActorEnter(Actor actor) {
        return false;
    }

    @Override
    protected Ground getNextStage(Location location) {
        if (age >= GROWTH_TURNS) {
            return new WildAppleTree();
        }
        return null;
    }

    @Override
    protected void produceItem(Location location) {
        // Produce apple every 2 turns
        if (age % PRODUCTION_INTERVAL == 0 && age > 0) {
            TreeHelper.dropItemAdjacent(location, new Apple());
        }
    }
}