package dev.keybindmods.lib.mc;

import dev.keybindmods.lib.Gfx;
import net.minecraft.client.gui.Font;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else if >=1.20 {
/*import net.minecraft.client.gui.GuiGraphics;
*///?} else if >=1.16 {
/*import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiComponent;
*///?} else {
/*import net.minecraft.client.gui.GuiComponent;
*///?}

/** {@link Gfx} on top of this version's drawing API. */
final class McGfx implements Gfx {
	//? if >=26.1 {
	private final GuiGraphicsExtractor graphics;
	//?} else if >=1.20 {
	/*private final GuiGraphics graphics;
	*///?} else if >=1.16 {
	/*private final PoseStack graphics;
	*///?} else
	/*private final Object graphics;*/
	private final Font font;

	//? if >=26.1 {
	McGfx(final GuiGraphicsExtractor graphics, final Font font) {
	//?} else if >=1.20 {
	/*McGfx(final GuiGraphics graphics, final Font font) {
	*///?} else if >=1.16 {
	/*McGfx(final PoseStack graphics, final Font font) {
	*///?} else
	/*McGfx(final Object graphics, final Font font) {*/
		this.graphics = graphics;
		this.font = font;
	}

	@Override
	public void fill(final int x0, final int y0, final int x1, final int y1, final int color) {
		//? if >=1.20 {
		this.graphics.fill(x0, y0, x1, y1, color);
		//?} else if >=1.16 {
		/*GuiComponent.fill(this.graphics, x0, y0, x1, y1, color);
		*///?} else
		/*GuiComponent.fill(x0, y0, x1, y1, color);*/
	}

	@Override
	public void text(final String text, final int x, final int y, final int color) {
		//? if >=26.1 {
		this.graphics.text(this.font, text, x, y, color, true);
		//?} else if >=1.20 {
		/*this.graphics.drawString(this.font, text, x, y, color, true);
		*///?} else if >=1.16 {
		/*this.font.drawShadow(this.graphics, text, (float)x, (float)y, color);
		*///?} else
		/*this.font.drawShadow(text, (float)x, (float)y, color);*/
	}

	@Override
	public int width(final String text) {
		return this.font.width(text);
	}
}
