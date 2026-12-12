package dev.keybindmods.keybindprofiles;

import com.mojang.blaze3d.platform.InputConstants;
import dev.keybindmods.keybindprofiles.core.Platform;
import dev.keybindmods.lib.mc.Mc;
import dev.keybindmods.lib.mc.McKeys;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.KeyMapping;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** {@link Platform} for this Minecraft version. */
final class McPlatform implements Platform {
	static final McPlatform INSTANCE = new McPlatform();
	private static final Logger LOGGER = LoggerFactory.getLogger(KeybindProfiles.MOD_ID);

	private McPlatform() {
	}

	@Override
	public File configDir() {
		return Mc.configDir();
	}

	@Override
	public List<Object> mappings() {
		List<Object> mappings = new ArrayList<Object>();
		for (KeyMapping mapping : Mc.client().options.keyMappings) {
			if (!KeybindProfiles.isOwnKey(mapping)) {
				mappings.add(mapping);
			}
		}

		return mappings;
	}

	@Override
	public String id(final Object mapping) {
		return ((KeyMapping)mapping).getName();
	}

	@Override
	public String boundKey(final Object mapping) {
		return ((KeyMapping)mapping).saveString();
	}

	@Override
	public String defaultKey(final Object mapping) {
		return ((KeyMapping)mapping).getDefaultKey().getName();
	}

	@Override
	public boolean hasKey(final String key) {
		return Mc.key(key) != null;
	}

	@Override
	public boolean setBoundKey(final Object mapping, final String key) {
		InputConstants.Key parsed = Mc.key(key);
		if (parsed == null) {
			return false;
		}

		((KeyMapping)mapping).setKey(parsed);
		return true;
	}

	@Override
	public void beforeApply() {
		KeyMapping.releaseAll();
	}

	@Override
	public void afterApply() {
		KeyMapping.resetMapping();
		Mc.client().options.save();
		if (Mc.screen() == null) {
			// Pick held keys back up under the new binds so movement is not interrupted.
			McKeys.setAll();
		}
	}

	@Override
	public void warn(final String message, final Throwable error) {
		LOGGER.warn(message, error);
	}
}
