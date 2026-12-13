package dev.keybindmods.multikeybinds.core;

import dev.keybindmods.lib.Button;
import dev.keybindmods.lib.Gfx;
import dev.keybindmods.lib.Host;
import dev.keybindmods.lib.ScrollList;
import dev.keybindmods.lib.TextBox;
import dev.keybindmods.lib.Ui;
import dev.keybindmods.lib.UiScreen;

/** Lists every trigger key with the actions it activates. */
public final class MultiBindsUi extends UiScreen {
	private final Platform platform;
	private final ScrollList list = new ScrollList();
	/** The multi keybind currently waiting for a key press, if any. */
	private MultiBind selected;

	public MultiBindsUi(final Host host, final Platform platform) {
		super(host, host.translate("multikeybinds.title"));
		this.platform = platform;
	}

	@Override
	protected void init() {
		double scroll = this.list.scroll();
		this.list.bounds(this.width / 2 - 180, 24, 360, this.height - 34);
		this.addList(this.list);
		this.rebuild();
		this.list.setScroll(scroll);

		int y = this.height - 27;
		this.add(new Button(this.t("multikeybinds.add_trigger"), 150, () -> {
			MultiBind bind = new MultiBind(MultiBindManager.UNBOUND);
			MultiBindManager.binds().add(bind);
			this.selected = bind;
			MultiBindManager.changed();
			this.rebuild();
			this.list.scrollToEnd();
		})).at(this.width / 2 - 154, y);
		this.add(new Button(this.t("gui.done"), 150, this::close)).at(this.width / 2 + 4, y);
	}

	/** The picker that adds actions to {@code bind}. */
	public UiScreen actionPicker(final MultiBind bind) {
		return new ActionPickerUi(this, this.platform, bind);
	}

	/** Rebuilds the rows after the multi keybinds changed. */
	public void rebuild() {
		this.list.clear();
		for (MultiBind bind : MultiBindManager.binds()) {
			this.list.add(new TriggerRow(bind));
			if (bind.actions.isEmpty()) {
				this.list.add(new TextRow("    " + this.t("multikeybinds.no_actions"), Ui.GRAY));
			}

			for (MultiBind.Step step : bind.actions) {
				this.list.add(new ActionRow(bind, step));
			}
		}
	}

	@Override
	protected void renderExtra(final Gfx gfx, final int mx, final int my) {
		if (MultiBindManager.binds().isEmpty()) {
			String empty = this.t("multikeybinds.empty");
			gfx.text(empty, (this.width - gfx.width(empty)) / 2, (this.list.top + this.list.bottom) / 2 - 4, Ui.GRAY);
		}
	}

	@Override
	public boolean mouseClicked(final double mx, final double my, final int button) {
		if (this.selected != null) {
			this.selected.key = Ui.mouseKey(button);
			this.selected = null;
			MultiBindManager.changed();
			return true;
		}

		return super.mouseClicked(mx, my, button);
	}

	@Override
	public boolean keyPressed(final String key) {
		if (this.selected != null) {
			this.selected.key = "key.keyboard.escape".equals(key) ? MultiBindManager.UNBOUND : key;
			this.selected = null;
			MultiBindManager.changed();
			return true;
		}

		return super.keyPressed(key);
	}

	@Override
	public void removed() {
		this.selected = null;
	}

	private String keyName(final String key) {
		return MultiBindManager.UNBOUND.equals(key) ? this.t("multikeybinds.unbound") : this.host.keyDisplayName(key);
	}

	private final class TriggerRow extends ScrollList.Row {
		private final MultiBind bind;
		private final Button keyButton;
		private final Button addButton;
		private final Button removeButton;

		TriggerRow(final MultiBind bind) {
			this.bind = bind;
			this.keyButton = new Button("", 95, () -> MultiBindsUi.this.selected = bind);
			this.addButton = new Button(MultiBindsUi.this.t("multikeybinds.add_action"), 60,
				() -> MultiBindsUi.this.host.open(new ActionPickerUi(MultiBindsUi.this, MultiBindsUi.this.platform, bind)));
			this.removeButton = new Button(MultiBindsUi.this.t("multikeybinds.remove"), 50, () -> {
				MultiBindManager.binds().remove(bind);
				if (MultiBindsUi.this.selected == bind) {
					MultiBindsUi.this.selected = null;
				}

				MultiBindManager.changed();
				MultiBindsUi.this.rebuild();
			});
			this.widgets.add(this.keyButton);
			this.widgets.add(this.addButton);
			this.widgets.add(this.removeButton);
		}

