package dev.keybindmods.multikeybinds.legacy.mixin;

import dev.keybindmods.multikeybinds.core.MultiBindManager;
import dev.keybindmods.multikeybinds.legacy.MultiKeybindsLegacy;
import net.minecraft.client.options.KeyBinding;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=1.13 {
/*import net.minecraft.client.render.platform.InputConstants;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
*///?} else
import dev.keybindmods.lib.legacy.KeyCodes;

@Mixin(KeyBinding.class)
public abstract class KeyBindingMixin {
	//? if >=1.13 {
	/*@Inject(method = "click", at = @At("TAIL"))
	private static void multikeybinds$click(final InputConstants.Key key, final CallbackInfo ci) {
		if (MultiKeybindsLegacy.isStarted()) {
			MultiBindManager.onClick(key.getName());
		}
	}

	@Inject(method = "set", at = @At("TAIL"))
	private static void multikeybinds$set(final InputConstants.Key key, final boolean state, final CallbackInfo ci) {
		if (MultiKeybindsLegacy.isStarted()) {
			MultiBindManager.onSet(key.getName(), state);
		}
	}

	@Inject(method = "matches", at = @At("RETURN"), cancellable = true)
	private void multikeybinds$matchesKey(final int keysym, final int scancode, final CallbackInfoReturnable<Boolean> cir) {
		if (MultiKeybindsLegacy.isStarted() && !cir.getReturnValueZ() && MultiBindManager.triggers(InputConstants.getKey(keysym, scancode).getName(), this)) {
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "matchesMouse", at = @At("RETURN"), cancellable = true)
	private void multikeybinds$matchesMouse(final int button, final CallbackInfoReturnable<Boolean> cir) {
		if (MultiKeybindsLegacy.isStarted() && !cir.getReturnValueZ() && MultiBindManager.triggers(InputConstants.Type.MOUSE.getOrCreate(button).getName(), this)) {
			cir.setReturnValue(true);
		}
	}
	*///?} else {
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
	//?}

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
