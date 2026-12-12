package dev.keybindmods.keybindprofiles.legacy.mixin;

import dev.keybindmods.keybindprofiles.core.ProfileManager;
import dev.keybindmods.keybindprofiles.legacy.KeybindProfilesLegacy;
import java.util.Arrays;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.KeyBinding;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameOptions.class)
public abstract class GameOptionsMixin {
	@Shadow
	@Mutable
	public KeyBinding[] keyBindings;

	/** Adds this mod's hotkeys to the key list before options.txt is read, so their binds load. */
	@Inject(method = "load", at = @At("HEAD"))
	private void keybindprofiles$addKeys(final CallbackInfo ci) {
		KeyBinding[] own = KeybindProfilesLegacy.ownKeys();
		if (Arrays.asList(this.keyBindings).contains(own[0])) {
			return;
		}

		KeyBinding[] all = Arrays.copyOf(this.keyBindings, this.keyBindings.length + own.length);
		System.arraycopy(own, 0, all, this.keyBindings.length, own.length);
		this.keyBindings = all;
	}

	/** Key binds are written to options.txt here, so keep the active profile in step with them. */
	@Inject(method = "save", at = @At("TAIL"))
	private void keybindprofiles$save(final CallbackInfo ci) {
		if (ProfileManager.isReady()) {
			ProfileManager.syncActive();
		}
	}
}
