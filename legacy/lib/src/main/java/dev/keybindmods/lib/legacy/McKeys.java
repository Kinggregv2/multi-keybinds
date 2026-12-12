package dev.keybindmods.lib.legacy;

import dev.keybindmods.lib.legacy.mixin.KeyBindingAccess;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.options.KeyBinding;
//? if >=1.13 {
/*import net.minecraft.client.render.platform.InputConstants;
*///?} else
import org.lwjgl.input.Keyboard;

/**
 * Key and key binding helpers for versions before 1.14. Keys are always passed around by their
 * version-neutral names (e.g. {@code key.keyboard.g}), whatever this version uses internally.
 */
public final class McKeys {
	private static final Map<String, Integer> DEFAULTS = new HashMap<String, Integer>();

	private McKeys() {
	}

	/** The key binding registered under {@code name}, or {@code null}. */
	public static KeyBinding get(final String name) {
		//? if >=1.12 {
		return KeyBindingAccess.keybindmodslib$all().get(name);
		//?} else {
		/*// The options' list, not KeyBinding.ALL: some versions create throwaway bindings that stay in ALL.
		for (KeyBinding binding : Mc.client().options.keyBindings) {
			if (name.equals(name(binding))) {
				return binding;
			}
		}

		return null;
		*///?}
	}

	public static String name(final KeyBinding binding) {
		//? if >=1.7 {
		return binding.getName();
		//?} else
		/*return binding.name;*/
	}

	// ---------------------------------------------------------------- keys by name

	//? if >=1.13 {
	/*private static InputConstants.Key key(final String name) {
		try {
			InputConstants.Key key = InputConstants.getKey(name);
			return key == InputConstants.UNKNOWN && !"key.keyboard.unknown".equals(name) ? null : key;
		} catch (RuntimeException e) {
			return null;
		}
	}
	*///?}

	/** Whether this version has a key with that name. */
	public static boolean hasKey(final String name) {
		//? if >=1.13 {
		/*return key(name) != null;
		*///?} else
		return KeyCodes.code(name) != null;
	}

	public static boolean isKeyboardKeyDown(final String name) {
		//? if >=1.13 {
		/*InputConstants.Key key = key(name);
		return key != null && key.getType() == InputConstants.Type.KEYSYM && InputConstants.getKey(key.getValue());
		*///?} else {
		Integer code = KeyCodes.code(name);
		return code != null && code > 0 && code < Keyboard.KEYBOARD_SIZE && Keyboard.isKeyDown(code);
		//?}
	}

	public static String keyDisplayName(final String name) {
		//? if >=1.13 {
		/*InputConstants.Key key = key(name);
		if (key != null) {
			return key.getDisplayName();
		}
		*///?} else {
		Integer code = KeyCodes.code(name);
		if (code != null) {
			return net.minecraft.client.options.GameOptions.getKeyName(code);
		}
		//?}

		String shortName = name.substring(name.lastIndexOf('.') + 1);
		return shortName.isEmpty() ? name : shortName.toUpperCase(java.util.Locale.ROOT) + "?";
	}

	/** What vanilla does when the key goes down ({@code true}) or up. */
	public static void press(final String name, final boolean down) {
		//? if >=1.13 {
		/*InputConstants.Key key = key(name);
		KeyBinding.set(key, down);
		if (down) {
			KeyBinding.click(key);
		}
		*///?} else {
		int code = KeyCodes.code(name);
		KeyBinding.set(code, down);
		if (down) {
			KeyBinding.click(code);
		}
		//?}
	}

	// ---------------------------------------------------------------- bound keys

	public static String boundKey(final KeyBinding binding) {
		//? if >=1.13 {
		/*return ((KeyBindingAccess)binding).keybindmodslib$getKey().getName();
		*///?} else if >=1.7 {
		return KeyCodes.name(binding.getKeyCode());
		//?} else
		/*return KeyCodes.name(binding.keyCode);*/
	}

	public static String defaultKey(final KeyBinding binding) {
		//? if >=1.13 {
		/*return binding.getDefaultKey().getName();
		*///?} else if >=1.7 {
		return KeyCodes.name(binding.getDefaultKeyCode());
		//?} else {
		/*Integer code = DEFAULTS.get(name(binding));
		return KeyCodes.name(code != null ? code : Keyboard.KEY_NONE);
		*///?}
	}

	/** @return {@code false} if this version has no such key (the binding is then left as it was) */
	public static boolean setBoundKey(final KeyBinding binding, final String name) {
		//? if >=1.13 {
		/*InputConstants.Key key = key(name);
		if (key == null) {
			return false;
		}

		binding.setKey(key);
		*///?} else if >=1.7 {
		Integer code = KeyCodes.code(name);
		if (code == null) {
			return false;
		}

		binding.setKeyCode(code);
		//?} else {
		/*Integer code = KeyCodes.code(name);
		if (code == null) {
			return false;
		}

		binding.keyCode = code;
		*///?}
		return true;
	}

	/** Called before options.txt is read, while every binding still has its default key. */
	public static void rememberDefaults(final KeyBinding[] bindings) {
		//? if <1.7 {
		/*for (KeyBinding binding : bindings) {
			if (!DEFAULTS.containsKey(name(binding))) {
				DEFAULTS.put(name(binding), binding.keyCode);
			}
		}
		*///?}
	}

	// ---------------------------------------------------------------- state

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

	/** Presses every binding whose keyboard key is physically held (after binds changed). */
	public static void setAll() {
		//? if >=1.9 {
		KeyBinding.setAll();
		//?} else {
		/*for (KeyBinding binding : Mc.client().options.keyBindings) {
			setDown(binding, isKeyboardKeyDown(boundKey(binding)));
		}
		*///?}
	}

	/** A new, unbound key binding. */
	public static KeyBinding newBinding(final String name, final String category) {
		//? if >=1.12 {
		// Vanilla sorts the key list by category and fails on categories it does not know.
		Map<String, Integer> order = KeyBindingAccess.keybindmodslib$categorySortOrder();
		if (!order.containsKey(category)) {
			int last = 0;
			for (Integer index : order.values()) {
				last = Math.max(last, index);
			}

			order.put(category, last + 1);
		}
		//?}

		//? if >=1.13 {
		/*return new KeyBinding(name, InputConstants.UNKNOWN.getValue(), category);
		*///?} else if >=1.7 {
		return new KeyBinding(name, Keyboard.KEY_NONE, category);
		//?} else
		/*return new KeyBinding(name, Keyboard.KEY_NONE);*/
	}

	/** Whether key bindings can be sorted into the order the controls screen shows them. */
	public static boolean sortable() {
		//? if >=1.7 {
		return true;
		//?} else
		/*return false;*/
	}

	public static String categoryName(final KeyBinding binding) {
		//? if >=1.7 {
		return Mc.INSTANCE.translate(binding.getCategory());
		//?} else
		/*return "Minecraft";*/
	}
}
