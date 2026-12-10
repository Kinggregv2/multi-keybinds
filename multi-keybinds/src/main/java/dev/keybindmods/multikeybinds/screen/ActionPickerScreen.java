package dev.keybindmods.multikeybinds.screen;

import com.mojang.blaze3d.platform.InputConstants;
import dev.keybindmods.multikeybinds.MultiBind;
import dev.keybindmods.multikeybinds.MultiBindManager;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** Searchable list of every key mapping in the game; picking one adds it to a multi keybind. */
final class ActionPickerScreen extends Screen {
	private static final Component SEARCH_HINT = Component.translatable("multikeybinds.picker.search").withStyle(EditBox.SEARCH_HINT_STYLE);
	private static final int GRAY = 0xFFA0A0A0;

	private final MultiBindsScreen parent;
	private final MultiBind bind;
	private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
	private ActionList list;
	private EditBox search;

	ActionPickerScreen(final MultiBindsScreen parent, final MultiBind bind) {
		super(Component.translatable(
			"multikeybinds.picker.title",
			bind.key.equals(InputConstants.UNKNOWN) ? Component.translatable("multikeybinds.picker.unbound_trigger") : bind.key.getDisplayName()
		));
		this.parent = parent;
		this.bind = bind;
	}

	@Override
	protected void init() {
		LinearLayout header = this.layout.addToHeader(LinearLayout.vertical().spacing(4));
		header.defaultCellSetting().alignHorizontallyCenter();
		header.addChild(new StringWidget(this.title, this.font));
		this.search = header.addChild(new EditBox(this.font, 0, 0, 200, 15, Component.empty()));
		this.search.setHint(SEARCH_HINT);
		this.search.setResponder(filter -> {
			if (this.list != null) {
				this.list.filter(filter);
			}
		});
		this.layout.setHeaderHeight(12 + 9 + 15);
		this.list = this.layout.addToContents(new ActionList());
		this.layout.addToFooter(Button.builder(CommonComponents.GUI_CANCEL, button -> this.onClose()).width(200).build());
		this.layout.visitWidgets(widget -> this.addRenderableWidget(widget));
		this.repositionElements();
	}

	@Override
	protected void setInitialFocus() {
		this.setInitialFocus(this.search);
	}

	@Override
	protected void repositionElements() {
		this.layout.arrangeElements();
		this.list.updateSize(this.width, this.layout);
	}

	@Override
	public void onClose() {
		this.minecraft.gui.setScreen(this.parent);
	}

	private void pick(final KeyMapping mapping) {
		if (!this.bind.actions.contains(mapping.getName())) {
			this.bind.actions.add(mapping.getName());
			MultiBindManager.changed();
		}

		this.parent.refreshList();
		this.minecraft.gui.setScreen(this.parent);
	}

	private final class ActionList extends ObjectSelectionList<ActionEntry> {
		private final List<ActionEntry> all = new ArrayList<>();

		ActionList() {
			super(
				ActionPickerScreen.this.minecraft,
				ActionPickerScreen.this.width,
				ActionPickerScreen.this.layout.getContentHeight(),
				ActionPickerScreen.this.layout.getHeaderHeight(),
				18
			);
			KeyMapping[] mappings = ActionPickerScreen.this.minecraft.options.keyMappings.clone();
			Arrays.sort(mappings);

			for (KeyMapping mapping : mappings) {
				if (!ActionPickerScreen.this.bind.actions.contains(mapping.getName())) {
					ActionEntry entry = new ActionEntry(mapping);
					this.all.add(entry);
					this.addEntry(entry);
				}
			}
		}

		void filter(final String filter) {
			String needle = filter.toLowerCase(Locale.ROOT);
			this.replaceEntries(this.all.stream().filter(entry -> needle.isEmpty() || entry.searchText.contains(needle)).toList());
			this.refreshScrollAmount();
		}

		@Override
		public int getRowWidth() {
			return 340;
		}
	}

	private final class ActionEntry extends ObjectSelectionList.Entry<ActionEntry> {
		private final KeyMapping mapping;
		private final Component name;
		private final Component category;
		private final String searchText;

		ActionEntry(final KeyMapping mapping) {
			Objects.requireNonNull(ActionPickerScreen.this);
			this.mapping = mapping;
			this.name = Component.translatable(mapping.getName());
			this.category = mapping.getCategory().label();
			this.searchText = (this.name.getString() + " " + this.category.getString()).toLowerCase(Locale.ROOT);
		}

		@Override
		public void extractContent(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final boolean hovered, final float a) {
			int y = this.getContentYMiddle() - 9 / 2;
			graphics.text(ActionPickerScreen.this.font, this.name, this.getContentX() + 2, y, -1);
			graphics.text(
				ActionPickerScreen.this.font, this.category, this.getContentRight() - 2 - ActionPickerScreen.this.font.width(this.category), y, GRAY
			);
		}

		@Override
		public boolean keyPressed(final KeyEvent event) {
			if (event.isSelection()) {
				ActionPickerScreen.this.pick(this.mapping);
				return true;
			}

			return super.keyPressed(event);
		}

		@Override
		public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
			ActionPickerScreen.this.pick(this.mapping);
			return true;
		}

		@Override
		public Component getNarration() {
			return Component.translatable("narrator.select", this.name);
		}
	}
}
