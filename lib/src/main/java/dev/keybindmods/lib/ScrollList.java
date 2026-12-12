package dev.keybindmods.lib;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A vertically scrolling list of rows, each with its own widgets. */
public class ScrollList {
	/** One row. Lay out {@link #widgets} in {@link #layout}. */
	public abstract static class Row {
		public final List<Widget> widgets = new ArrayList<Widget>();

		public int height() {
			return 22;
		}

		/** Positions the row's widgets; called before every render and click. */
		public void layout(final Gfx gfx, final int left, final int top, final int width) {
		}

		public abstract void render(Gfx gfx, int left, int top, int width, int mx, int my, boolean selected);

		/** A click on the row itself, not on one of its widgets. */
		public boolean clicked(final int button, final boolean doubleClick) {
			return false;
		}
	}

	public int top;
	public int bottom;
	public int left;
	public int width;
	private final List<Row> rows = new ArrayList<Row>();
	private double scroll;
	private Row selected;
	private Row lastClicked;
	private long lastClickTime;
	private boolean selectable;

	public ScrollList selectable() {
		this.selectable = true;
		return this;
	}

	public void bounds(final int left, final int top, final int width, final int bottom) {
		this.left = left;
		this.top = top;
		this.width = width;
		this.bottom = bottom;
		this.clampScroll();
	}

	public List<Row> rows() {
		return Collections.unmodifiableList(this.rows);
	}

	public void clear() {
		this.rows.clear();
		this.selected = null;
	}

	public void add(final Row row) {
		this.rows.add(row);
	}

	public Row selected() {
		return this.selected;
	}

	public void select(final Row row) {
		this.selected = row;
	}

	public double scroll() {
		return this.scroll;
	}

	public void setScroll(final double scroll) {
		this.scroll = scroll;
		this.clampScroll();
	}

	public void scrollToEnd() {
		this.setScroll(Double.MAX_VALUE);
	}

	/** Scrolls so that {@code row} is visible. */
	public void show(final Row row) {
		int y = 0;
		for (Row r : this.rows) {
			if (r == row) {
				int view = this.bottom - this.top;
				if (y < this.scroll) {
					this.setScroll(y);
				} else if (y + r.height() > this.scroll + view) {
					this.setScroll(y + r.height() - view);
				}

				return;
			}

			y += r.height();
		}
	}

	private int contentHeight() {
		int height = 4;
		for (Row row : this.rows) {
			height += row.height();
		}

		return height;
	}

	private void clampScroll() {
		double max = Math.max(0, this.contentHeight() - (this.bottom - this.top));
		this.scroll = Math.max(0, Math.min(max, this.scroll));
	}

	public void render(final Gfx gfx, final int mx, final int my) {
		this.clampScroll();
		gfx.fill(this.left, this.top, this.left + this.width, this.bottom, 0x80000000);
		int y = this.top + 2 - (int)this.scroll;
		for (Row row : this.rows) {
			int h = row.height();
			// Only rows that fit completely are drawn, so nothing spills over the header or footer.
			boolean shown = y >= this.top && y + h <= this.bottom;
			row.layout(gfx, this.left + 4, y, this.width - 14);
			for (Widget widget : row.widgets) {
				widget.visible = shown;
			}

			if (shown) {
				boolean isSelected = this.selectable && row == this.selected;
				if (isSelected) {
					gfx.fill(this.left + 2, y, this.left + this.width - 8, y + h, 0xFF808080);
					gfx.fill(this.left + 3, y + 1, this.left + this.width - 9, y + h - 1, 0xFF000000);
				}

				row.render(gfx, this.left + 4, y, this.width - 14, mx, my, isSelected);
				for (Widget widget : row.widgets) {
					widget.render(gfx, mx, my);
				}
			}

			y += h;
		}

		int content = this.contentHeight();
		int view = this.bottom - this.top;
		if (content > view) {
			int barX = this.left + this.width - 6;
			int barHeight = Math.max(16, view * view / content);
			int barY = this.top + (int)((view - barHeight) * this.scroll / (content - view));
			gfx.fill(barX, this.top, barX + 6, this.bottom, 0xFF000000);
			gfx.fill(barX, barY, barX + 6, barY + barHeight, 0xFF808080);
			gfx.fill(barX, barY, barX + 5, barY + barHeight - 1, 0xFFC0C0C0);
		}
	}

	/** @return the widget that took the click, the list itself (as a marker) or {@code null} */
	public Object mouseClicked(final double mx, final double my, final int button) {
		if (!Ui.inside(mx, my, this.left, this.top, this.width, this.bottom - this.top)) {
			return null;
		}

		int y = this.top + 2 - (int)this.scroll;
		for (Row row : this.rows) {
			int h = row.height();
			if (my >= y && my < y + h) {
				for (Widget widget : row.widgets) {
					if (widget.visible && widget.mouseClicked(mx, my, button)) {
						return widget;
					}
				}

				long now = System.currentTimeMillis();
				boolean doubleClick = row == this.lastClicked && now - this.lastClickTime < 250;
				this.lastClicked = row;
				this.lastClickTime = now;
				if (this.selectable) {
					this.selected = row;
				}

				row.clicked(button, doubleClick);
				return this;
			}

			y += h;
		}

		return this;
	}

	public boolean mouseScrolled(final double mx, final double my, final double amount) {
		if (!Ui.inside(mx, my, this.left, this.top, this.width, this.bottom - this.top)) {
			return false;
		}

		this.setScroll(this.scroll - amount * 18);
		return true;
	}

	/** Widgets inside rows, for focus handling. */
	public List<Widget> widgets() {
		List<Widget> widgets = new ArrayList<Widget>();
		for (Row row : this.rows) {
			widgets.addAll(row.widgets);
		}

		return widgets;
	}
}
