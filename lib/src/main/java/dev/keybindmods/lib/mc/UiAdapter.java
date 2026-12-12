package dev.keybindmods.lib.mc;

import dev.keybindmods.lib.Gfx;
import dev.keybindmods.lib.UiScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import com.mojang.blaze3d.platform.InputConstants;
//?}

/** A vanilla screen that shows a {@link UiScreen}. */
public final class UiAdapter extends Screen {
	final UiScreen ui;
	final Screen parent;

	UiAdapter(final UiScreen ui, final Screen parent) {
		super(Component.literal(ui.title));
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

	//? if >=26.1 {
	@Override
	public void extractRenderState(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {
		this.ui.render(new McGfx(graphics, this.font), mouseX, mouseY);
	}

	@Override
	public void extractBackground(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {
	}

	@Override
	public boolean keyPressed(final KeyEvent event) {
		return this.ui.keyPressed(InputConstants.getKey(event).getName());
	}

	@Override
	public boolean charTyped(final CharacterEvent event) {
		String text = event.codepointAsString();
		boolean used = false;
		for (int i = 0; i < text.length(); i++) {
			used |= this.ui.charTyped(text.charAt(i));
		}

		return used;
	}

	@Override
	public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
		return this.ui.mouseClicked(event.x(), event.y(), event.button());
	}

	@Override
	public boolean mouseScrolled(final double x, final double y, final double scrollX, final double scrollY) {
		return this.ui.mouseScrolled(x, y, scrollY);
	}
	//?}
}
