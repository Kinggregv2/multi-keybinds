package dev.keybindmods.keybindprofiles.mixin;

import dev.keybindmods.keybindprofiles.ProfileManager;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Options.class)
public abstract class OptionsMixin {
	/** Key binds are written to options.txt here, so keep the active profile in step with them. */
	@Inject(method = "save", at = @At("TAIL"))
	private void keybindprofiles$save(final CallbackInfo ci) {
		ProfileManager.syncActive();
	}
}
