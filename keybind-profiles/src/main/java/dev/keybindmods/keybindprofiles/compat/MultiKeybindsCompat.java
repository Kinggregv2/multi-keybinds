package dev.keybindmods.keybindprofiles.compat;

import com.google.gson.JsonElement;
import dev.keybindmods.multikeybinds.api.MultiKeybindsApi;
import org.jspecify.annotations.Nullable;

/** Only loaded when Multi Keybinds is installed. */
public final class MultiKeybindsCompat {
	public static final String MOD_ID = "multikeybinds";

	private MultiKeybindsCompat() {
	}

	public static JsonElement capture() {
		return MultiKeybindsApi.exportState();
	}

	public static void apply(@Nullable final JsonElement state) {
		MultiKeybindsApi.importState(state);
	}

	public static void onChange(final Runnable listener) {
		MultiKeybindsApi.addChangeListener(listener);
	}
}
