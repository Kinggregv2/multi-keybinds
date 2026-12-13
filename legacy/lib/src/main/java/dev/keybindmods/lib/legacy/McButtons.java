package dev.keybindmods.lib.legacy;

import dev.keybindmods.lib.legacy.mixin.ScreenAccess;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.menu.options.ControlsOptionsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;

/** Puts vanilla buttons on vanilla screens. */
public final class McButtons {
	private McButtons() {
	}

	/** A button that runs its own action. */
	public static final class ActionButton extends ButtonWidget {
		public final Runnable onPress;

		ActionButton(final int x, final int y, final int width, final String label, final Runnable onPress) {
			super(0x6B6D0000 + (label.hashCode() & 0xFFFF), x, y, width, 20, label);
			this.onPress = onPress;
		}

		//? if >=1.13 {
		/*@Override
		public void click(final double x, final double y) {
			this.onPress.run();
		}
		*///?}
	}

	/** The screen that lists every key bind. */
	public static boolean isKeyBindsScreen(final Screen screen) {
		return screen instanceof ControlsOptionsScreen;
	}

	/** Adds a button; {@code x} counts from the right edge when negative. */
	public static ButtonWidget add(final Screen screen, final int x, final int y, final int width, final String label, final Runnable onPress) {
		int left = x < 0 ? screen.width + x - width : x;
		ActionButton button = new ActionButton(left, y, width, label, onPress);
		//? if >=1.13 {
		/*((ScreenAccess)screen).keybindmodslib$addButton(button);
		*///?} else
		((ScreenAccess)screen).keybindmodslib$buttons().add(button);
		return button;
	}
}
