# FIT2099 Assignment (Semester 2, 2025)
```                                                                             
`7MMF'     A     `7MF'`7MMF'`7MN.   `7MF'MMP""MM""YMM `7MM"""YMM  `7MM"""Mq.  
  `MA     ,MA     ,V    MM    MMN.    M  P'   MM   `7   MM    `7    MM   `MM. 
   VM:   ,VVM:   ,V     MM    M YMb   M       MM        MM   d      MM   ,M9  
    MM.  M' MM.  M'     MM    M  `MN. M       MM        MMmmMM      MMmmdM9   
    `MM A'  `MM A'      MM    M   `MM.M       MM        MM   Y  ,   MM  YM.   
     :MM;    :MM;       MM    M     YMM       MM        MM     ,M   MM   `Mb. 
      VF      VF      .JMML..JML.    YM     .JMML.    .JMMmmmmMMM .JMML. .JMM.
```

### Contribution Log
https://docs.google.com/spreadsheets/d/1ez0N13NdYaHnNk5-XAbfXox9lezkiv1yeXDEAiv4xmk/edit?usp=sharing


# REQ3 and REQ4 Proposal – **Creative Mode: Weather System & Disease Infection**

This README describes the **Creative Mode** implementation for REQ3 and REQ4, introducing a **global weather system** and a **disease infection system** that dynamically affect **Hydration** and **Warmth** for both the player and animals — all without modifying the game engine.

---

## 1. Goal and Originality

**Goal:**  
Add environmental and biological survival mechanics that react to global conditions.

**Originality:**  
Unlike typical combat or teleportation features, this design focuses on **environment-driven survival** and **contagion mechanics** with clear numerical tuning and deterministic turn-by-turn behavior — simple to test, observe, and balance.

---

## 2. Scenario (Player Perspective)

- A **polar wasteland** cycles through **Rainstorm**, **Windstorm**, and **Blizzard** weather phases.
- Weather impacts survival: faster dehydration or hypothermia depending on the condition.
- **Diseases** spread between animals and the player; infected actors lose health per turn until cured by specific fruits.
- The player must **read weather signs**, **plan routes**, and **manage supplies** to survive.

---

## 3. Feature Overview

### 3.1 Dynamic Weather System (Global)

- The world cycles across **Rainstorm**, **Windstorm**, and **Blizzard** phases.
- Each weather type applies per-turn adjustments to `Hydration` and `Warmth` for **all actors**.
- Each weather lasts **8–12 turns** (uniform random), then transitions based on probabilities:
    - Rainstorm – 40%
    - Windstorm – 30%
    - Blizzard – 30%
- A single `WeatherController` manages weather rotation and broadcasts effects globally (no engine modification).

### 3.2 Disease Infection System (Actor-Level)

- When infected, an actor loses **HP each turn**; some diseases also reduce **Warmth**.
- **Transmission:** spreads orthogonally (North, South, East, West) with probabilistic infection per tick.
- **Environmental triggers:** cold exposure can cause infection (e.g., Blizzard → FrostFlu).
- **Curative Fruits:** immediately remove the matching disease when consumed.

### 3.3 Implementation Strategy

- Use **duck typing** or **reflection** to call `increaseHydration()` / `decreaseWarmth()` dynamically (or fallback to modifying fields directly).
- Keep the **engine untouched**; integrate through Actions, Items, and per-turn ticking logic.

---

## 4. Rules and Numbers (Default Values)

### 4.1 Weather Duration and Transition
- Each weather lasts **8–12 turns**.
- On expiry, a new weather is chosen based on:
    - Rainstorm – 40%
    - Windstorm – 30%
    - Blizzard – 30%

### 4.2 Rainstorm
- **Hydration:** mitigates dehydration by +1 (minimum 0).
- **Warmth:** −1 (damp chill).
- *Optional:* every 3 turns, spawn a puddle near the player.

### 4.3 Windstorm
- **Hydration:** −1 (extra drain).
- **Warmth:** −1 every 2 turns (wind chill).
- *Optional:* ranged attacks have −10% hit chance.

### 4.4 Blizzard
- **Hydration:** 0 or −1 (depending on balance tuning).
- **Warmth:** −2 (severe hypothermia).
- *Optional:* spawn snowy footprints as environmental flavor.

---

## 5. Disease Specifications

| Disease | Effect | Transmission | Trigger | Cure |
|----------|---------|---------------|----------|------|
| **Fever** | −3 HP per turn | 30% per adjacent actor per turn | None | **Sunberry** |
| **FrostFlu** | −2 HP + −1 Warmth per turn | 20% per adjacent actor per turn | 15% chance in Blizzard if avg Warmth ≤ 2 over last 3 turns | **Snowcap Berry** |

### Cure Rules
- **Correct Fruit:** removes disease immediately.
- **Wrong Fruit:** does **not** cure (decide whether to still consume item — rule stated in report).

---

## 6. New Classes

### 6.1 Manager
| Class | Role |
|--------|------|
| `WeatherController` | Global manager for weather cycle, duration, and broadcast of per-turn effects. |

### 6.2 Interfaces / Abstract Classes
| Class | Role |
|--------|------|
| `WeatherEffect` (interface) | Defines `applyTick(actor)` and optional lifecycle methods `onEnter()` / `onExit()`. |
| `DiseaseEffect` (abstract) | Encapsulates per-turn HP drain and cure tag. |

### 6.3 Concrete Classes
| Category | Classes | Description |
|-----------|----------|-------------|
| **Weather** | `RainstormWeather`, `WindstormWeather`, `BlizzardWeather` | Implements `WeatherEffect`. |
| **Diseases** | `FeverDisease`, `FrostFluDisease` | Extend `DiseaseEffect`. |
| **Items** | `Sunberry`, `SnowcapBerry` | Curative fruits. |
| **Actions** | `EatCureFruitAction` | Menu option for “Consume & Cure.” |

### 6.4 Engine Components Used
- `Action` (Consume item)
- `Item` (Curative fruits)
- `Actor` (Player, Animals)
- *Optional:* `Ground` for puddles or snowdrifts

---


========================================================================================================================

# REQ5 Proposal – Project Chimera: *The Storm Seer’s Prophecy* ⛈️

This part of the README file presents the REQ5 feature design for **Project Chimera** — an integration of real-world weather and artificial intelligence based narrative dialogue through a mystical non-player character: **The Storm Seer**.

---

## 1. Core Concept

**Goal:**  
Create a living, reactive world where real-world weather influences gameplay, and a prophetic non-player character interprets those changes through artificial intelligence generated monologues.

- The game fetches real-time weather data from OpenWeatherMap to affect environmental conditions.
- A rare, wandering non-player character, **The Storm Seer**, interprets this data.
- The Storm Seer delivers artificial intelligence generated dialogue using the Google Gemini application programming interface, providing **lore** and **strategic hints** about the environment.

> “The sky whispers to me, traveller. Its voice chills the bone and warms the soul alike…”

---

## 2. Application Programming Interfaces of Choice

### 2.1 OpenWeatherMap Application Programming Interface – Systemic Layer

**Role:**  
Provide raw, real-world weather data (for example, “Rain”, “Snow”, “Temperature”).

**Purpose:**  
Drives in-game mechanics such as warmth drain, fire behaviour, and ground effects.

**Justification:**  
Free, reliable, and provides exact weather data points needed for survival mechanics.

---

### 2.2 Google Gemini Application Programming Interface – Narrative Layer

**Role:**  
Generate thematic, artificial intelligence based dialogue for **The Storm Seer**.

**Purpose:**  
Transforms raw data into immersive storytelling and gameplay guidance.

**Justification:**  
Supports dynamic, context-sensitive dialogue without repetition; ideal for expressive world-building.

---

## 3. Key Features and Gameplay Integration

### 3.1 Dynamic Weather System (via OpenWeatherMap)

- **Dynamic Warmth:**  
  Warmth drain rate depends on real-world temperature.  
  (Example: Cold day in Melbourne means faster warmth decay.)

- **Environmental Effects:**
    - **Rain** – extinguishes fires faster.
    - **Snow** – spawns `Snow` ground tiles and increases warmth drain.
    - **Clear Skies** – improves stamina recovery.

---

### 3.2 The Storm Seer Non-Player Character (via Gemini)

- **Rare Encounter:**  
  Appears occasionally across maps as a wandering prophet. Interacting with him triggers a call to Gemini.

- **Artificial Intelligence Generated Monologues:**  
  Gemini prompt includes live weather input.  
  Example prompt:
  ```text
  Generate a cryptic prophecy about the weather:
  "Current weather is Light Rain, 10°C. Speak as a mystical seer."
  
