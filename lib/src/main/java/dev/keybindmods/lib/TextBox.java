package dev.keybindmods.lib;

/** A one-line text field: typing adds at the end, backspace removes from the end. */
public class TextBox extends Widget {
	public interface Listener {
		void changed(String value);
	}

	private String value = "";
	private boolean focused;
	private int maxLength = 32;
	private boolean digitsOnly;
	private String hint = "";
	private Listener listener;
	private long focusTime;

	public TextBox(final int width, final int height) {
		super(width, height);
	}

	public TextBox maxLength(final int maxLength) {
		this.maxLength = maxLength;
		return this;
	}

	public TextBox digitsOnly() {
		this.digitsOnly = true;
		return this;
	}

	public TextBox hint(final String hint) {
		this.hint = hint;
		return this;
	}

	public TextBox listener(final Listener listener) {
		this.listener = listener;
		return this;
	}

	public String value() {
		return this.value;
	}

	/** Sets the text without telling the listener. */
	public void setValue(final String value) {
		this.value = value.length() > this.maxLength ? value.substring(0, this.maxLength) : value;
	}

	private void edit(final String value) {
		if (!value.equals(this.value)) {
			this.setValue(value);
			if (this.listener != null) {
				this.listener.changed(this.value);
			}
		}
	}

	@Override
	public void setFocused(final boolean focused) {
		if (focused && !this.focused) {
			this.focusTime = System.currentTimeMillis();
		}

		this.focused = focused;
	}

	@Override
	public boolean isFocused() {
		return this.focused;
	}

	@Override
	public void render(final Gfx gfx, final int mx, final int my) {
		if (!this.visible) {
			return;
		}

		gfx.fill(this.x, this.y, this.x + this.width, this.y + this.height, this.focused ? 0xFFFFFFFF : 0xFFA0A0A0);
		gfx.fill(this.x + 1, this.y + 1, this.x + this.width - 1, this.y + this.height - 1, 0xFF000000);
		int textY = this.y + (this.height - 8) / 2;
		if (this.value.isEmpty() && !this.focused) {
			gfx.text(Ui.ellipsize(gfx, this.hint, this.width - 8), this.x + 4, textY, Ui.DARK_GRAY);
			return;
		}

		String shown = this.value;
		while (shown.length() > 0 && gfx.width(shown + "_") > this.width - 8) {
			shown = shown.substring(1);
		}

		gfx.text(shown, this.x + 4, textY, Ui.WHITE);
		if (this.focused && ((System.currentTimeMillis() - this.focusTime) / 500) % 2 == 0) {
			gfx.text("_", this.x + 4 + gfx.width(shown), textY, Ui.WHITE);
		}
	}

	@Override
	public boolean mouseClicked(final double mx, final double my, final int button) {
		boolean over = this.active && this.isMouseOver(mx, my);
		this.setFocused(over);
		return over;
	}

	@Override
	public boolean keyPressed(final String key) {
		if (!this.focused) {
			return false;
		}

		if ("key.keyboard.backspace".equals(key)) {
			if (!this.value.isEmpty()) {
				this.edit(this.value.substring(0, this.value.length() - 1));
			}

			return true;
		}

		if ("key.keyboard.delete".equals(key)) {
			this.edit("");
			return true;
		}

		// Swallow other keys while typing, except the ones that leave the box.
		return !"key.keyboard.escape".equals(key) && !"key.keyboard.enter".equals(key) && !"key.keyboard.keypad.enter".equals(key)
			&& !"key.keyboard.tab".equals(key);
	}

	@Override
	public boolean charTyped(final char c) {
		if (!this.focused || c < 32 || c == 127 || this.value.length() >= this.maxLength) {
			return false;
		}

		if (this.digitsOnly && (c < '0' || c > '9')) {
			return true;
		}

		this.edit(this.value + c);
		return true;
	}
}
