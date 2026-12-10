# Keybind Mods

Two client-side Fabric mods for Minecraft 26.3. They work on their own and together.

## Multi Keybinds

Lets one key or mouse button activate any number of actions at once, without unbinding the actions' own keys.

Options > Controls > Key Binds > **Multi Keybinds...** — add a trigger key, then add the actions it should activate.

The same action can be added more than once. Each action has a **wait** box: the time in milliseconds before that step runs, counted from the step above it (0 = together with it). Waits are rounded to game ticks (50 ms). If the trigger key is let go before a waiting step runs, that step is pressed as a short tap.

Saved in `config/multikeybinds.json`.

## Keybind Profiles

Saves your key binds as named profiles and switches between them.

Options > Controls > Key Binds > **Profile: ...** — create, rename, delete and switch profiles. The active profile always follows the changes you make to your key binds. Three hotkeys (next profile, previous profile, open profiles) are unbound by default and stay the same in every profile.

With Multi Keybinds installed, each profile also keeps its own multi keybinds.

Saved in `config/keybindprofiles.json`.

## Requirements

Minecraft 26.3, Fabric Loader 0.20.1 or newer, Fabric API.

## Building

Needs JDK 25.

```
./gradlew build
```

The jars end up in `multi-keybinds/build/libs` and `keybind-profiles/build/libs`.

## Licence

GNU General Public License v3.0 or later. See [LICENSE](LICENSE).