========================================================================================================================

# Updated REQ3&4 - Creative Mode – Weather & Disease Systems

## 1. Weather System

**Goal:** make the world “alive” each turn and make survival (warmth/hydration) depend on current weather and player protection.

### Components
- `WeatherController` – global manager, called once per world tick to rotate weather and apply it to maps/actors.
- `WeatherEffect` – interface for a single weather type.
- `RainstormWeather` – lowers hydration each tick, small warmth penalty.
- `WindstormWeather` – medium warmth penalty, makes exposed actors “colder”.
- `BlizzardWeather` – strongest cold, used to test protection.
- `ExposureCalculator` – helper that combines: current weather + worn gear + shelter → final penalties.
- Gear (items):
    - `Coat` – basic rain/wind reduction.
    - `AllWeatherParka` – stronger, reduces all weathers.
- Shelters (grounds):
    - `StormShelter`
    - `SnowCave`
      Being on these grounds makes exposure very low.

### Player interaction
- Player is changed to a weather-aware player.
- At the start of each turn, the current weather is printed, for example:
    - `Weather: RAIN`
- Player gets actions in the menu to **see current condition** and **wear weather gear** (when such items are in inventory).
- No engine change is required: weather is triggered from `Earth` by calling `weather.tick(map)` inside the world tick / player turn.

---

## 2. Disease System

**Goal:** add long-lasting negative states that must be treated by in-world structures, not just by eating.

### Components
- Base status: `DiseaseEffect`
- Two diseases:
    - `FeverDisease` – slowly hurts HP every tick.
    - `FrostFluDisease` – drains warmth every tick.
- Treatment infrastructure:
    - `WoodBundle` – resource used to build a campfire.
    - `BuildCampfireAction` – if actor carries wood, can build a `Campfire` on the current tile.
    - `Campfire` – ground that applies `UnderCampfireTherapy` to actors standing on it; good against **fever**.
    - `SteamHut` – ground that applies `UnderSteamTherapy`; good against **frost flu**.
    - `TreatmentStation` – helper / façade to centralise “apply this therapy to this actor”.

### Player interaction
- If player has a disease, it is printed together with weather.
- Player can:
    1. Drop/build a **campfire** (using wood) to slowly cure fever.
    2. Stand inside a **steam hut** to slowly cure frost flu.
- Diseases do not disappear instantly; they tick down while therapy is active.
- No `instanceof` is used; matching is done by simple name/ID strings.

---

## 3. Engine usage
- Uses engine `Actor`, `Action`, `ActionList`, `GameMap`, `Item`, `Ground`.
- Integrated in `Earth` constructor: world creates `WeatherController`, passes it to the custom player, and calls `weather.tick(...)` every turn.