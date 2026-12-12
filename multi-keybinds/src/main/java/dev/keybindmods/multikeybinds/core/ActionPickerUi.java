package dev.keybindmods.multikeybinds.core;

import dev.keybindmods.lib.Button;
import dev.keybindmods.lib.Gfx;
import dev.keybindmods.lib.ScrollList;
import dev.keybindmods.lib.TextBox;
import dev.keybindmods.lib.Ui;
import dev.keybindmods.lib.UiScreen;
import java.util.Locale;

/** Searchable list of every key mapping in the game; picking one adds it to a multi keybind. */
final class ActionPickerUi extends UiScreen {
	private final MultiBindsUi parent;
	private final Platform platform;
	private final MultiBind bind;
	private final ScrollList list = new ScrollList().selectable();
	private final TextBox search = new TextBox(200, 15);

	ActionPickerUi(final MultiBindsUi parent, final Platform platform, final MultiBind bind) {
		super(parent.host, parent.host.translate("multikeybinds.picker.title",
			MultiBindManager.UNBOUND.equals(bind.key) ? parent.host.translate("multikeybinds.picker.unbound_trigger") : parent.host.keyDisplayName(bind.key)));
		this.parent = parent;
		this.platform = platform;
		this.bind = bind;
		this.search.hint(parent.host.translate("multikeybinds.picker.search")).maxLength(64).listener(this::filter);
	}

	@Override
	protected void init() {
		this.add(this.search).at(this.width / 2 - 100, 22);
		this.focus(this.search);
		this.list.bounds(this.width / 2 - 180, 42, 360, this.height - 34);
		this.addList(this.list);
		this.filter(this.search.value());
		this.add(new Button(this.t("gui.cancel"), 200, this::close)).at(this.width / 2 - 100, this.height - 27);
	}

	private void filter(final String filter) {
		String needle = filter.toLowerCase(Locale.ROOT);
		this.list.clear();
		for (Platform.Action action : this.platform.actions()) {
			if (needle.isEmpty() || (action.name + " " + action.category).toLowerCase(Locale.ROOT).contains(needle)) {
				this.list.add(new ActionRow(action));
			}
		}

		this.list.setScroll(0);
		if (!this.list.rows().isEmpty()) {
			this.list.select(this.list.rows().get(0));
		}
	}

	@Override
	public boolean keyPressed(final String key) {
		if ("key.keyboard.enter".equals(key) || "key.keyboard.keypad.enter".equals(key)) {
			ScrollList.Row selected = this.list.selected();
			if (selected != null) {
				this.pick(((ActionRow)selected).action);
			}

			return true;
		}

		if ("key.keyboard.down".equals(key) || "key.keyboard.up".equals(key)) {
			int index = this.list.rows().indexOf(this.list.selected()) + ("key.keyboard.down".equals(key) ? 1 : -1);
			if (index >= 0 && index < this.list.rows().size()) {
				this.list.select(this.list.rows().get(index));
				this.list.show(this.list.selected());
			}

			return true;
		}

		return super.keyPressed(key);
	}

	private void pick(final Platform.Action action) {
		this.bind.actions.add(new MultiBind.Step(action.id, 0));
		MultiBindManager.changed();
		this.parent.rebuild();
		this.close();
	}

	private final class ActionRow extends ScrollList.Row {
		final Platform.Action action;

		ActionRow(final Platform.Action action) {
			this.action = action;
		}

		@Override
		public int height() {
			return 18;
		}

		@Override
		public void render(final Gfx gfx, final int left, final int top, final int width, final int mx, final int my, final boolean selected) {
			gfx.text(this.action.category, left + width - 2 - gfx.width(this.action.category), top + 5, Ui.GRAY);
			gfx.text(Ui.ellipsize(gfx, this.action.name, width - 12 - gfx.width(this.action.category)), left + 2, top + 5, Ui.WHITE);
		}

		@Override
		public boolean clicked(final int button, final boolean doubleClick) {
			ActionPickerUi.this.pick(this.action);
			return true;
		}
	}
}
