package dev.keybindmods.lib;

/** Base for buttons and text boxes. */
public abstract class Widget {
	public int x;
	public int y;
	public int width;
	public int height;
	public boolean active = true;
	public boolean visible = true;
	/** Shown when the mouse rests on the widget, or {@code null}. */
	public String tooltip;

	protected Widget(final int width, final int height) {
		this.width = width;
		this.height = height;
	}

	public Widget at(final int x, final int y) {
		this.x = x;
		this.y = y;
		return this;
	}

	public boolean isMouseOver(final double mx, final double my) {
		return this.visible && Ui.inside(mx, my, this.x, this.y, this.width, this.height);
	}

	public abstract void render(Gfx gfx, int mx, int my);

	/** @return whether the click was used */
	public boolean mouseClicked(final double mx, final double my, final int button) {
		return false;
	}

	public boolean keyPressed(final String key) {
		return false;
	}

	public boolean charTyped(final char c) {
		return false;
	}

	public void setFocused(final boolean focused) {
	}

	public boolean isFocused() {
		return false;
	}
}
