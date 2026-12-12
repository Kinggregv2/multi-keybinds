package dev.keybindmods.lib.legacy;

import dev.keybindmods.lib.Host;
import dev.keybindmods.lib.Lang;
import dev.keybindmods.lib.UiScreen;
import java.io.File;
import java.util.Locale;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.options.GameOptions;

/** The Minecraft-version-specific bits both mods share, for versions before 1.14. */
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
		return client().screen;
	}

	public static void setScreen(final Screen screen) {
		client().openScreen(screen);
	}

	/** Shows a short message above the hotbar. */
	public static void showOverlay(final String text) {
		//? if >=1.6 {
		client().gui.setOverlayMessage(text, false);
		//?} else
		/*client().gui.getChat().addMessage(text);*/
	}

	// ---------------------------------------------------------------- Host

	@Override
	public String translate(final String key, final Object... args) {
		//? if >=1.6 {
		String text = net.minecraft.client.resource.language.I18n.translate(key, args);
		//?} else
		/*String text = net.minecraft.locale.I18n.translate(key, args);*/
		return text.equals(key) && Lang.get(key) != null ? Lang.format(key, args) : text;
	}

	@Override
	public boolean hasTranslation(final String key) {
		return !this.translate(key).equals(key);
	}

	@Override
	public String keyDisplayName(final String name) {
		Integer code = KeyCodes.code(name);
		if (code == null) {
			String shortName = name.substring(name.lastIndexOf('.') + 1);
			return shortName.isEmpty() ? name : shortName.toUpperCase(Locale.ROOT) + "?";
		}

		return GameOptions.getKeyName(code);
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
