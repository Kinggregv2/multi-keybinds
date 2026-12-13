package dev.keybindmods.keybindprofiles.core;

import dev.keybindmods.lib.Button;
import dev.keybindmods.lib.ConfirmScreen;
import dev.keybindmods.lib.Gfx;
import dev.keybindmods.lib.Host;
import dev.keybindmods.lib.ScrollList;
import dev.keybindmods.lib.TextBox;
import dev.keybindmods.lib.Ui;
import dev.keybindmods.lib.UiScreen;

/** Lists the keybind profiles and lets the player switch, create, rename and delete them. */
public final class ProfilesUi extends UiScreen {
	private final ScrollList list = new ScrollList().selectable();
	private final TextBox nameBox = new TextBox(150, 20);
	private Button createButton;
	private Button renameButton;
	private Button switchButton;
	private Button deleteButton;
	private Profile selectOnInit;

	public ProfilesUi(final Host host) {
		super(host, host.translate("keybindprofiles.title"));
		this.nameBox.maxLength(ProfileManager.MAX_NAME_LENGTH).hint(host.translate("keybindprofiles.name_hint"));
		this.selectOnInit = ProfileManager.active();
	}

	@Override
	protected void init() {
		Profile selected = this.selectedProfile();
		if (selected != null) {
			this.selectOnInit = selected;
		}

		this.list.bounds(this.width / 2 - 140, 24, 280, this.height - 60);
		this.addList(this.list);
		this.rebuild(this.selectOnInit);

		int center = this.width / 2;
		int row1 = this.height - 52;
		int row2 = this.height - 27;
		this.add(this.nameBox).at(center - 154, row1);
		this.createButton = this.add(new Button(this.t("keybindprofiles.create"), 74, this::create)
			.tooltip(this.t("keybindprofiles.create.tooltip")));
		this.createButton.at(center, row1);
		this.renameButton = this.add(new Button(this.t("keybindprofiles.rename"), 74, this::rename)
			.tooltip(this.t("keybindprofiles.rename.tooltip")));
		this.renameButton.at(center + 78, row1);
		this.switchButton = this.add(new Button(this.t("keybindprofiles.switch"), 100, this::switchToSelected));
		this.switchButton.at(center - 154, row2);
		this.deleteButton = this.add(new Button(this.t("keybindprofiles.delete"), 100, this::confirmDelete));
		this.deleteButton.at(center - 50, row2);
		this.add(new Button(this.t("gui.done"), 100, this::close)).at(center + 54, row2);
	}

	@Override
	public void render(final Gfx gfx, final int mx, final int my) {
		Profile selected = this.selectedProfile();
		String name = this.nameBox.value();
		this.createButton.active = ProfileManager.isNameAvailable(name, null);
		this.renameButton.active = selected != null && !name.trim().equals(selected.name) && ProfileManager.isNameAvailable(name, selected);
		this.switchButton.active = selected != null && selected != ProfileManager.active();
		this.deleteButton.active = selected != null && ProfileManager.profiles().size() > 1;
		super.render(gfx, mx, my);
	}

	@Override
	public boolean keyPressed(final String key) {
		if (this.nameBox.isFocused() && ("key.keyboard.enter".equals(key) || "key.keyboard.keypad.enter".equals(key))) {
			if (this.createButton.active) {
				this.create();
			}

			return true;
		}

		return super.keyPressed(key);
	}

	private Profile selectedProfile() {
		ScrollList.Row row = this.list.selected();
		return row == null ? null : ((ProfileRow)row).profile;
	}

	private void rebuild(final Profile select) {
		this.list.clear();
		for (Profile profile : ProfileManager.profiles()) {
			ProfileRow row = new ProfileRow(profile);
			this.list.add(row);
			if (profile == select) {
				this.list.select(row);
			}
		}

		if (this.list.selected() != null) {
			this.list.show(this.list.selected());
		}
	}

	private void create() {
		Profile profile = ProfileManager.create(this.nameBox.value());
		if (profile != null) {
			this.nameBox.setValue("");
			this.rebuild(profile);
		}
	}

	private void rename() {
		Profile selected = this.selectedProfile();
		if (selected != null && ProfileManager.rename(selected, this.nameBox.value())) {
			this.nameBox.setValue("");
			this.rebuild(selected);
		}
	}

	private void switchToSelected() {
		Profile selected = this.selectedProfile();
		if (selected != null) {
			ProfileManager.switchTo(selected);
		}
	}

	private void confirmDelete() {
		final Profile selected = this.selectedProfile();
		if (selected == null) {
			return;
		}

		this.host.open(new ConfirmScreen(this.host, this.t("keybindprofiles.delete.title"), this.t("keybindprofiles.delete.message", selected.name),
			yes -> {
				if (yes) {
					ProfileManager.delete(selected);
				}

				this.selectOnInit = ProfileManager.active();
				this.rebuild(ProfileManager.active());
			}));
	}

	private final class ProfileRow extends ScrollList.Row {
		final Profile profile;

		ProfileRow(final Profile profile) {
			this.profile = profile;
		}

		@Override
		public int height() {
			return 18;
		}

		@Override
		public void render(final Gfx gfx, final int left, final int top, final int width, final int mx, final int my, final boolean selected) {
			String active = ProfilesUi.this.t("keybindprofiles.active");
			boolean isActive = this.profile == ProfileManager.active();
			gfx.text(Ui.ellipsize(gfx, this.profile.name, width - 12 - (isActive ? gfx.width(active) : 0)), left + 2, top + 5, Ui.WHITE);
			if (isActive) {
				gfx.text(active, left + width - 2 - gfx.width(active), top + 5, Ui.GREEN);
			}
		}

		@Override
		public boolean clicked(final int button, final boolean doubleClick) {
			if (doubleClick) {
				ProfilesUi.this.switchToSelected();
			}

			return true;
		}
	}
}
