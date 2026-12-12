package dev.keybindmods.multikeybinds;

import dev.keybindmods.lib.mc.Mc;
import dev.keybindmods.lib.mc.SmokeTest;
import dev.keybindmods.multikeybinds.core.MultiBindManager;
import dev.keybindmods.multikeybinds.core.MultiBindsUi;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screens.Screen;

public final class MultiKeybinds implements ClientModInitializer {
	public static final String MOD_ID = "multikeybinds";

	@Override
	public void onInitializeClient() {
		MultiBindManager.init(McPlatform.INSTANCE);
	}

	/** The game finished starting: every mod has registered its key mappings by now. */
	public static void onClientStarted() {
		MultiBindManager.rebuild();
		if (SmokeTest.ENABLED) {
			MultiBindsUi screen = new MultiBindsUi(Mc.INSTANCE, McPlatform.INSTANCE);
			SmokeTest.register(screen);
			SmokeTest.register(screen.actionPicker(new dev.keybindmods.multikeybinds.core.MultiBind("key.keyboard.g")));
		}
	}

	private static int tickCounter;

	public static void tick() {
		MultiBindManager.tick();
		SmokeTest.tick(++tickCounter);
	}

	public static void openScreen(final Screen parent) {
		Mc.open(new MultiBindsUi(Mc.INSTANCE, McPlatform.INSTANCE), parent);
	}
}
