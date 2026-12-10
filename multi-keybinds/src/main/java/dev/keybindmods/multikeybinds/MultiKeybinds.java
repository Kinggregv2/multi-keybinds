package dev.keybindmods.multikeybinds;

import dev.keybindmods.multikeybinds.screen.MultiBindsScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.network.chat.Component;

public final class MultiKeybinds implements ClientModInitializer {
	public static final String MOD_ID = "multikeybinds";

	@Override
	public void onInitializeClient() {
		MultiBindManager.load();

		// Other mods register their key mappings during init, so resolve action names once everything is loaded.
		ClientLifecycleEvents.CLIENT_STARTED.register(minecraft -> MultiBindManager.rebuild());

		ScreenEvents.AFTER_INIT.register((minecraft, screen, width, height) -> {
			if (screen instanceof KeyBindsScreen) {
				Screens.getWidgets(screen).add(
					Button.builder(Component.translatable("multikeybinds.open"), button -> minecraft.gui.setScreen(new MultiBindsScreen(screen)))
						.bounds(8, 6, 100, 20)
						.tooltip(Tooltip.create(Component.translatable("multikeybinds.open.tooltip")))
						.build()
				);
			}
		});
	}
}
