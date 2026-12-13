package dev.keybindmods.multikeybinds.legacy.mixin;

import dev.keybindmods.lib.legacy.Mc;
import dev.keybindmods.lib.legacy.McButtons;
import dev.keybindmods.multikeybinds.legacy.MultiKeybindsLegacy;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds the "Multi Keybinds..." button to the controls screen. */
@Mixin(Screen.class)
public abstract class ScreenMixin {
	@Inject(method = "init(Lnet/minecraft/client/Minecraft;II)V", at = @At("TAIL"))
	private void multikeybinds$init(final Minecraft minecraft, final int width, final int height, final CallbackInfo ci) {
		Screen screen = (Screen)(Object)this;
		if (MultiKeybindsLegacy.isStarted() && McButtons.isKeyBindsScreen(screen)) {
			McButtons.add(screen, 8, 6, 100, Mc.INSTANCE.translate("multikeybinds.open"), () -> MultiKeybindsLegacy.openScreen(screen));
		}
	}
}
