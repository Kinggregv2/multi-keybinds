package dev.keybindmods.multikeybinds.api;

import com.google.gson.JsonElement;
import dev.keybindmods.multikeybinds.MultiBindManager;
import org.jspecify.annotations.Nullable;

/** Stable entry points for other mods (used by Keybind Profiles to store multi keybinds per profile). */
public final class MultiKeybindsApi {
	private MultiKeybindsApi() {
	}

	/** A snapshot of every multi keybind. */
	public static JsonElement exportState() {
		return MultiBindManager.toJson();
	}

	/** Replaces every multi keybind with a snapshot from {@link #exportState()}; {@code null} clears them. */
	public static void importState(@Nullable final JsonElement state) {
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
