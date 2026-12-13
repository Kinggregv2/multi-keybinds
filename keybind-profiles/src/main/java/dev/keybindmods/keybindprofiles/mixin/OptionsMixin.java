package dev.keybindmods.keybindprofiles.mixin;

import dev.keybindmods.keybindprofiles.KeybindProfiles;
import dev.keybindmods.keybindprofiles.core.ProfileManager;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Options.class)
public abstract class OptionsMixin {
	@Shadow
	@Final
	@Mutable
	public KeyMapping[] keyMappings;

	/** Adds this mod's hotkeys to the key list before options.txt is read, so their binds load. */
	@Inject(method = "load()V", at = @At("HEAD"))
	private void keybindprofiles$addKeys(final CallbackInfo ci) {
		List<KeyMapping> list = Arrays.asList(this.keyMappings);
		KeyMapping[] own = KeybindProfiles.ownKeys();
		if (list.contains(own[0])) {
			return;
		}

		KeyMapping[] all = Arrays.copyOf(this.keyMappings, this.keyMappings.length + own.length);
		System.arraycopy(own, 0, all, this.keyMappings.length, own.length);
		this.keyMappings = all;
	}

	/** Key binds are written to options.txt here, so keep the active profile in step with them. */
	@Inject(method = "save", at = @At("TAIL"))
	private void keybindprofiles$save(final CallbackInfo ci) {
		ProfileManager.syncActive();
	}
}
