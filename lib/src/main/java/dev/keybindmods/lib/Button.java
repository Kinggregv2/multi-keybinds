package dev.keybindmods.lib;

/** A clickable button. */
public class Button extends Widget {
	public String label;
	private final Runnable onPress;

	public Button(final String label, final int width, final Runnable onPress) {
		super(width, 20);
		this.label = label;
		this.onPress = onPress;
	}

	public Button tooltip(final String tooltip) {
		this.tooltip = tooltip;
		return this;
	}

	@Override
	public void render(final Gfx gfx, final int mx, final int my) {
		if (this.visible) {
			gfx.button(this.x, this.y, this.width, this.height, this.label, this.isMouseOver(mx, my), this.active);
		}
	}

	@Override
	public boolean mouseClicked(final double mx, final double my, final int button) {
		if (button == 0 && this.active && this.isMouseOver(mx, my)) {
			this.onPress.run();
			return true;
		}

		return false;
	}
}
