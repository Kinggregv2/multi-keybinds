package dev.keybindmods.lib.mc;

import com.mojang.blaze3d.platform.InputConstants;
import dev.keybindmods.lib.UiScreen;
import net.minecraft.client.gui.screens.Screen;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else if >=1.20 {
/*import net.minecraft.client.gui.GuiGraphics;
*///?} else if >=1.16 {
/*import com.mojang.blaze3d.vertex.PoseStack;
*///?}
//? if >=1.21.9 {
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//?}

/** A vanilla screen that shows a {@link UiScreen}. */
public final class UiAdapter extends Screen {
	final UiScreen ui;
	final Screen parent;

	UiAdapter(final UiScreen ui, final Screen parent) {
		super(Mc.text(ui.title));
		this.ui = ui;
		this.parent = parent;
	}

	@Override
	protected void init() {
		this.ui.init(this.width, this.height);
	}

	@Override
	public void removed() {
		this.ui.removed();
	}

	@Override
	public void onClose() {
		this.ui.close();
	}

	@Override
	public boolean isPauseScreen() {
		return true;
	}

	// ---------------------------------------------------------------- drawing

	//? if >=26.4 {
	/*@Override
	public void extractRenderState(final GuiGraphicsExtractor graphics) {
		this.ui.render(new McGfx(graphics, this.font), graphics.mouseX(), graphics.mouseY());
	}

	@Override
	public void extractBackground(final GuiGraphicsExtractor graphics) {
	}
	*///?} else if >=26.1 {
	@Override
	public void extractRenderState(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {
		this.ui.render(new McGfx(graphics, this.font), mouseX, mouseY);
	}

	@Override
	public void extractBackground(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {
	}
	//?} else if >=1.20.2 {
	/*@Override
	public void render(final GuiGraphics graphics, final int mouseX, final int mouseY, final float a) {
		this.ui.render(new McGfx(graphics, this.font), mouseX, mouseY);
	}

	@Override
	public void renderBackground(final GuiGraphics graphics, final int mouseX, final int mouseY, final float a) {
	}
	*///?} else if >=1.20 {
	/*@Override
	public void render(final GuiGraphics graphics, final int mouseX, final int mouseY, final float a) {
		this.ui.render(new McGfx(graphics, this.font), mouseX, mouseY);
	}
	*///?} else if >=1.16 {
	/*@Override
	public void render(final PoseStack graphics, final int mouseX, final int mouseY, final float a) {
		this.ui.render(new McGfx(graphics, this.font), mouseX, mouseY);
	}
	*///?} else {
	/*@Override
	public void render(final int mouseX, final int mouseY, final float a) {
		this.ui.render(new McGfx(null, this.font), mouseX, mouseY);
	}
	*///?}

	// ---------------------------------------------------------------- input

	//? if >=1.21.9 {
	@Override
	public boolean keyPressed(final KeyEvent event) {
		return this.ui.keyPressed(InputConstants.getKey(event).getName());
	}

	@Override
	public boolean charTyped(final CharacterEvent event) {
		boolean used = false;
		for (char c : Character.toChars(event.codepoint())) {
			used |= this.ui.charTyped(c);
		}

		return used;
	}

	@Override
	public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
		return this.ui.mouseClicked(event.x(), event.y(), event.button());
	}
	//?} else {
	/*@Override
	public boolean keyPressed(final int key, final int scancode, final int modifiers) {
		return this.ui.keyPressed(InputConstants.getKey(key, scancode).getName());
	}

	@Override
	public boolean charTyped(final char c, final int modifiers) {
		return this.ui.charTyped(c);
	}

	@Override
	public boolean mouseClicked(final double x, final double y, final int button) {
		return this.ui.mouseClicked(x, y, button);
	}
	*///?}

	//? if >=1.20.2 {
	@Override
	public boolean mouseScrolled(final double x, final double y, final double scrollX, final double scrollY) {
		return this.ui.mouseScrolled(x, y, scrollY);
	}
	//?} else {
	/*@Override
	public boolean mouseScrolled(final double x, final double y, final double amount) {
		return this.ui.mouseScrolled(x, y, amount);
	}
	*///?}
}
