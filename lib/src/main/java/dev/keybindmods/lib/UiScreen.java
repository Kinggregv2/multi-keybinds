package dev.keybindmods.lib;

import java.util.ArrayList;
import java.util.List;

/**
 * A screen drawn with {@link Gfx} only, so one implementation works on every Minecraft version.
 * Each version wraps it in a thin vanilla screen that forwards drawing and input.
 */
public abstract class UiScreen {
	public final Host host;
	public final String title;
	public int width;
	public int height;
	protected final List<Widget> widgets = new ArrayList<Widget>();
	protected final List<ScrollList> lists = new ArrayList<ScrollList>();
	private Widget focused;

	protected UiScreen(final Host host, final String title) {
		this.host = host;
		this.title = title;
	}

	/** Called when shown and whenever the window size changes; rebuild widgets here. */
	public final void init(final int width, final int height) {
		this.width = width;
		this.height = height;
		Widget oldFocus = this.focused;
		this.widgets.clear();
		this.lists.clear();
		this.focused = null;
		this.init();
		if (oldFocus != null && this.widgets.contains(oldFocus)) {
			this.focus(oldFocus);
		}
	}

	protected abstract void init();

	protected <T extends Widget> T add(final T widget) {
		this.widgets.add(widget);
		return widget;
	}

	protected ScrollList addList(final ScrollList list) {
		this.lists.add(list);
		return list;
	}

	public void focus(final Widget widget) {
		if (this.focused != null && this.focused != widget) {
			this.focused.setFocused(false);
		}

		this.focused = widget;
		if (widget != null) {
			widget.setFocused(true);
		}
	}

	public String t(final String key, final Object... args) {
		return this.host.translate(key, args);
	}

	public void close() {
		this.host.close(this);
	}

	/** Called by the host after this screen is no longer shown. */
	public void removed() {
	}

	// ---------------------------------------------------------------- drawing

	public void render(final Gfx gfx, final int mx, final int my) {
		gfx.fill(0, 0, this.width, this.height, 0xE0101010);
		gfx.text(this.title, (this.width - gfx.width(this.title)) / 2, 8, Ui.WHITE);
		for (ScrollList list : this.lists) {
			list.render(gfx, mx, my);
		}

		this.renderExtra(gfx, mx, my);
		for (Widget widget : this.widgets) {
			widget.render(gfx, mx, my);
		}

		this.renderTooltip(gfx, mx, my);
	}

	/** Drawn after lists and before top-level widgets. */
	protected void renderExtra(final Gfx gfx, final int mx, final int my) {
	}

	private void renderTooltip(final Gfx gfx, final int mx, final int my) {
		String tooltip = null;
		for (Widget widget : this.allWidgets()) {
			if (widget.tooltip != null && widget.isMouseOver(mx, my)) {
				tooltip = widget.tooltip;
			}
		}

		if (tooltip == null) {
			return;
		}

		List<String> lines = wrap(gfx, tooltip, 200);
		int w = 0;
		for (String line : lines) {
			w = Math.max(w, gfx.width(line));
		}

		int h = lines.size() * 10;
		int x = Math.min(mx + 12, this.width - w - 6);
		int y = Math.max(4, Math.min(my - 12, this.height - h - 6));
		gfx.fill(x - 3, y - 3, x + w + 3, y + h + 1, 0xF0100010);
		gfx.fill(x - 3, y - 3, x + w + 3, y - 2, 0xFF5000FF);
		for (int i = 0; i < lines.size(); i++) {
			gfx.text(lines.get(i), x, y + i * 10, Ui.WHITE);
		}
	}

	public static List<String> wrap(final Gfx gfx, final String text, final int width) {
		List<String> lines = new ArrayList<String>();
		StringBuilder line = new StringBuilder();
		for (String word : text.split(" ")) {
			String candidate = line.length() == 0 ? word : line + " " + word;
			if (gfx.width(candidate) > width && line.length() > 0) {
				lines.add(line.toString());
				line = new StringBuilder(word);
			} else {
				line = new StringBuilder(candidate);
			}
		}

		if (line.length() > 0) {
			lines.add(line.toString());
		}

		return lines;
	}

	private List<Widget> allWidgets() {
		List<Widget> all = new ArrayList<Widget>(this.widgets);
		for (ScrollList list : this.lists) {
			all.addAll(list.widgets());
		}

		return all;
	}

	// ---------------------------------------------------------------- input

	public boolean mouseClicked(final double mx, final double my, final int button) {
		for (Widget widget : this.widgets) {
			if (widget.visible && widget.mouseClicked(mx, my, button)) {
				this.focus(widget.isFocused() ? widget : null);
				return true;
			}
		}

		for (ScrollList list : this.lists) {
			Object hit = list.mouseClicked(mx, my, button);
			if (hit != null) {
				this.focus(hit instanceof Widget && ((Widget)hit).isFocused() ? (Widget)hit : null);
				return true;
			}
		}

		this.focus(null);
		return false;
	}

	public boolean mouseScrolled(final double mx, final double my, final double amount) {
		for (ScrollList list : this.lists) {
			if (list.mouseScrolled(mx, my, amount)) {
				return true;
			}
		}

		return false;
	}

	/** {@code key} is a version-neutral key name such as {@code key.keyboard.escape}. */
	public boolean keyPressed(final String key) {
		if (this.focused != null && this.focused.keyPressed(key)) {
			return true;
		}

		if ("key.keyboard.escape".equals(key)) {
			this.close();
			return true;
		}

		if ("key.keyboard.tab".equals(key)) {
			this.cycleFocus();
			return true;
		}

		return false;
	}

	public boolean charTyped(final char c) {
		return this.focused != null && this.focused.charTyped(c);
	}

	private void cycleFocus() {
		List<Widget> boxes = new ArrayList<Widget>();
		for (Widget widget : this.allWidgets()) {
			if (widget instanceof TextBox && widget.visible && widget.active) {
				boxes.add(widget);
			}
		}

		if (boxes.isEmpty()) {
			return;
		}

		int index = boxes.indexOf(this.focused);
		this.focus(boxes.get((index + 1) % boxes.size()));
	}
}
