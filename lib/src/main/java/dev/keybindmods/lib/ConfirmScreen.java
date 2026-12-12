package dev.keybindmods.lib;

import java.util.List;

/** Yes/no question. */
public final class ConfirmScreen extends UiScreen {
	public interface Answer {
		void answered(boolean yes);
	}

	private final String message;
	private final Answer answer;

	public ConfirmScreen(final Host host, final String title, final String message, final Answer answer) {
		super(host, title);
		this.message = message;
		this.answer = answer;
	}

	@Override
	protected void init() {
		int y = this.height / 2 + 10;
		this.add(new Button(this.t("gui.yes"), 100, () -> {
			this.close();
			this.answer.answered(true);
		})).at(this.width / 2 - 104, y);
		this.add(new Button(this.t("gui.no"), 100, () -> {
			this.close();
			this.answer.answered(false);
		})).at(this.width / 2 + 4, y);
	}

	@Override
	protected void renderExtra(final Gfx gfx, final int mx, final int my) {
		List<String> lines = wrap(gfx, this.message, Math.min(300, this.width - 20));
		int y = this.height / 2 - 10 - lines.size() * 10;
		for (String line : lines) {
			gfx.text(line, (this.width - gfx.width(line)) / 2, y, Ui.GRAY);
			y += 10;
		}
	}

	@Override
	public void render(final Gfx gfx, final int mx, final int my) {
		gfx.fill(0, 0, this.width, this.height, 0xC0101010);
		gfx.text(this.title, (this.width - gfx.width(this.title)) / 2, this.height / 2 - 50, Ui.WHITE);
		this.renderExtra(gfx, mx, my);
		for (Widget widget : this.widgets) {
			widget.render(gfx, mx, my);
		}
	}
}
