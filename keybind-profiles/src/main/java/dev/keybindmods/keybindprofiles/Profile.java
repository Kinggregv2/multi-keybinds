package dev.keybindmods.keybindprofiles;

import com.google.gson.JsonElement;
import java.util.LinkedHashMap;
import java.util.Map;

/** A named snapshot of every key bind, plus data owned by other mods (e.g. Multi Keybinds). */
public final class Profile {
	public String name;
	/** Key mapping name -> key name, e.g. {@code key.jump -> key.keyboard.space}. */
	public final Map<String, String> keys = new LinkedHashMap<>();
	/** Mod id -> that mod's state for this profile. */
	public final Map<String, JsonElement> extensions = new LinkedHashMap<>();

	public Profile(final String name) {
		this.name = name;
	}

	public Profile copy(final String newName) {
		Profile copy = new Profile(newName);
		copy.keys.putAll(this.keys);
		this.extensions.forEach((id, state) -> copy.extensions.put(id, state.deepCopy()));
		return copy;
	}
}
