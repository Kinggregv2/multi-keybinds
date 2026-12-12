package dev.keybindmods.lib.mc;

import com.mojang.blaze3d.platform.InputConstants;
import dev.keybindmods.lib.Host;
import dev.keybindmods.lib.UiScreen;
import java.io.File;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;

/** The Minecraft-version-specific bits both mods share. */
public final class Mc implements Host {
	public static final Mc INSTANCE = new Mc();

	private Mc() {
	}

	public static Minecraft client() {
		return Minecraft.getInstance();
	}

	public static File configDir() {
		return FabricLoader.getInstance().getConfigDir().toFile();
	}

	public static Screen screen() {
		//? if >=26.1 {
		return client().gui.screen();
		//?} else
		/*return client().screen;*/
	}

	public static void setScreen(final Screen screen) {
		//? if >=26.1 {
		client().gui.setScreen(screen);
		//?} else
		/*client().setScreen(screen);*/
	}

	/** Shows a short message above the hotbar. */
	public static void showOverlay(final String text) {
		//? if >=26.1 {
		client().gui.hud.setOverlayMessage(net.minecraft.network.chat.Component.literal(text), false);
		//?} else
		/*client().gui.setOverlayMessage(net.minecraft.network.chat.Component.literal(text), false);*/
	}

	// ---------------------------------------------------------------- keys

	/** The key with this version-neutral name, or {@code null} if this version has none. */
	public static InputConstants.Key key(final String name) {
		try {
			return InputConstants.getKey(name);
		} catch (RuntimeException e) {
			return null;
		}
	}

	public static String keyName(final InputConstants.Key key) {
		return key.getName();
	}

	// ---------------------------------------------------------------- Host

	@Override
	public String translate(final String key, final Object... args) {
		return I18n.get(key, args);
	}

	@Override
	public boolean hasTranslation(final String key) {
		return !I18n.get(key).equals(key);
	}

	@Override
	public String keyDisplayName(final String name) {
		InputConstants.Key key = key(name);
		if (key == null) {
			String shortName = name.substring(name.lastIndexOf('.') + 1);
			return shortName.isEmpty() ? name : shortName.toUpperCase(java.util.Locale.ROOT) + "?";
		}

		return key.getDisplayName().getString();
	}

	@Override
	public void open(final UiScreen screen) {
		setScreen(new UiAdapter(screen, screen()));
	}

	/** Shows {@code screen}, coming back to {@code parent} when it closes. */
	public static void open(final UiScreen screen, final Screen parent) {
		setScreen(new UiAdapter(screen, parent));
	}

	@Override
	public void close(final UiScreen screen) {
		Screen current = screen();
		if (current instanceof UiAdapter && ((UiAdapter)current).ui == screen) {
			setScreen(((UiAdapter)current).parent);
		}
	}
}
