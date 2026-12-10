package dev.keybindmods.multikeybinds.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import dev.keybindmods.multikeybinds.MultiBindManager;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(KeyMapping.class)
public abstract class KeyMappingMixin {
	@Inject(method = "click", at = @At("TAIL"))
	private static void multikeybinds$click(final InputConstants.Key key, final CallbackInfo ci) {
		MultiBindManager.onClick(key);
	}

	@Inject(method = "set", at = @At("TAIL"))
	private static void multikeybinds$set(final InputConstants.Key key, final boolean state, final CallbackInfo ci) {
		MultiBindManager.onSet(key, state);
	}

	@Inject(method = "setAll", at = @At("TAIL"))
	private static void multikeybinds$setAll(final CallbackInfo ci) {
		MultiBindManager.onSetAll();
	}

	@Inject(method = "releaseAll", at = @At("TAIL"))
	private static void multikeybinds$releaseAll(final CallbackInfo ci) {
		MultiBindManager.onReleaseAll();
	}

	@Inject(method = "matches(Lnet/minecraft/client/input/KeyEvent;)Z", at = @At("RETURN"), cancellable = true)
	private void multikeybinds$matchesKey(final KeyEvent event, final CallbackInfoReturnable<Boolean> cir) {
		if (!cir.getReturnValueZ() && MultiBindManager.triggers(InputConstants.getKey(event), (KeyMapping)(Object)this)) {
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "matchesMouse", at = @At("RETURN"), cancellable = true)
	private void multikeybinds$matchesMouse(final MouseButtonEvent event, final CallbackInfoReturnable<Boolean> cir) {
		if (!cir.getReturnValueZ()
			&& MultiBindManager.triggers(InputConstants.Type.MOUSE.getOrCreate(event.button()), (KeyMapping)(Object)this)) {
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "matches(Lcom/mojang/blaze3d/platform/InputConstants$Key;)Z", at = @At("RETURN"), cancellable = true)
	private void multikeybinds$matchesInput(final InputConstants.Key key, final CallbackInfoReturnable<Boolean> cir) {
		if (!cir.getReturnValueZ() && MultiBindManager.triggers(key, (KeyMapping)(Object)this)) {
			cir.setReturnValue(true);
		}
	}
}
