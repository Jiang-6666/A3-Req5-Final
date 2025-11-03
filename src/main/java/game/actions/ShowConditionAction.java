package game.actions;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.GameMap;
import game.weather.WeatherController;
import game.weather.WeatherEffect;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

/**
 * Simple action that prints the current weather and any active disease/status
 * strings gathered by the player at the start of the turn.
 *
 * Shows in the menu as: "z: Check status (weather & diseases)".
 */
public class ShowConditionAction extends Action {

    private final WeatherController weather;
    private final List<String> cachedStatuses;

    /**
     * @param weather         the global weather controller (may be null)
     * @param cachedStatuses  snapshot of status strings collected by the player (may be null)
     */
    public ShowConditionAction(WeatherController weather, List<String> cachedStatuses) {
        this.weather = weather;
        this.cachedStatuses = (cachedStatuses == null) ? Collections.emptyList() : cachedStatuses;
    }

    @Override
    public String execute(Actor actor, GameMap map) {
        String weatherLabel = "none";
        if (weather != null) {
            WeatherEffect w = weather.getCurrentWeather();
            if (w != null) {
                weatherLabel = safeWeatherLabel(w);
            }
        }
        String diseases = cachedStatuses.isEmpty() ? "none" : String.join(", ", cachedStatuses);
        return "Weather: " + weatherLabel + " | Diseases: " + diseases;
    }

    @Override
    public String menuDescription(Actor actor) {
        return "Check status (weather & diseases)";
    }

    /** Optional hotkey so it’s easy to find. Ensure it doesn't collide with other unique keys. */
    @Override
    public String hotkey() {
        return "z";
    }

    private static String safeWeatherLabel(Object effect) {
        try {
            Method m = effect.getClass().getMethod("getId");
            Object v = m.invoke(effect);
            if (v != null) return v.toString();
        } catch (Throwable ignored) { }
        return effect.getClass().getSimpleName();
    }
}
