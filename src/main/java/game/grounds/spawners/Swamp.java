package game.grounds.spawners;

import edu.monash.fit2099.engine.GameEngineException;
import edu.monash.fit2099.engine.positions.Exit;
import edu.monash.fit2099.engine.positions.Location;
import game.actors.animals.Animal;
import game.effects.PoisonedEffect;
import java.util.ArrayList;
import java.util.List;

/**
 *
 */
public class Swamp extends Spawner {

  /**
   *  Constructs a new {@code Swamp} spawner.
   *  It uses 1 spawn interval as a proximity check each turn for the actors surrounding it.
   *  This ensures the 50% spawn chance can be conditionally met.
   */
  public Swamp() {
    super('~', "Swamp", 1);
    this.spawnChance = 0.5;
  }

  @Override
  public void tick(Location location) throws GameEngineException {

    if (playerRef == null || !location.map().contains(playerRef)) {
      return;
    }

    boolean actorSurrounding = false;
    for (Exit exit : location.getExits()) {
      if (exit.getDestination().containsAnActor() && exit.getDestination().getActor() == playerRef) {
        actorSurrounding = true; // Verifies if the actor is on the surrounding tile
        break;
      }
    }

    if (actorSurrounding && random.nextDouble() < spawnChance) {
      // Collect all empty neighbouring tiles
      List<Location> emptyNeighbours = new ArrayList<>();
      for (Exit exit : location.getExits()) {
        Location spawnPosition = exit.getDestination();
        if (!spawnPosition.containsAnActor()) {
          emptyNeighbours.add(spawnPosition);
        }
      }

      // Randomly choose one of the empty tiles to spawn
      if (!emptyNeighbours.isEmpty()) {
        Location chosen = emptyNeighbours.get(random.nextInt(emptyNeighbours.size()));
        Animal spawn = spawnAnimal();
        if (spawn != null) {
          applySpawnEffect(spawn);
          spawnCondition(spawn);
          chosen.addActor(spawn);
          System.out.println("[Swamp Spawn] " + spawn + " spawned at (" +
              chosen.x() + "," + chosen.y() + ") on " + chosen.map().toString());
        }
      }
    }
  }

  @Override
  public void applySpawnEffect(Animal animal) {
    animal.addStatusEffect(new PoisonedEffect(5, 10));
  }
}
