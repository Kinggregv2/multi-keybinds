package dev.keybindmods.keybindprofiles.legacy.mixin;

import dev.keybindmods.keybindprofiles.legacy.KeybindProfilesLegacy;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
	@Inject(method = "tick", at = @At("TAIL"))
	private void keybindprofiles$tick(final CallbackInfo ci) {
		KeybindProfilesLegacy.tick();
	}
}
