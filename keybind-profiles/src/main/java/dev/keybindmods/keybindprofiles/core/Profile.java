package dev.keybindmods.keybindprofiles.core;

import dev.keybindmods.lib.Json;
import java.util.LinkedHashMap;
import java.util.Map;

/** A named snapshot of every key bind, plus data owned by other mods (e.g. Multi Keybinds). */
public final class Profile {
	public String name;
	/**
	 * Key mapping name -> version-neutral key name, e.g. {@code key.jump -> key.keyboard.space}.
	 * Entries for mappings this game does not have are kept, so the profile survives other versions.
	 */
	public final Map<String, String> keys = new LinkedHashMap<String, String>();
	/** Mod id -> that mod's state for this profile, as a {@link Json} tree. */
	public final Map<String, Object> extensions = new LinkedHashMap<String, Object>();

	public Profile(final String name) {
		this.name = name;
	}

	public Profile copy(final String newName) {
		Profile copy = new Profile(newName);
		copy.keys.putAll(this.keys);
		for (Map.Entry<String, Object> extension : this.extensions.entrySet()) {
			copy.extensions.put(extension.getKey(), Json.parse(Json.write(extension.getValue())));
		}

		return copy;
	}
}
