package dev.keybindmods.keybindprofiles.legacy;

import dev.keybindmods.keybindprofiles.core.Profile;
import dev.keybindmods.keybindprofiles.core.ProfileManager;
import dev.keybindmods.keybindprofiles.core.ProfilesUi;
import dev.keybindmods.lib.Lang;
import dev.keybindmods.lib.legacy.KeyCodes;
import dev.keybindmods.lib.legacy.Mc;
import dev.keybindmods.lib.legacy.McKeys;
import dev.keybindmods.lib.legacy.SmokeTest;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.options.KeyBinding;

/** Keybind Profiles on versions before 1.14. Started from the first client tick (no entrypoint needed). */
public final class KeybindProfilesLegacy {
	public static final String MOD_ID = "keybindprofiles";
	private static final String CATEGORY = "key.category.keybindprofiles.main";

	static KeyBinding nextKey;
	static KeyBinding previousKey;
	static KeyBinding openKey;
	private static boolean started;
	private static int tickCounter;

	private KeybindProfilesLegacy() {
	}

	/** This mod's own hotkeys stay the same in every profile, so you can always switch back. */
	public static boolean isOwnKey(final KeyBinding binding) {
		return binding == nextKey || binding == previousKey || binding == openKey;
	}

	/** This mod's hotkeys, unbound by default; added to the options' key list by a mixin. */
	public static KeyBinding[] ownKeys() {
		if (nextKey == null) {
			Lang.register(MOD_ID);
			nextKey = McKeys.newBinding("key.keybindprofiles.next", CATEGORY);
			previousKey = McKeys.newBinding("key.keybindprofiles.previous", CATEGORY);
			openKey = McKeys.newBinding("key.keybindprofiles.open", CATEGORY);
		}

		return new KeyBinding[] {nextKey, previousKey, openKey};
	}

	public static boolean isStarted() {
		return started;
	}

	private static void onClientStarted() {
		ownKeys();
		ProfileManager.init(LegacyPlatform.INSTANCE);
		SmokeTest.register(new ProfilesUi(Mc.INSTANCE));
		SmokeTest.check(KeybindProfilesLegacy::checkProfiles);
	}

	/** Smoke test: switching profiles swaps key binds, and keys from other versions survive. */
	private static String checkProfiles() {
		KeyBinding jump = McKeys.get("key.jump");
		String original = McKeys.boundKey(jump);
		Profile start = ProfileManager.active();
		start.keys.put("key.from.another.version", "key.keyboard.f24");
		Profile test = ProfileManager.create("Smoke test");
		if (test == null) {
			return "could not create a profile";
		}

		McKeys.setCode(jump, KeyCodes.code("key.keyboard.h"));
		KeyBinding.resetMapping();
		ProfileManager.syncActive();
		ProfileManager.switchTo(start);
		String afterBack = McKeys.boundKey(jump);
		ProfileManager.switchTo(test);
		String afterTest = McKeys.boundKey(jump);
		ProfileManager.switchTo(start);
		ProfileManager.delete(test);
		boolean kept = "key.keyboard.f24".equals(ProfileManager.active().keys.get("key.from.another.version"));
		ProfileManager.active().keys.remove("key.from.another.version");
		ProfileManager.syncActive();
		if (!original.equals(afterBack)) {
			return "switching back gave jump " + afterBack + " instead of " + original;
		}

		if (!"key.keyboard.h".equals(afterTest)) {
			return "the test profile gave jump " + afterTest + " instead of key.keyboard.h";
		}

		return kept ? null : "a key mapping from another version was dropped";
	}

	public static void openScreen(final Screen parent) {
		Mc.open(new ProfilesUi(Mc.INSTANCE), parent);
	}

	public static String buttonLabel() {
		return Mc.INSTANCE.translate("keybindprofiles.open", ProfileManager.active().name);
	}

	/** Called at the end of every client tick. */
	public static void tick() {
		if (!started) {
			started = true;
			onClientStarted();
		}

		SmokeTest.tick(++tickCounter);
		if (nextKey == null || !ProfileManager.isReady()) {
			return;
		}

		int direction = 0;
		while (nextKey.consumeClick()) {
			direction++;
		}

		while (previousKey.consumeClick()) {
			direction--;
		}

		boolean open = false;
		while (openKey.consumeClick()) {
			open = true;
		}

		if (direction != 0) {
			Profile profile = ProfileManager.cycle(Integer.signum(direction));
			if (profile != null) {
				Mc.showOverlay(Mc.INSTANCE.translate("keybindprofiles.switched", profile.name));
			}
		}

		if (open && Mc.screen() == null) {
			openScreen(null);
		}
	}
}
