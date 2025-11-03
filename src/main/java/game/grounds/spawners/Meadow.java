package game.grounds.spawners;

import game.actors.animals.Animal;

/**
 * Represents the {@code Meadow} spawner in the game environment.
 * <p>
 * The {@code Meadow} has a 50% chance of spawning animals every 7 turns.
 * Animals spawned from this terrain can consume edible ground items such as
 * {@code Apple}, {@code Hazelnut}, and {@code YewBerry}, and experience the same effects
 * as the player when consuming them.
 *
 * @author @awan0091
 */

public class Meadow extends Spawner {

  /**
   * Constructs a new {@code Meadow} spawner.
   */
  public Meadow() {
    super('w', "Meadow", 7);
    this.spawnChance = 0.5;
  }

  @Override
  public void applySpawnEffect(Animal animal) {
    animal.setCanConsumeGroundItems(true);
  }
}

