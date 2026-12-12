package dev.keybindmods.lib.legacy.mixin;

import dev.keybindmods.lib.Lang;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Shows the mods' own texts; these versions only read .lang files from resource packs. */
//? if >=1.6 {
@Mixin(net.minecraft.client.resource.language.Locale.class)
//?} else
/*@Mixin(net.minecraft.locale.Language.class)*/
public abstract class LanguageFallback {
	@Inject(method = "translate(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;", at = @At("RETURN"), cancellable = true)
	private void keybindmodslib$translate(final String key, final Object[] args, final CallbackInfoReturnable<String> cir) {
		if (Lang.get(key) != null && cir.getReturnValue() != null && cir.getReturnValue().startsWith(key)) {
			cir.setReturnValue(Lang.format(key, args));
		}
	}

	@Inject(method = "translate(Ljava/lang/String;)Ljava/lang/String;", at = @At("RETURN"), cancellable = true, require = 0)
	private void keybindmodslib$translate(final String key, final CallbackInfoReturnable<String> cir) {
		if (Lang.get(key) != null && key.equals(cir.getReturnValue())) {
			cir.setReturnValue(Lang.get(key));
		}
	}
}
