package dev.keybindmods.lib;

/** Drawing primitives every Minecraft version can provide. Colours are ARGB. */
public interface Gfx {
	void fill(int x0, int y0, int x1, int y1, int color);

	void text(String text, int x, int y, int color);

	int width(String text);

	/** Draws a button. Versions that can draw the vanilla button look override this. */
	default void button(final int x, final int y, final int w, final int h, final String label, final boolean hovered, final boolean active) {
		this.fill(x, y, x + w, y + h, active && hovered ? 0xFFFFFFFF : 0xFF000000);
		this.fill(x + 1, y + 1, x + w - 1, y + h - 1, !active ? 0xFF2A2A2A : hovered ? 0xFF6A6A9A : 0xFF555555);
		this.fill(x + 1, y + 1, x + w - 1, y + 2, active ? 0x40FFFFFF : 0x20FFFFFF);
		String shown = Ui.ellipsize(this, label, w - 6);
		this.text(shown, x + (w - this.width(shown)) / 2, y + (h - 8) / 2, active ? (hovered ? 0xFFFFFFA0 : 0xFFE0E0E0) : 0xFFA0A0A0);
	}
}
