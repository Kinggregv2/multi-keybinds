package dev.keybindmods.keybindprofiles;

import com.mojang.blaze3d.platform.InputConstants;
import dev.keybindmods.keybindprofiles.screen.ProfilesScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class KeybindProfiles implements ClientModInitializer {
	public static final String MOD_ID = "keybindprofiles";

	private static KeyMapping nextKey;
	private static KeyMapping previousKey;
	private static KeyMapping openKey;

	/** This mod's own hotkeys stay the same in every profile, so you can always switch back. */
	public static boolean isOwnKey(final KeyMapping mapping) {
		return mapping == nextKey || mapping == previousKey || mapping == openKey;
	}

	@Override
	public void onInitializeClient() {
		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));
		int unbound = InputConstants.UNKNOWN.getValue();
		nextKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.keybindprofiles.next", unbound, category));
		previousKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.keybindprofiles.previous", unbound, category));
		openKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.keybindprofiles.open", unbound, category));

		ClientLifecycleEvents.CLIENT_STARTED.register(minecraft -> ProfileManager.init());
		ClientLifecycleEvents.CLIENT_STOPPING.register(minecraft -> ProfileManager.syncActive());
		ClientTickEvents.END_CLIENT_TICK.register(KeybindProfiles::tick);

		ScreenEvents.AFTER_INIT.register((minecraft, screen, width, height) -> {
			if (screen instanceof KeyBindsScreen && ProfileManager.isReady()) {
				Screens.getWidgets(screen).add(
					Button.builder(
							Component.translatable("keybindprofiles.open", ProfileManager.active().name),
							button -> minecraft.gui.setScreen(new ProfilesScreen(screen, button))
						)
						.bounds(width - 108, 6, 100, 20)
						.tooltip(Tooltip.create(Component.translatable("keybindprofiles.open.tooltip")))
						.build()
				);
			}
		});
	}

	private static void tick(final Minecraft minecraft) {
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
				minecraft.gui.hud.setOverlayMessage(Component.translatable("keybindprofiles.switched", profile.name), false);
			}
		}

		if (open && minecraft.gui.screen() == null && ProfileManager.isReady()) {
			minecraft.gui.setScreen(new ProfilesScreen(null, null));
		}
	}
}
