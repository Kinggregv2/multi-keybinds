package dev.keybindmods.lib.legacy;

import dev.keybindmods.lib.legacy.mixin.KeyBindingAccess;
import java.util.Map;
import net.minecraft.client.options.KeyBinding;
import org.lwjgl.input.Keyboard;

/** Key and key binding helpers for versions before 1.14. */
public final class McKeys {
	private McKeys() {
	}

	public static boolean isKeyboardKeyDown(final int code) {
		return code > 0 && code < Keyboard.KEYBOARD_SIZE && Keyboard.isKeyDown(code);
	}

	/** The key binding registered under {@code name}, or {@code null}. */
	public static KeyBinding get(final String name) {
		return KeyBindingAccess.keybindmodslib$all().get(name);
	}

	public static String boundKey(final KeyBinding binding) {
		return KeyCodes.name(binding.getKeyCode());
	}

	public static void click(final KeyBinding binding) {
		KeyBindingAccess access = (KeyBindingAccess)binding;
		access.keybindmodslib$setClickCount(access.keybindmodslib$getClickCount() + 1);
	}

	public static void setDown(final KeyBinding binding, final boolean down) {
		((KeyBindingAccess)binding).keybindmodslib$setPressed(down);
	}

	public static boolean isDown(final KeyBinding binding) {
		return ((KeyBindingAccess)binding).keybindmodslib$isPressed();
	}

	/** A new, unbound key binding. */
	public static KeyBinding newBinding(final String name, final String category) {
		// Vanilla sorts the key list by category and fails on categories it does not know.
		Map<String, Integer> order = KeyBindingAccess.keybindmodslib$categorySortOrder();
		if (!order.containsKey(category)) {
			int last = 0;
			for (Integer index : order.values()) {
				last = Math.max(last, index);
			}

			order.put(category, last + 1);
		}

		return new KeyBinding(name, Keyboard.KEY_NONE, category);
	}

	public static String categoryName(final KeyBinding binding) {
		return Mc.INSTANCE.translate(binding.getCategory());
	}
}
