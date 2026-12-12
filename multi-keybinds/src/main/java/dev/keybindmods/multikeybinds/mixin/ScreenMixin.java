package dev.keybindmods.multikeybinds.mixin;

import dev.keybindmods.lib.mc.McButtons;
import dev.keybindmods.lib.mc.Mc;
import dev.keybindmods.multikeybinds.MultiKeybinds;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds the "Multi Keybinds..." button to the key binds screen. */
@Mixin(Screen.class)
public abstract class ScreenMixin {
	//? if >=1.21.11 {
	@Inject(method = "init(II)V", at = @At("TAIL"))
	private void multikeybinds$init(final int width, final int height, final CallbackInfo ci) {
	//?} else {
	/*@Inject(method = "init(Lnet/minecraft/client/Minecraft;II)V", at = @At("TAIL"))
	private void multikeybinds$init(final net.minecraft.client.Minecraft minecraft, final int width, final int height, final CallbackInfo ci) {
	*///?}
		Screen screen = (Screen)(Object)this;
		if (McButtons.isKeyBindsScreen(screen)) {
			McButtons.add(screen, 8, 6, 100, Mc.INSTANCE.translate("multikeybinds.open"), Mc.INSTANCE.translate("multikeybinds.open.tooltip"),
				() -> MultiKeybinds.openScreen(screen));
		}
	}
}
