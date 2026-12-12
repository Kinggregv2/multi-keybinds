package dev.keybindmods.keybindprofiles.mixin;

import dev.keybindmods.keybindprofiles.KeybindProfiles;
import dev.keybindmods.keybindprofiles.core.ProfileManager;
import dev.keybindmods.lib.mc.Mc;
import dev.keybindmods.lib.mc.McButtons;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds the "Profile: ..." button to the key binds screen. */
@Mixin(Screen.class)
public abstract class ScreenMixin {
	//? if >=1.21.11 {
	@Inject(method = "init(II)V", at = @At("TAIL"))
	private void keybindprofiles$init(final int width, final int height, final CallbackInfo ci) {
	//?} else {
	/*@Inject(method = "init(Lnet/minecraft/client/Minecraft;II)V", at = @At("TAIL"))
	private void keybindprofiles$init(final net.minecraft.client.Minecraft minecraft, final int width, final int height, final CallbackInfo ci) {
	*///?}
		Screen screen = (Screen)(Object)this;
		if (McButtons.isKeyBindsScreen(screen) && ProfileManager.isReady()) {
			McButtons.add(screen, -8, 6, 100, KeybindProfiles.buttonLabel(), Mc.INSTANCE.translate("keybindprofiles.open.tooltip"),
				() -> KeybindProfiles.openScreen(screen));
		}
	}
}
