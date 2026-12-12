package dev.keybindmods.multikeybinds;

import com.mojang.blaze3d.platform.InputConstants;
import dev.keybindmods.lib.mc.Mc;
import dev.keybindmods.lib.mc.McKeys;
import dev.keybindmods.multikeybinds.core.Platform;
import dev.keybindmods.multikeybinds.mixin.KeyMappingAccessor;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.ToggleKeyMapping;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** {@link Platform} for this Minecraft version. */
public final class McPlatform implements Platform {
	public static final McPlatform INSTANCE = new McPlatform();
	private static final Logger LOGGER = LoggerFactory.getLogger(MultiKeybinds.MOD_ID);

	private McPlatform() {
	}

	@Override
	public File configDir() {
		return Mc.configDir();
	}

	@Override
	public Object mapping(final String id) {
		return KeyMapping.get(id);
	}

	@Override
	public String boundKey(final Object mapping) {
		return ((KeyMappingAccessor)mapping).multikeybinds$getKey().getName();
	}

	@Override
	public void click(final Object mapping) {
		KeyMappingAccessor accessor = (KeyMappingAccessor)mapping;
		accessor.multikeybinds$setClickCount(accessor.multikeybinds$getClickCount() + 1);
	}

	@Override
	public void setDown(final Object mapping, final boolean down) {
		((KeyMapping)mapping).setDown(down);
	}

	@Override
	public boolean isToggle(final Object mapping) {
		return mapping instanceof ToggleKeyMapping;
	}

	@Override
	public boolean isKeyboardKeyDown(final String key) {
		InputConstants.Key parsed = Mc.key(key);
		return parsed != null && McKeys.isKeyboardKeyDown(parsed);
	}

	@Override
	public boolean isScreenOpen() {
		return Mc.screen() != null;
	}

	@Override
	public void warn(final String message, final Throwable error) {
		LOGGER.warn(message, error);
	}

	@Override
	public List<Action> actions() {
		KeyMapping[] mappings = Mc.client().options.keyMappings.clone();
		Arrays.sort(mappings);
		List<Action> actions = new ArrayList<Action>();
		for (KeyMapping mapping : mappings) {
			actions.add(new Action(mapping.getName(), Mc.INSTANCE.translate(mapping.getName()), McKeys.categoryName(mapping)));
		}

		return actions;
	}
}
