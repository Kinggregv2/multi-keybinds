package dev.keybindmods.multikeybinds.legacy;

import dev.keybindmods.lib.Log;
import dev.keybindmods.lib.legacy.KeyCodes;
import dev.keybindmods.lib.legacy.Mc;
import dev.keybindmods.lib.legacy.McKeys;
import dev.keybindmods.multikeybinds.core.Platform;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.options.KeyBinding;

/** {@link Platform} for versions before 1.14. */
public final class LegacyPlatform implements Platform {
	public static final LegacyPlatform INSTANCE = new LegacyPlatform();

	private LegacyPlatform() {
	}

	@Override
	public File configDir() {
		return Mc.configDir();
	}

	@Override
	public Object mapping(final String id) {
		return McKeys.get(id);
	}

	@Override
	public String boundKey(final Object mapping) {
		return McKeys.boundKey((KeyBinding)mapping);
	}

	@Override
	public void click(final Object mapping) {
		McKeys.click((KeyBinding)mapping);
	}

	@Override
	public void setDown(final Object mapping, final boolean down) {
		McKeys.setDown((KeyBinding)mapping, down);
	}

	@Override
	public boolean isToggle(final Object mapping) {
		return false;
	}

	@Override
	public boolean isKeyboardKeyDown(final String key) {
		Integer code = KeyCodes.code(key);
		return code != null && McKeys.isKeyboardKeyDown(code);
	}

	@Override
	public boolean isScreenOpen() {
		return Mc.screen() != null;
	}

	@Override
	public void warn(final String message, final Throwable error) {
		Log.warn(MultiKeybindsLegacy.MOD_ID, message, error);
	}

	@Override
	public List<Action> actions() {
		KeyBinding[] bindings = Mc.client().options.keyBindings.clone();
		if (McKeys.sortable()) {
			Arrays.sort(bindings);
		}
		List<Action> actions = new ArrayList<Action>();
		for (KeyBinding binding : bindings) {
			actions.add(new Action(McKeys.name(binding), Mc.INSTANCE.translate(McKeys.name(binding)), McKeys.categoryName(binding)));
		}

		return actions;
	}
}
