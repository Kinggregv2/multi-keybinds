package dev.keybindmods.multikeybinds.screen;

import com.mojang.blaze3d.platform.InputConstants;
import dev.keybindmods.multikeybinds.MultiBind;
import dev.keybindmods.multikeybinds.MultiBindManager;
import java.util.List;
import java.util.Objects;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/** Lists every trigger key with the actions it activates. */
public final class MultiBindsScreen extends Screen {
	private static final Component TITLE = Component.translatable("multikeybinds.title");
	private static final Component EMPTY = Component.translatable("multikeybinds.empty");
	private static final Component TRIGGER_LABEL = Component.translatable("multikeybinds.trigger");
	private static final Component REMOVE = Component.translatable("multikeybinds.remove");
	private static final Component ADD_ACTION = Component.translatable("multikeybinds.add_action");
	private static final Component NO_ACTIONS = Component.translatable("multikeybinds.no_actions").withStyle(ChatFormatting.GRAY);
	private static final Component DELAY_LABEL = Component.translatable("multikeybinds.delay");
	private static final Component DELAY_UNIT = Component.translatable("multikeybinds.delay.unit");
	private static final Component DELAY_TOOLTIP = Component.translatable("multikeybinds.delay.tooltip");
	private static final int GRAY = 0xFFA0A0A0;

	private final Screen parent;
	private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
	private BindList list;
	/** The multi keybind currently waiting for a key press, if any. */
	@Nullable
	private MultiBind selected;

	public MultiBindsScreen(final Screen parent) {
		super(TITLE);
		this.parent = parent;
	}

	@Override
	protected void init() {
		this.layout.addTitleHeader(this.title, this.font);
		this.list = this.layout.addToContents(new BindList());
		LinearLayout footer = this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
		footer.addChild(Button.builder(Component.translatable("multikeybinds.add_trigger"), button -> {
			MultiBind bind = new MultiBind(InputConstants.UNKNOWN);
			MultiBindManager.binds().add(bind);
			this.selected = bind;
			MultiBindManager.changed();
			this.list.rebuild();
			this.list.setScrollAmount(this.list.maxScrollAmount());
		}).build());
		footer.addChild(Button.builder(CommonComponents.GUI_DONE, button -> this.onClose()).build());
		this.layout.visitWidgets(widget -> this.addRenderableWidget(widget));
		this.repositionElements();
	}

	@Override
	protected void repositionElements() {
		this.layout.arrangeElements();
		this.list.updateSize(this.width, this.layout);
	}

	/** Called by the action picker after it changed a multi keybind. */
	void refreshList() {
		if (this.list != null) {
			this.list.rebuild();
		}
	}

	@Override
	public void onClose() {
		this.selected = null;
		if (this.parent instanceof KeyBindsScreen keyBindsScreen) {
			keyBindsScreen.refreshKeybindLabels();
		}

		this.minecraft.gui.setScreen(this.parent);
	}

	@Override
	public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
		if (this.selected != null) {
			this.selected.key = InputConstants.Type.MOUSE.getOrCreate(event.button());
			this.selected = null;
			MultiBindManager.changed();
			return true;
		}

		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean keyPressed(final KeyEvent event) {
		if (this.selected != null) {
			this.selected.key = event.isEscape() ? InputConstants.UNKNOWN : InputConstants.getKey(event);
			this.selected = null;
			MultiBindManager.changed();
			return true;
		}

		return super.keyPressed(event);
	}

