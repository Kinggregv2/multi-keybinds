package dev.keybindmods.lib.legacy;

import dev.keybindmods.lib.Gfx;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.render.TextRenderer;

/** {@link Gfx} for versions before 1.14. */
final class McGfx implements Gfx {
	private final TextRenderer font;

	McGfx(final TextRenderer font) {
		this.font = font;
	}

	@Override
	public void fill(final int x0, final int y0, final int x1, final int y1, final int color) {
		GuiElement.fill(x0, y0, x1, y1, color);
	}

	@Override
	public void text(final String text, final int x, final int y, final int color) {
		this.font.drawWithShadow(text, x, y, color);
	}

	@Override
	public int width(final String text) {
		return this.font.getWidth(text);
	}
}
