package dev.keybindmods.lib.mc;

import dev.keybindmods.lib.Gfx;
import net.minecraft.client.gui.Font;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?}

/** {@link Gfx} on top of this version's drawing API. */
final class McGfx implements Gfx {
	//? if >=26.1 {
	private final GuiGraphicsExtractor graphics;
	//?}
	private final Font font;

	//? if >=26.1 {
	McGfx(final GuiGraphicsExtractor graphics, final Font font) {
		this.graphics = graphics;
		this.font = font;
	}
	//?}

	@Override
	public void fill(final int x0, final int y0, final int x1, final int y1, final int color) {
		this.graphics.fill(x0, y0, x1, y1, color);
	}

	@Override
	public void text(final String text, final int x, final int y, final int color) {
		this.graphics.text(this.font, text, x, y, color, true);
	}

	@Override
	public int width(final String text) {
		return this.font.width(text);
	}
}
