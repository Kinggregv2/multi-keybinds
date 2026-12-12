package dev.keybindmods.lib.legacy;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import org.lwjgl.input.Keyboard;

/**
 * Converts the key codes of LWJGL 2 versions (keyboard codes, mouse buttons as {@code button - 100})
 * to and from the version-neutral names newer versions use, such as {@code key.keyboard.g}.
 */
public final class KeyCodes {
	public static final String UNKNOWN = "key.keyboard.unknown";
	private static final Map<Integer, String> NAMES = new HashMap<Integer, String>();
	private static final Map<String, Integer> CODES = new HashMap<String, Integer>();

	static {
		for (char c = 'A'; c <= 'Z'; c++) {
			put(Keyboard.getKeyIndex(String.valueOf(c)), String.valueOf(c).toLowerCase(Locale.ROOT));
		}

		int[] digits = {Keyboard.KEY_0, Keyboard.KEY_1, Keyboard.KEY_2, Keyboard.KEY_3, Keyboard.KEY_4, Keyboard.KEY_5, Keyboard.KEY_6, Keyboard.KEY_7, Keyboard.KEY_8, Keyboard.KEY_9};
		int[] pad = {Keyboard.KEY_NUMPAD0, Keyboard.KEY_NUMPAD1, Keyboard.KEY_NUMPAD2, Keyboard.KEY_NUMPAD3, Keyboard.KEY_NUMPAD4, Keyboard.KEY_NUMPAD5, Keyboard.KEY_NUMPAD6, Keyboard.KEY_NUMPAD7, Keyboard.KEY_NUMPAD8, Keyboard.KEY_NUMPAD9};
		for (int i = 0; i < 10; i++) {
			put(digits[i], String.valueOf(i));
			put(pad[i], "keypad." + i);
		}

		int[] f = {Keyboard.KEY_F1, Keyboard.KEY_F2, Keyboard.KEY_F3, Keyboard.KEY_F4, Keyboard.KEY_F5, Keyboard.KEY_F6, Keyboard.KEY_F7, Keyboard.KEY_F8, Keyboard.KEY_F9, Keyboard.KEY_F10, Keyboard.KEY_F11, Keyboard.KEY_F12, Keyboard.KEY_F13, Keyboard.KEY_F14, Keyboard.KEY_F15, Keyboard.KEY_F16, Keyboard.KEY_F17, Keyboard.KEY_F18, Keyboard.KEY_F19};
		for (int i = 0; i < f.length; i++) {
			put(f[i], "f" + (i + 1));
		}

		put(Keyboard.KEY_APOSTROPHE, "apostrophe");
		put(Keyboard.KEY_BACKSLASH, "backslash");
		put(Keyboard.KEY_COMMA, "comma");
		put(Keyboard.KEY_EQUALS, "equal");
		put(Keyboard.KEY_GRAVE, "grave.accent");
		put(Keyboard.KEY_LBRACKET, "left.bracket");
		put(Keyboard.KEY_MINUS, "minus");
		put(Keyboard.KEY_PERIOD, "period");
		put(Keyboard.KEY_RBRACKET, "right.bracket");
		put(Keyboard.KEY_SEMICOLON, "semicolon");
		put(Keyboard.KEY_SLASH, "slash");
		put(Keyboard.KEY_SPACE, "space");
		put(Keyboard.KEY_TAB, "tab");
		put(Keyboard.KEY_LMENU, "left.alt");
		put(Keyboard.KEY_LCONTROL, "left.control");
		put(Keyboard.KEY_LSHIFT, "left.shift");
		put(Keyboard.KEY_LMETA, "left.win");
		put(Keyboard.KEY_RMENU, "right.alt");
		put(Keyboard.KEY_RCONTROL, "right.control");
		put(Keyboard.KEY_RSHIFT, "right.shift");
		put(Keyboard.KEY_RMETA, "right.win");
		put(Keyboard.KEY_RETURN, "enter");
		put(Keyboard.KEY_ESCAPE, "escape");
		put(Keyboard.KEY_BACK, "backspace");
		put(Keyboard.KEY_DELETE, "delete");
		put(Keyboard.KEY_END, "end");
		put(Keyboard.KEY_HOME, "home");
		put(Keyboard.KEY_INSERT, "insert");
		put(Keyboard.KEY_NEXT, "page.down");
		put(Keyboard.KEY_PRIOR, "page.up");
		put(Keyboard.KEY_CAPITAL, "caps.lock");
		put(Keyboard.KEY_PAUSE, "pause");
		put(Keyboard.KEY_SCROLL, "scroll.lock");
		put(Keyboard.KEY_APPS, "menu");
		put(Keyboard.KEY_SYSRQ, "print.screen");
		put(Keyboard.KEY_UP, "up");
		put(Keyboard.KEY_DOWN, "down");
		put(Keyboard.KEY_LEFT, "left");
		put(Keyboard.KEY_RIGHT, "right");
		put(Keyboard.KEY_ADD, "keypad.add");
		put(Keyboard.KEY_DECIMAL, "keypad.decimal");
		put(Keyboard.KEY_NUMPADENTER, "keypad.enter");
		put(Keyboard.KEY_NUMPADEQUALS, "keypad.equal");
		put(Keyboard.KEY_MULTIPLY, "keypad.multiply");
		put(Keyboard.KEY_DIVIDE, "keypad.divide");
		put(Keyboard.KEY_SUBTRACT, "keypad.subtract");
		put(Keyboard.KEY_NUMLOCK, "num.lock");
		NAMES.put(Keyboard.KEY_NONE, UNKNOWN);
		CODES.put(UNKNOWN, Keyboard.KEY_NONE);
	}

	private static void put(final int code, final String name) {
		NAMES.put(code, "key.keyboard." + name);
		CODES.put("key.keyboard." + name, code);
	}

	private KeyCodes() {
	}

	/** The version-neutral name of an LWJGL 2 key code; mouse buttons are negative ({@code button - 100}). */
	public static String name(final int code) {
		if (code < 0) {
			return dev.keybindmods.lib.Ui.mouseKey(code + 100);
		}

		String name = NAMES.get(code);
		return name != null ? name : "key.keyboard.lwjgl." + code;
	}

	/** The LWJGL 2 key code for a version-neutral name, or {@code null} if this version has no such key. */
	public static Integer code(final String name) {
		if (name.startsWith("key.mouse.")) {
			String button = name.substring("key.mouse.".length());
			if ("left".equals(button)) {
				return -100;
			}

			if ("right".equals(button)) {
				return -99;
			}

			if ("middle".equals(button)) {
				return -98;
			}

			try {
				return Integer.parseInt(button) - 1 - 100;
			} catch (NumberFormatException e) {
				return null;
			}
		}

		Integer code = CODES.get(name);
		if (code == null && name.startsWith("key.keyboard.lwjgl.")) {
			try {
				return Integer.parseInt(name.substring("key.keyboard.lwjgl.".length()));
			} catch (NumberFormatException e) {
				return null;
			}
		}

		return code;
	}
}
