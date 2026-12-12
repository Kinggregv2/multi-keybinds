package dev.keybindmods.lib.mixin;

import dev.keybindmods.lib.Lang;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//? if >=1.16 {
import net.minecraft.client.resources.language.ClientLanguage;
//?} else
/*import net.minecraft.client.resources.language.Locale;*/

/** Shows the mods' own texts when the game has not loaded their language files (no Fabric API). */
//? if >=1.16 {
@Mixin(ClientLanguage.class)
//?} else
/*@Mixin(Locale.class)*/
public abstract class LanguageFallback {
	@Inject(method = "has", at = @At("RETURN"), cancellable = true)
	private void keybindmodslib$has(final String key, final CallbackInfoReturnable<Boolean> cir) {
		if (!cir.getReturnValueZ() && Lang.get(key) != null) {
			cir.setReturnValue(true);
		}
	}

	//? if >=1.19.4 {
	@Inject(method = "getOrDefault(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;", at = @At("RETURN"), cancellable = true)
	private void keybindmodslib$get(final String key, final String fallback, final CallbackInfoReturnable<String> cir) {
		String own = Lang.get(key);
		if (own != null && fallback.equals(cir.getReturnValue())) {
			cir.setReturnValue(own);
		}
	}
	//?} else if >=1.16 {
	/*@Inject(method = "getOrDefault(Ljava/lang/String;)Ljava/lang/String;", at = @At("RETURN"), cancellable = true)
	private void keybindmodslib$get(final String key, final CallbackInfoReturnable<String> cir) {
		String own = Lang.get(key);
		if (own != null && key.equals(cir.getReturnValue())) {
			cir.setReturnValue(own);
		}
	}
	*///?} else {
	/*@Inject(method = "get", at = @At("RETURN"), cancellable = true)
	private void keybindmodslib$get(final String key, final Object[] args, final CallbackInfoReturnable<String> cir) {
		String own = Lang.get(key);
		if (own != null && cir.getReturnValue() != null && cir.getReturnValue().startsWith(key)) {
			cir.setReturnValue(Lang.format(key, args));
		}
	}
	*///?}
}
