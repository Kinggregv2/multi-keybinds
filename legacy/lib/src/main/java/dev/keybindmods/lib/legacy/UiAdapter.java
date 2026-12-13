package dev.keybindmods.lib.legacy;

import dev.keybindmods.lib.UiScreen;
import net.minecraft.client.gui.screen.Screen;
//? if >=1.13 {
/*import net.minecraft.client.render.platform.InputConstants;
*///?} else {
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
//?}

/** A vanilla screen that shows a {@link UiScreen}. */
public final class UiAdapter extends Screen {
	final UiScreen ui;
	final Screen parent;

	UiAdapter(final UiScreen ui, final Screen parent) {
		this.ui = ui;
		this.parent = parent;
	}

	@Override
	//? if >=1.13 {
	/*protected void init() {
	*///?} else {
	public void init() {
		Keyboard.enableRepeatEvents(true);
	//?}
		this.ui.init(this.width, this.height);
	}

	@Override
	public void removed() {
		//? if <1.13
		Keyboard.enableRepeatEvents(false);
		this.ui.removed();
	}

	@Override
	public boolean shouldPauseGame() {
		return true;
	}

	@Override
	public void render(final int mouseX, final int mouseY, final float a) {
		this.ui.render(new McGfx(this.textRenderer), mouseX, mouseY);
	}

	//? if >=1.13 {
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

	@Override
	public boolean mouseScrolled(final double amount) {
		double scale = this.minecraft.window.getGuiScale();
		return this.ui.mouseScrolled(this.minecraft.mouseHandler.xpos() / scale, this.minecraft.mouseHandler.ypos() / scale, amount);
	}
	*///?} else {
	@Override
	protected void keyPressed(final char c, final int key) {
		if (key != Keyboard.KEY_NONE) {
			this.ui.keyPressed(KeyCodes.name(key));
		}

		if (c >= ' ' && c != 127) {
			this.ui.charTyped(c);
		}
	}

	@Override
	protected void mouseClicked(final int x, final int y, final int button) {
		this.ui.mouseClicked(x, y, button);
	}

	@Override
	public void handleMouse() {
		super.handleMouse();
		int wheel = Mouse.getEventDWheel();
		if (wheel != 0) {
			double x = Mouse.getEventX() * this.width / (double)this.minecraft.width;
			double y = this.height - Mouse.getEventY() * this.height / (double)this.minecraft.height - 1;
			this.ui.mouseScrolled(x, y, Integer.signum(wheel));
		}
	}
	//?}
}