		@Override
		public void layout(final Gfx gfx, final int left, final int top, final int width) {
			int right = left + width;
			this.removeButton.at(right - 50, top);
			this.addButton.at(right - 50 - 5 - 60, top);
			this.keyButton.at(right - 50 - 5 - 60 - 5 - 95, top);
			String name = MultiBindsUi.this.keyName(this.bind.key);
			this.keyButton.label = MultiBindsUi.this.selected == this.bind ? "> " + name + " <" : name;
		}

		@Override
		public void render(final Gfx gfx, final int left, final int top, final int width, final int mx, final int my, final boolean selected) {
			gfx.text(MultiBindsUi.this.t("multikeybinds.trigger"), left, top + 6, Ui.WHITE);
		}
	}

	private final class ActionRow extends ScrollList.Row {
		private final String label;
		private final boolean missing;
		private final TextBox delayBox;
		private final Button removeButton;

		ActionRow(final MultiBind bind, final MultiBind.Step step) {
			this.missing = MultiBindsUi.this.platform.mapping(step.action) == null;
			String name = MultiBindsUi.this.host.hasTranslation(step.action) ? MultiBindsUi.this.t(step.action) : step.action;
			this.label = "    → " + (this.missing ? MultiBindsUi.this.t("multikeybinds.missing_action", step.action) : name);
			this.delayBox = new TextBox(40, 16).maxLength(5).digitsOnly();
			this.delayBox.setValue(Integer.toString(step.delayMs));
			this.delayBox.tooltip = MultiBindsUi.this.t("multikeybinds.delay.tooltip");
			this.delayBox.listener(value -> {
				int delayMs = value.isEmpty() ? 0 : MultiBindManager.clampDelay(Integer.parseInt(value));
				if (delayMs != step.delayMs) {
					step.delayMs = delayMs;
					MultiBindManager.changed();
				}
			});
			this.removeButton = new Button(MultiBindsUi.this.t("multikeybinds.remove"), 50, () -> {
				bind.actions.remove(step);
				MultiBindManager.changed();
				MultiBindsUi.this.rebuild();
			});
			this.widgets.add(this.delayBox);
			this.widgets.add(this.removeButton);
		}

		@Override
		public void layout(final Gfx gfx, final int left, final int top, final int width) {
			int right = left + width;
			int unitX = right - 50 - 5 - gfx.width(MultiBindsUi.this.t("multikeybinds.delay.unit"));
			this.removeButton.at(right - 50, top);
			this.delayBox.at(unitX - 3 - 40, top + 2);
		}

		@Override
		public void render(final Gfx gfx, final int left, final int top, final int width, final int mx, final int my, final boolean selected) {
			String unit = MultiBindsUi.this.t("multikeybinds.delay.unit");
			String wait = MultiBindsUi.this.t("multikeybinds.delay");
			int unitX = left + width - 50 - 5 - gfx.width(unit);
			int boxX = unitX - 3 - 40;
			gfx.text(unit, unitX, top + 6, Ui.GRAY);
			gfx.text(wait, boxX - 4 - gfx.width(wait), top + 6, Ui.GRAY);
			int labelWidth = boxX - 8 - gfx.width(wait) - left;
			gfx.text(Ui.ellipsize(gfx, this.label, labelWidth), left, top + 6, this.missing ? Ui.GRAY : Ui.WHITE);
		}
	}

	private static final class TextRow extends ScrollList.Row {
		private final String text;
		private final int color;

		TextRow(final String text, final int color) {
			this.text = text;
			this.color = color;
		}

		@Override
		public int height() {
			return 14;
		}

		@Override
		public void render(final Gfx gfx, final int left, final int top, final int width, final int mx, final int my, final boolean selected) {
			gfx.text(this.text, left, top + 3, this.color);
		}
	}
}
