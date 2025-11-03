package game.grounds.trees;

import edu.monash.fit2099.engine.GameEngineException;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.Exit;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.items.fruits.Apple;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Wild Apple Tree (T) - Mature final stage.
 * Produces apples every 3 turns (A1 REQ3 behavior).
 *
 * @author Xu Yiyou (REQ1 implementation)
 */

public class WildAppleTree extends Ground {

    private int turnCounter = 0;
    private static final int PRODUCTION_INTERVAL = 3;

    public WildAppleTree() {
        super('T', "Wild Apple Tree");
    }

    @Override
    public boolean canActorEnter(Actor actor) {
        return false; // trees are obstacles
    }

    @Override
    public void tick(Location location) throws GameEngineException {
        super.tick(location);
        turnCounter++;

        // Produce apple every 3 turns
        if (turnCounter % PRODUCTION_INTERVAL == 0) {
            TreeHelper.dropItemAdjacent(location, new Apple());
        }
    }

    private void dropOneAdjacent(Location location, Item item) {
        List<Location> neighbours = new ArrayList<>();
        for (Exit e : location.getExits()) {
            neighbours.add(e.getDestination());
        }
        if (neighbours.isEmpty()) return;
        Location dest = neighbours.get(ThreadLocalRandom.current().nextInt(neighbours.size()));
        dest.addItem(item);
    }
}
