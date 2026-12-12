package dev.keybindmods.multikeybinds;

import com.mojang.blaze3d.platform.InputConstants;
import dev.keybindmods.lib.Log;
import dev.keybindmods.lib.mc.Mc;
import dev.keybindmods.lib.mc.McKeys;
import dev.keybindmods.multikeybinds.core.Platform;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.KeyMapping;

/** {@link Platform} for this Minecraft version. */
public final class McPlatform implements Platform {
	public static final McPlatform INSTANCE = new McPlatform();

	private McPlatform() {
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
		return McKeys.boundKey((KeyMapping)mapping).getName();
	}

	@Override
	public void click(final Object mapping) {
		McKeys.click((KeyMapping)mapping);
	}

	@Override
	public void setDown(final Object mapping, final boolean down) {
		McKeys.setDown((KeyMapping)mapping, down);
	}

	@Override
	public boolean isToggle(final Object mapping) {
		return McKeys.isToggle((KeyMapping)mapping);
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
		Log.warn(MultiKeybinds.MOD_ID, message, error);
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
