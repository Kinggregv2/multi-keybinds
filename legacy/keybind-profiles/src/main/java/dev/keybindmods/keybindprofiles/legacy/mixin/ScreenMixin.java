package dev.keybindmods.keybindprofiles.legacy.mixin;

import dev.keybindmods.keybindprofiles.core.ProfileManager;
import dev.keybindmods.keybindprofiles.legacy.KeybindProfilesLegacy;
import dev.keybindmods.lib.legacy.McButtons;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds the "Profile: ..." button to the controls screen. */
@Mixin(Screen.class)
public abstract class ScreenMixin {
	@Inject(method = "init(Lnet/minecraft/client/Minecraft;II)V", at = @At("TAIL"))
	private void keybindprofiles$init(final Minecraft minecraft, final int width, final int height, final CallbackInfo ci) {
		Screen screen = (Screen)(Object)this;
		if (McButtons.isKeyBindsScreen(screen) && ProfileManager.isReady()) {
			McButtons.add(screen, -8, 6, 100, KeybindProfilesLegacy.buttonLabel(), () -> KeybindProfilesLegacy.openScreen(screen));
		}
	}
}
