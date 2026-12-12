package dev.keybindmods.lib.legacy.mixin;

import dev.keybindmods.lib.legacy.McButtons;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Runs the action of buttons added with {@link McButtons#add}; vanilla screens would treat them as their own. */
@Mixin(Screen.class)
public abstract class ScreenMixin {
	//? if <1.13 {
	@Inject(method = "buttonClicked", at = @At("HEAD"), cancellable = true)
	private void keybindmodslib$buttonClicked(final ButtonWidget button, final CallbackInfo ci) {
		if (button instanceof McButtons.ActionButton) {
			ci.cancel();
			((McButtons.ActionButton)button).onPress.run();
		}
	}
	//?}
}
