package game.items.clothing;

import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.GameMap;
import game.actions.WearWeatherGearAction;
import game.weather.WeatherShield;

/**
 * Basic coat that gives partial protection from bad weather.
 * Also exposes a "Wear Coat" menu option so the user can interact in the terminal.
 */
public class Coat extends Item implements WeatherShield {

    public static final double RAIN_FACTOR = 0.4;
    public static final double WIND_FACTOR = 0.6;
    public static final double BLIZZARD_FACTOR = 1.0;

    public Coat() {
        super("Coat", 'c', true);
    }

    @Override
    public double getWeatherProtection(String weatherId) {
        if ("rain".equalsIgnoreCase(weatherId)) {
            return RAIN_FACTOR;
        }
        if ("wind".equalsIgnoreCase(weatherId)) {
            return WIND_FACTOR;
        }
        if ("blizzard".equalsIgnoreCase(weatherId)) {
            return BLIZZARD_FACTOR;
        }
        return 1.0;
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
        return "Coat";
    }
}
