package dev.keybindmods.keybindprofiles.screen;

import dev.keybindmods.keybindprofiles.Profile;
import dev.keybindmods.keybindprofiles.ProfileManager;
import java.util.Objects;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/** Lists the keybind profiles and lets the player switch, create, rename and delete them. */
public final class ProfilesScreen extends Screen {
	private static final Component TITLE = Component.translatable("keybindprofiles.title");
	private static final Component NAME_HINT = Component.translatable("keybindprofiles.name_hint").withStyle(EditBox.SEARCH_HINT_STYLE);
	private static final Component ACTIVE = Component.translatable("keybindprofiles.active").withStyle(ChatFormatting.GREEN);
	private static final int FOOTER_HEIGHT = 60;

	@Nullable
	private final Screen parent;
	/** The "Profile: ..." button on the Key Binds screen that opened this screen, if any. */
	@Nullable
	private final Button openButton;
	private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
	private ProfileList list;
	private EditBox nameBox;
	private Button createButton;
	private Button renameButton;
	private Button switchButton;
	private Button deleteButton;

	public ProfilesScreen(@Nullable final Screen parent, @Nullable final Button openButton) {
		super(TITLE);
		this.parent = parent;
		this.openButton = openButton;
		this.layout.setFooterHeight(FOOTER_HEIGHT);
	}

	@Override
	protected void init() {
		this.layout.addTitleHeader(this.title, this.font);
		this.list = this.layout.addToContents(new ProfileList());

		LinearLayout footer = this.layout.addToFooter(LinearLayout.vertical().spacing(4));
		footer.defaultCellSetting().alignHorizontallyCenter();

		LinearLayout nameRow = footer.addChild(LinearLayout.horizontal().spacing(4));
		this.nameBox = nameRow.addChild(new EditBox(this.font, 0, 0, 150, 20, Component.translatable("keybindprofiles.name_hint")));
		this.nameBox.setMaxLength(ProfileManager.MAX_NAME_LENGTH);
		this.nameBox.setHint(NAME_HINT);
		this.createButton = nameRow.addChild(
			Button.builder(Component.translatable("keybindprofiles.create"), button -> this.create())
				.width(74)
				.tooltip(Tooltip.create(Component.translatable("keybindprofiles.create.tooltip")))
				.build()
		);
		this.renameButton = nameRow.addChild(
			Button.builder(Component.translatable("keybindprofiles.rename"), button -> this.rename())
				.width(74)
				.tooltip(Tooltip.create(Component.translatable("keybindprofiles.rename.tooltip")))
				.build()
		);

		LinearLayout actionRow = footer.addChild(LinearLayout.horizontal().spacing(4));
		this.switchButton = actionRow.addChild(
			Button.builder(Component.translatable("keybindprofiles.switch"), button -> this.switchToSelected()).width(100).build()
		);
		this.deleteButton = actionRow.addChild(
			Button.builder(Component.translatable("keybindprofiles.delete"), button -> this.confirmDelete()).width(100).build()
		);
		actionRow.addChild(Button.builder(CommonComponents.GUI_DONE, button -> this.onClose()).width(100).build());

		this.layout.visitWidgets(widget -> this.addRenderableWidget(widget));
		this.repositionElements();
	}

	@Override
	protected void repositionElements() {
		this.layout.arrangeElements();
		this.list.updateSize(this.width, this.layout);
	}

	@Override
	public void onClose() {
		if (this.openButton != null) {
			this.openButton.setMessage(Component.translatable("keybindprofiles.open", ProfileManager.active().name));
		}

		if (this.parent instanceof KeyBindsScreen keyBindsScreen) {
			keyBindsScreen.refreshKeybindLabels();
		}

		this.minecraft.gui.setScreen(this.parent);
	}

