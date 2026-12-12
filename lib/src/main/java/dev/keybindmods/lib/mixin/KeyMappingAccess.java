package dev.keybindmods.lib.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.Map;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(KeyMapping.class)
public interface KeyMappingAccess {
	@Accessor("key")
	InputConstants.Key keybindmodslib$getKey();

	@Accessor("clickCount")
	int keybindmodslib$getClickCount();

	@Accessor("clickCount")
	void keybindmodslib$setClickCount(int clickCount);

	@Accessor("isDown")
	void keybindmodslib$setDown(boolean down);

	@Accessor("ALL")
	static Map<String, KeyMapping> keybindmodslib$all() {
		throw new AssertionError();
	}
}
