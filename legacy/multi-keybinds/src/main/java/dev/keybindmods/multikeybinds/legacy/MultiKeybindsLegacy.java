package dev.keybindmods.multikeybinds.legacy;

import dev.keybindmods.lib.Lang;
import dev.keybindmods.lib.legacy.KeyCodes;
import dev.keybindmods.lib.legacy.Mc;
import dev.keybindmods.lib.legacy.McKeys;
import dev.keybindmods.lib.legacy.SmokeTest;
import dev.keybindmods.multikeybinds.core.MultiBind;
import dev.keybindmods.multikeybinds.core.MultiBindManager;
import dev.keybindmods.multikeybinds.core.MultiBindsUi;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.options.KeyBinding;

/** Multi Keybinds on versions before 1.14. Started from the first client tick (no entrypoint needed). */
public final class MultiKeybindsLegacy {
	public static final String MOD_ID = "multikeybinds";
	private static boolean started;
	private static int tickCounter;

	private MultiKeybindsLegacy() {
	}

	private static void onClientStarted() {
		Lang.register(MOD_ID);
		MultiBindManager.init(LegacyPlatform.INSTANCE);
		MultiBindManager.rebuild();
		if (SmokeTest.ENABLED) {
			MultiBindsUi screen = new MultiBindsUi(Mc.INSTANCE, LegacyPlatform.INSTANCE);
			SmokeTest.register(screen);
			SmokeTest.register(screen.actionPicker(new MultiBind("key.keyboard.g")));
			SmokeTest.check(MultiKeybindsLegacy::checkTrigger);
		}
	}

	public static boolean isStarted() {
		return started;
	}

	public static void tick() {
		if (!started) {
			started = true;
			onClientStarted();
		}

		MultiBindManager.tick();
		SmokeTest.tick(++tickCounter);
	}

	/** Smoke test: a multi keybind on G presses jump and attack when G goes down, and lets go when it comes up. */
	private static String checkTrigger() {
		MultiBind bind = new MultiBind("key.keyboard.g");
		bind.actions.add(new MultiBind.Step("key.jump", 0));
		bind.actions.add(new MultiBind.Step("key.attack", 0));
		MultiBindManager.binds().add(bind);
		MultiBindManager.rebuild();
		KeyBinding jump = McKeys.get("key.jump");
		KeyBinding attack = McKeys.get("key.attack");
		while (jump.consumeClick()) {
			// clear earlier presses
		}

		int g = KeyCodes.code("key.keyboard.g");
		KeyBinding.set(g, true);
		KeyBinding.click(g);
		boolean down = McKeys.isDown(jump) && McKeys.isDown(attack);
		boolean clicked = jump.consumeClick();
		KeyBinding.set(g, false);
		boolean released = !McKeys.isDown(jump) && !McKeys.isDown(attack);
		MultiBindManager.binds().remove(bind);
		MultiBindManager.rebuild();
		if (!down) {
			return "jump/attack not held while G is down";
		}

		if (!clicked) {
			return "jump not clicked when G was pressed";
		}

		return released ? null : "jump/attack still held after G was let go";
	}

	public static void openScreen(final Screen parent) {
		Mc.open(new MultiBindsUi(Mc.INSTANCE, LegacyPlatform.INSTANCE), parent);
	}
}
