package dev.keybindmods.lib.legacy.mixin;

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

	//? if >=1.13 {
	/*@Accessor("key")
	net.minecraft.client.render.platform.InputConstants.Key keybindmodslib$getKey();
	*///?}

	//? if >=1.12 {
	@Accessor("ALL")
	static java.util.Map<String, KeyBinding> keybindmodslib$all() {
		throw new AssertionError();
	}

	@Accessor("CATEGORY_SORT_ORDER")
	static java.util.Map<String, Integer> keybindmodslib$categorySortOrder() {
		throw new AssertionError();
	}
	//?} else {
	/*@Accessor("ALL")
	static java.util.List<KeyBinding> keybindmodslib$all() {
		throw new AssertionError();
	}
	*///?}
}