	@Override
	public void extractRenderState(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {
		super.extractRenderState(graphics, mouseX, mouseY, a);
		if (MultiBindManager.binds().isEmpty()) {
			graphics.centeredText(this.font, EMPTY, this.width / 2, this.layout.getHeaderHeight() + this.layout.getContentHeight() / 2 - 4, GRAY);
		}
	}

	private final class BindList extends ContainerObjectSelectionList<Entry> {
		BindList() {
			super(
				MultiBindsScreen.this.minecraft,
				MultiBindsScreen.this.width,
				MultiBindsScreen.this.layout.getContentHeight(),
				MultiBindsScreen.this.layout.getHeaderHeight(),
				20
			);
			this.rebuild();
		}

		void rebuild() {
			double scroll = this.scrollAmount();
			this.clearEntries();

			for (MultiBind bind : MultiBindManager.binds()) {
				this.addEntry(new TriggerEntry(this, bind));
				if (bind.actions.isEmpty()) {
					this.addEntry(new TextEntry(NO_ACTIONS));
				}

				for (MultiBind.Step step : bind.actions) {
					this.addEntry(new ActionEntry(this, bind, step));
				}
			}

			this.setScrollAmount(scroll);
			this.refreshScrollAmount();
		}

		int buttonsRight() {
			return this.scrollBarX() - 10;
		}

		@Override
		public int getRowWidth() {
			return 340;
		}
	}

	private abstract static class Entry extends ContainerObjectSelectionList.Entry<Entry> {
	}

	private final class TriggerEntry extends Entry {
		private final BindList owner;
		private final MultiBind bind;
		private final Button keyButton;
		private final Button addButton;
		private final Button removeButton;

		TriggerEntry(final BindList owner, final MultiBind bind) {
			Objects.requireNonNull(MultiBindsScreen.this);
			this.owner = owner;
			this.bind = bind;
			this.keyButton = Button.builder(Component.empty(), button -> MultiBindsScreen.this.selected = bind).bounds(0, 0, 95, 20).build();
			this.addButton = Button.builder(
					ADD_ACTION, button -> MultiBindsScreen.this.minecraft.gui.setScreen(new ActionPickerScreen(MultiBindsScreen.this, bind))
				)
				.bounds(0, 0, 60, 20)
				.build();
			this.removeButton = Button.builder(REMOVE, button -> {
				MultiBindManager.binds().remove(bind);
				if (MultiBindsScreen.this.selected == bind) {
					MultiBindsScreen.this.selected = null;
				}

				MultiBindManager.changed();
				owner.rebuild();
			}).bounds(0, 0, 50, 20).build();
		}

		@Override
		public void extractContent(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final boolean hovered, final float a) {
			Component message = this.bind.key.getDisplayName();
			if (MultiBindsScreen.this.selected == this.bind) {
				message = Component.literal("> ")
					.append(message.copy().withStyle(ChatFormatting.WHITE, ChatFormatting.UNDERLINE))
					.append(" <")
					.withStyle(ChatFormatting.YELLOW);
			}

			this.keyButton.setMessage(message);
			int buttonY = this.getContentY() - 2;
			int removeX = this.owner.buttonsRight() - this.removeButton.getWidth();
			int addX = removeX - 5 - this.addButton.getWidth();
			int keyX = addX - 5 - this.keyButton.getWidth();
			this.removeButton.setPosition(removeX, buttonY);
			this.addButton.setPosition(addX, buttonY);
			this.keyButton.setPosition(keyX, buttonY);
			this.removeButton.extractRenderState(graphics, mouseX, mouseY, a);
			this.addButton.extractRenderState(graphics, mouseX, mouseY, a);
			this.keyButton.extractRenderState(graphics, mouseX, mouseY, a);
			graphics.text(MultiBindsScreen.this.font, TRIGGER_LABEL, this.getContentX(), this.getContentYMiddle() - 9 / 2, -1);
		}

		@Override
		public List<? extends GuiEventListener> children() {
			return List.of(this.keyButton, this.addButton, this.removeButton);
		}

		@Override
		public List<? extends NarratableEntry> narratables() {
			return List.of(this.keyButton, this.addButton, this.removeButton);
		}
	}

	private final class ActionEntry extends Entry {
		private final BindList owner;
		private final Component label;
		private final EditBox delayBox;
		private final Button removeButton;

		ActionEntry(final BindList owner, final MultiBind bind, final MultiBind.Step step) {
			Objects.requireNonNull(MultiBindsScreen.this);
			this.owner = owner;
			Component name = KeyMapping.get(step.action) != null
				? Component.translatable(step.action)
				: Component.translatable("multikeybinds.missing_action", step.action).withStyle(ChatFormatting.GRAY);
			this.label = Component.literal("    \u2192 ").append(name);
			this.delayBox = new EditBox(MultiBindsScreen.this.font, 0, 0, 40, 16, DELAY_LABEL);
			this.delayBox.setMaxLength(5);
			this.delayBox.setValue(Integer.toString(step.delayMs));
			this.delayBox.setTooltip(Tooltip.create(DELAY_TOOLTIP));
			this.delayBox.setResponder(value -> {
				String digits = value.replaceAll("[^0-9]", "");
				if (!digits.equals(value)) {
					this.delayBox.setValue(digits);
					return;
				}

				int delayMs = digits.isEmpty() ? 0 : MultiBindManager.clampDelay(Integer.parseInt(digits));
				if (delayMs != step.delayMs) {
					step.delayMs = delayMs;
					MultiBindManager.changed();
				}
			});
			this.removeButton = Button.builder(REMOVE, button -> {
				bind.actions.remove(step);
				MultiBindManager.changed();
				owner.rebuild();
			}).bounds(0, 0, 50, 20).build();
		}

		@Override
		public void extractContent(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final boolean hovered, final float a) {
			Font font = MultiBindsScreen.this.font;
			int textY = this.getContentYMiddle() - 9 / 2;
			int removeX = this.owner.buttonsRight() - this.removeButton.getWidth();
			int unitX = removeX - 5 - font.width(DELAY_UNIT);
			int boxX = unitX - 3 - this.delayBox.getWidth();
			this.removeButton.setPosition(removeX, this.getContentY() - 2);
			this.removeButton.extractRenderState(graphics, mouseX, mouseY, a);
			this.delayBox.setPosition(boxX, this.getContentY());
			this.delayBox.extractRenderState(graphics, mouseX, mouseY, a);
			graphics.text(font, DELAY_UNIT, unitX, textY, GRAY);
			graphics.text(font, DELAY_LABEL, boxX - 4 - font.width(DELAY_LABEL), textY, GRAY);
			graphics.text(font, this.label, this.getContentX(), textY, -1);
		}

		@Override
		public List<? extends GuiEventListener> children() {
			return List.of(this.delayBox, this.removeButton);
		}

		@Override
		public List<? extends NarratableEntry> narratables() {
			return List.of(this.delayBox, this.removeButton);
		}
	}

	private final class TextEntry extends Entry {
		private final Component label;

		TextEntry(final Component text) {
			Objects.requireNonNull(MultiBindsScreen.this);
			this.label = Component.literal("    ").append(text);
		}

		@Override
		public void extractContent(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final boolean hovered, final float a) {
			graphics.text(MultiBindsScreen.this.font, this.label, this.getContentX(), this.getContentYMiddle() - 9 / 2, -1);
		}

		@Override
		public List<? extends GuiEventListener> children() {
			return List.of();
		}

		@Override
		public List<? extends NarratableEntry> narratables() {
			return List.of();
		}
	}
}
