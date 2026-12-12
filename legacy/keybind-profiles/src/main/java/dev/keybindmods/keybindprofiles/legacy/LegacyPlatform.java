package dev.keybindmods.keybindprofiles.legacy;

import dev.keybindmods.keybindprofiles.core.Platform;
import dev.keybindmods.lib.Log;
import dev.keybindmods.lib.legacy.KeyCodes;
import dev.keybindmods.lib.legacy.Mc;
import dev.keybindmods.lib.legacy.McKeys;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.options.KeyBinding;

/** {@link Platform} for versions before 1.14. */
final class LegacyPlatform implements Platform {
	static final LegacyPlatform INSTANCE = new LegacyPlatform();

	private LegacyPlatform() {
	}

	@Override
	public File configDir() {
		return Mc.configDir();
	}

	@Override
	public List<Object> mappings() {
		List<Object> mappings = new ArrayList<Object>();
		for (KeyBinding binding : Mc.client().options.keyBindings) {
			if (!KeybindProfilesLegacy.isOwnKey(binding)) {
				mappings.add(binding);
			}
		}

		return mappings;
	}

	@Override
	public String id(final Object mapping) {
		return McKeys.name((KeyBinding)mapping);
	}

	@Override
	public String boundKey(final Object mapping) {
		return McKeys.boundKey((KeyBinding)mapping);
	}

	@Override
	public String defaultKey(final Object mapping) {
		return KeyCodes.name(McKeys.defaultCode((KeyBinding)mapping));
	}

	@Override
	public boolean hasKey(final String key) {
		return KeyCodes.code(key) != null;
	}

	@Override
	public boolean setBoundKey(final Object mapping, final String key) {
		Integer code = KeyCodes.code(key);
		if (code == null) {
			return false;
		}

		McKeys.setCode((KeyBinding)mapping, code);
		return true;
	}

	@Override
	public void beforeApply() {
		KeyBinding.releaseAll();
	}

	@Override
	public void afterApply() {
		KeyBinding.resetMapping();
		Mc.client().options.save();
		if (Mc.screen() == null) {
			// Pick held keys back up under the new binds so movement is not interrupted.
			McKeys.setAll();
		}
	}

	@Override
	public void warn(final String message, final Throwable error) {
		Log.warn(KeybindProfilesLegacy.MOD_ID, message, error);
	}
}
