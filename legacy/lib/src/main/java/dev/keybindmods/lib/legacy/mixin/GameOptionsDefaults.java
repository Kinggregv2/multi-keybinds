package dev.keybindmods.lib.legacy.mixin;

import dev.keybindmods.lib.legacy.McKeys;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.KeyBinding;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Versions before 1.7 do not remember default keys; note them before options.txt is read. */
@Mixin(GameOptions.class)
public abstract class GameOptionsDefaults {
	@Shadow
	public KeyBinding[] keyBindings;

	@Inject(method = "load", at = @At("HEAD"))
	private void keybindmodslib$rememberDefaults(final CallbackInfo ci) {
		McKeys.rememberDefaults(this.keyBindings);
	}
}
