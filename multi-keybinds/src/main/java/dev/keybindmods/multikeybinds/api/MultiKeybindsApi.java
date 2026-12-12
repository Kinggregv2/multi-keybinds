package dev.keybindmods.multikeybinds.api;

import dev.keybindmods.multikeybinds.core.MultiBindManager;

/**
 * Stable entry points for other mods (used by Keybind Profiles to store multi keybinds per profile).
 * State is a plain JSON tree: {@code Map<String, Object>}, {@code List<Object>}, {@code String},
 * {@code Number}, {@code Boolean} and {@code null}, so callers need no shared classes.
 */
public final class MultiKeybindsApi {
	private MultiKeybindsApi() {
	}

	/** A snapshot of every multi keybind. */
	public static Object exportState() {
		return MultiBindManager.toJson();
	}

	/** Replaces every multi keybind with a snapshot from {@link #exportState()}; {@code null} clears them. */
	public static void importState(final Object state) {
		try {
			MultiBindManager.fromJson(state);
		} catch (RuntimeException e) {
			MultiBindManager.fromJson(null);
		}

		MultiBindManager.changed();
	}

	/** Runs {@code listener} every time the multi keybinds change. */
	public static void addChangeListener(final Runnable listener) {
		MultiBindManager.addChangeListener(listener);
	}
}