	@Override
	public void extractRenderState(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {
		Profile selected = this.selectedProfile();
		String name = this.nameBox.getValue();
		this.createButton.active = ProfileManager.isNameAvailable(name, null);
		this.renameButton.active = selected != null && !name.trim().equals(selected.name) && ProfileManager.isNameAvailable(name, selected);
		this.switchButton.active = selected != null && selected != ProfileManager.active();
		this.deleteButton.active = selected != null && ProfileManager.profiles().size() > 1;
		super.extractRenderState(graphics, mouseX, mouseY, a);
	}

	@Nullable
	private Profile selectedProfile() {
		ProfileEntry entry = this.list.getSelected();
		return entry == null ? null : entry.profile;
	}

	private void create() {
		Profile profile = ProfileManager.create(this.nameBox.getValue());
		if (profile != null) {
			this.nameBox.setValue("");
			this.list.rebuild(profile);
		}
	}

	private void rename() {
		Profile selected = this.selectedProfile();
		if (selected != null && ProfileManager.rename(selected, this.nameBox.getValue())) {
			this.nameBox.setValue("");
			this.list.rebuild(selected);
		}
	}

	private void switchToSelected() {
		Profile selected = this.selectedProfile();
		if (selected != null) {
			ProfileManager.switchTo(selected);
		}
	}

	private void confirmDelete() {
		Profile selected = this.selectedProfile();
		if (selected == null) {
			return;
		}

		this.minecraft.gui.setScreen(new ConfirmScreen(confirmed -> {
			if (confirmed) {
				ProfileManager.delete(selected);
			}

			this.minecraft.gui.setScreen(this);
			this.list.rebuild(ProfileManager.active());
		}, Component.translatable("keybindprofiles.delete.title"), Component.translatable("keybindprofiles.delete.message", selected.name)));
	}

	private final class ProfileList extends ObjectSelectionList<ProfileEntry> {
		ProfileList() {
			super(
				ProfilesScreen.this.minecraft,
				ProfilesScreen.this.width,
				ProfilesScreen.this.layout.getContentHeight(),
				ProfilesScreen.this.layout.getHeaderHeight(),
				18
			);
			this.rebuild(ProfileManager.active());
		}

		void rebuild(@Nullable final Profile select) {
			this.clearEntries();
			this.setSelected(null);

			for (Profile profile : ProfileManager.profiles()) {
				ProfileEntry entry = new ProfileEntry(profile);
				this.addEntry(entry);
				if (profile == select) {
					this.setSelected(entry);
				}
			}

			this.refreshScrollAmount();
			if (this.getSelected() != null) {
				this.centerScrollOn(this.getSelected());
			}
		}

		@Override
		public int getRowWidth() {
			return 280;
		}
	}

	private final class ProfileEntry extends ObjectSelectionList.Entry<ProfileEntry> {
		private final Profile profile;

		ProfileEntry(final Profile profile) {
			Objects.requireNonNull(ProfilesScreen.this);
			this.profile = profile;
		}

		@Override
		public void extractContent(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final boolean hovered, final float a) {
			int y = this.getContentYMiddle() - 9 / 2;
			graphics.text(ProfilesScreen.this.font, this.profile.name, this.getContentX() + 2, y, -1);
			if (this.profile == ProfileManager.active()) {
				graphics.text(ProfilesScreen.this.font, ACTIVE, this.getContentRight() - 2 - ProfilesScreen.this.font.width(ACTIVE), y, -1);
			}
		}

		@Override
		public boolean keyPressed(final KeyEvent event) {
			if (event.isSelection()) {
				ProfilesScreen.this.list.setSelected(this);
				ProfilesScreen.this.switchToSelected();
				return true;
			}

			return super.keyPressed(event);
		}

		@Override
		public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
			ProfilesScreen.this.list.setSelected(this);
			if (doubleClick) {
				ProfilesScreen.this.switchToSelected();
			}

			return super.mouseClicked(event, doubleClick);
		}

		@Override
		public Component getNarration() {
			return Component.translatable("narrator.select", this.profile.name);
		}
	}
}
