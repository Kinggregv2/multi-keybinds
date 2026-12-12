package dev.keybindmods.lib.legacy.mixin;

import dev.keybindmods.lib.Lang;
import net.minecraft.client.resource.language.Locale;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Shows the mods' own texts; these versions only read .lang files from resource packs. */
@Mixin(Locale.class)
public abstract class LanguageFallback {
	@Inject(method = "hasTranslation", at = @At("RETURN"), cancellable = true)
	private void keybindmodslib$has(final String key, final CallbackInfoReturnable<Boolean> cir) {
		if (!cir.getReturnValueZ() && Lang.get(key) != null) {
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "getTranslationOrKey", at = @At("RETURN"), cancellable = true)
	private void keybindmodslib$get(final String key, final CallbackInfoReturnable<String> cir) {
		String own = Lang.get(key);
		if (own != null && key.equals(cir.getReturnValue())) {
			cir.setReturnValue(own);
		}
	}
}
