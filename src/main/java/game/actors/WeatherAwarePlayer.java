package game.actors;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.displays.Display;
import edu.monash.fit2099.engine.positions.GameMap;
import game.actions.ShowConditionAction;
import game.weather.WeatherController;
import game.weather.WeatherEffect;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A Player variant that:
 * 1) ticks the global WeatherController each turn,
 * 2) prints the current weather/status to the terminal,
 * 3) adds a "Check status (weather & diseases)" menu action.
 *
 * NOTE: Extends your existing Player so Spawner.setPlayer(..) still works.
 */
public class WeatherAwarePlayer extends Player {

    private WeatherController weather;

    /** No-arg ctor to match existing Player usage in Earth.java */
    public WeatherAwarePlayer() {
        super();
    }

    /** Inject the global WeatherController created by the world. */
    public void setWeatherController(WeatherController controller) {
        this.weather = controller;
    }

    @Override
    public Action playTurn(ActionList actions, Action lastAction, GameMap map, Display display) {
        // 1) Advance weather and show it
        if (weather != null) {
            weather.tick(map);
            WeatherEffect w = weather.getCurrentWeather();
            if (w != null) {
                display.println("[Weather] " + safeWeatherLabel(w));
            }
        }

        // 2) Optionally show active custom statuses/diseases (best effort)
        List<String> statuses = readStatusesAsStrings();
        if (!statuses.isEmpty()) {
            display.println("[Status] " + statuses);
        }

        // 3) Add an explicit menu action to re-print the condition on demand
        actions.add(new ShowConditionAction(weather, statuses));

        // 4) Let the normal engine menu continue (movement, drop, teleport, coat, etc.)
        return super.playTurn(actions, lastAction, map, display);
    }

    /** Produce a human label for a WeatherEffect without requiring new API. */
    private static String safeWeatherLabel(Object effect) {
        // Prefer a public getId() if available; otherwise fall back to simple class name.
        try {
            Method m = effect.getClass().getMethod("getId");
            Object v = m.invoke(effect);
            if (v != null) return v.toString();
        } catch (Throwable ignored) { }
        return effect.getClass().getSimpleName();
    }

    /**
     * Best-effort reflection to read current statuses from the underlying entity.
     * If the engine does not expose them, returns an empty list safely.
     */
    @SuppressWarnings("unchecked")
    private List<String> readStatusesAsStrings() {
        try {
            Method m = findNoArgMethodRecursive(getClass(), "getStatuses");
            if (m != null) {
                Object value = m.invoke(this);
                if (value instanceof List<?>) {
                    List<?> raw = (List<?>) value;
                    List<String> out = new ArrayList<>(raw.size());
                    for (Object s : raw) {
                        if (s != null) out.add(s.toString());
                    }
                    return out;
                }
            }
        } catch (Throwable ignored) { }
        return Collections.emptyList();
    }

    /** Find a no-arg method up the class hierarchy and make it accessible. */
    private static Method findNoArgMethodRecursive(Class<?> start, String name) {
        Class<?> k = start;
        while (k != null) {
            try {
                Method m = k.getDeclaredMethod(name);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException e) {
                k = k.getSuperclass();
            }
        }
        return null;
    }
}
