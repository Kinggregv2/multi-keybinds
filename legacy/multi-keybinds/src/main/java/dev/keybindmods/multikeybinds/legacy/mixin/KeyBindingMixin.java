package dev.keybindmods.multikeybinds.legacy.mixin;

import dev.keybindmods.lib.legacy.KeyCodes;
import dev.keybindmods.multikeybinds.core.MultiBindManager;
import dev.keybindmods.multikeybinds.legacy.MultiKeybindsLegacy;
import net.minecraft.client.options.KeyBinding;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyBinding.class)
public abstract class KeyBindingMixin {
	@Inject(method = "click", at = @At("TAIL"))
	private static void multikeybinds$click(final int key, final CallbackInfo ci) {
		if (MultiKeybindsLegacy.isStarted()) {
			MultiBindManager.onClick(KeyCodes.name(key));
		}
	}

	@Inject(method = "set", at = @At("TAIL"))
	private static void multikeybinds$set(final int key, final boolean state, final CallbackInfo ci) {
		if (MultiKeybindsLegacy.isStarted()) {
			MultiBindManager.onSet(KeyCodes.name(key), state);
		}
	}

	//? if >=1.9 {
	@Inject(method = "setAll", at = @At("TAIL"))
	private static void multikeybinds$setAll(final CallbackInfo ci) {
		if (MultiKeybindsLegacy.isStarted()) {
			MultiBindManager.onSetAll();
		}
	}
	//?}

	@Inject(method = "releaseAll", at = @At("TAIL"))
	private static void multikeybinds$releaseAll(final CallbackInfo ci) {
		if (MultiKeybindsLegacy.isStarted()) {
			MultiBindManager.onReleaseAll();
		}
	}
}
