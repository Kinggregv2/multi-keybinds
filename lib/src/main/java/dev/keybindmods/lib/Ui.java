package dev.keybindmods.lib;

/** Shared colours, sizes and helpers. */
public final class Ui {
	public static final int WHITE = 0xFFFFFFFF;
	public static final int GRAY = 0xFFA0A0A0;
	public static final int DARK_GRAY = 0xFF606060;
	public static final int YELLOW = 0xFFFFFF55;
	public static final int GREEN = 0xFF55FF55;
	public static final int LINE = 9;

	private Ui() {
	}

	public static String ellipsize(final Gfx gfx, final String text, final int width) {
		if (gfx.width(text) <= width) {
			return text;
		}

		String dots = "...";
		int end = text.length();
		while (end > 0 && gfx.width(text.substring(0, end) + dots) > width) {
			end--;
		}

		return text.substring(0, end) + dots;
	}

	/** The version-neutral name of mouse button {@code button} (0 = left). */
	public static String mouseKey(final int button) {
		switch (button) {
			case 0: return "key.mouse.left";
			case 1: return "key.mouse.right";
			case 2: return "key.mouse.middle";
			default: return "key.mouse." + (button + 1);
		}
	}

	public static boolean inside(final double mx, final double my, final int x, final int y, final int w, final int h) {
		return mx >= x && my >= y && mx < x + w && my < y + h;
	}
}
