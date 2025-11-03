package game.actions;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.GameMap;
import game.weather.WeatherShield;

/**
 * Cosmetic action so the player can pick a menu entry like:
 *    "Wear All-weather parka"
 *
 * Actual protection is already passive via inventory + WeatherShield,
 * so we just return a confirmation string.
 */
public class WearWeatherGearAction extends Action {

    private final WeatherShield gear;

    public WearWeatherGearAction(WeatherShield gear) {
        this.gear = gear;
    }

    @Override
    public String execute(Actor actor, GameMap map) {
        return actor + " wears " + gear.toString() + " (weather protection active)";
    }

    @Override
    public String menuDescription(Actor actor) {
        return "Wear " + gear.toString();
    }
}
