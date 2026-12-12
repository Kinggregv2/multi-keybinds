package dev.keybindmods.multikeybinds.mixin;

import dev.keybindmods.multikeybinds.MultiKeybinds;
import dev.keybindmods.multikeybinds.core.MultiBindManager;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
	@Inject(method = "<init>", at = @At("RETURN"))
	private void multikeybinds$started(final CallbackInfo ci) {
		MultiKeybinds.onClientStarted();
	}

	@Inject(method = "tick", at = @At("HEAD"))
	private void multikeybinds$tick(final CallbackInfo ci) {
		MultiBindManager.tick();
	}
}
