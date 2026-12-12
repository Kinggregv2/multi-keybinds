package dev.keybindmods.keybindprofiles.mixin;

import dev.keybindmods.keybindprofiles.KeybindProfiles;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
	@Inject(method = "<init>", at = @At("RETURN"))
	private void keybindprofiles$started(final CallbackInfo ci) {
		KeybindProfiles.onClientStarted();
	}

	@Inject(method = "tick", at = @At("TAIL"))
	private void keybindprofiles$tick(final CallbackInfo ci) {
		KeybindProfiles.tick();
	}
}
