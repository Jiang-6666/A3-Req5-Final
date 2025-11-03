package game.items.clothing;

import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.GameMap;
import game.actions.WearWeatherGearAction;
import game.weather.WeatherShield;

/**
 * Stronger weather gear that reduces the effect of any weather.
 * Also exposes a "Wear All-weather parka" action.
 */
public class AllWeatherParka extends Item implements WeatherShield {

    public static final double UNIVERSAL_FACTOR = 0.5;

    public AllWeatherParka() {
        super("All-weather parka", 'P', true);
    }

    @Override
    public double getWeatherProtection(String weatherId) {
        return UNIVERSAL_FACTOR;
    }

    @Override
    public ActionList allowableActions(Actor owner, GameMap map) {
        ActionList list = super.allowableActions(owner, map);
        if (owner != null) {
            list.add(new WearWeatherGearAction(this));
        }
        return list;
    }

    @Override
    public String toString() {
        return "All-weather parka";
    }
}
