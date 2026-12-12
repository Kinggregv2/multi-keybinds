package dev.keybindmods.lib.legacy.mixin;

import java.util.Map;
import net.minecraft.client.options.KeyBinding;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(KeyBinding.class)
public interface KeyBindingAccess {
	@Accessor("clickCount")
	int keybindmodslib$getClickCount();

	@Accessor("clickCount")
	void keybindmodslib$setClickCount(int count);

	@Accessor("pressed")
	boolean keybindmodslib$isPressed();

	@Accessor("pressed")
	void keybindmodslib$setPressed(boolean pressed);

	@Accessor("ALL")
	static Map<String, KeyBinding> keybindmodslib$all() {
		throw new AssertionError();
	}

	@Accessor("CATEGORY_SORT_ORDER")
	static Map<String, Integer> keybindmodslib$categorySortOrder() {
		throw new AssertionError();
	}
}
