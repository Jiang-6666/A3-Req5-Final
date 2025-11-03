package game.actors.animals;

import edu.monash.fit2099.engine.items.Item;
import game.actors.Player;
import game.behaviours.AttackBehaviour;
import game.behaviours.DefendPlayerBehaviour;
import game.behaviours.FollowPlayerBehaviour;
import game.behaviours.WanderBehaviour;
import game.items.Meat;
import game.traits.Predator;

public class Crocodile extends Animal implements Predator {

  private static final int DMG = 80;
  private static final int HIT = 75;
  private static final String VERB = "bites";

  /**
   * Constructs a new {@code Crocodile} with base attributes and default behaviours.
   */
  public Crocodile() {
    super("Crocodile", '<', 300, 55);
    behaviours.add(new AttackBehaviour(DMG, HIT, VERB));
    behaviours.add(new WanderBehaviour());
  }

  @Override
  protected Class<?extends Item> getTamingItemType() { return Meat.class; }

  @Override
  protected String getTamedMessage() {
    return "You offer Meat. The Crocodile is tamed and now follows you.";
  }

  @Override
  protected void onTamed(Player owner) {
    behaviours.add(new DefendPlayerBehaviour(DMG, HIT, VERB));
    behaviours.add(new FollowPlayerBehaviour(owner));
    behaviours.add(new WanderBehaviour()); // Duplicated WanderBehaviour() in the constructor
  }
}
