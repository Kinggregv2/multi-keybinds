package dev.keybindmods.lib.mc;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
//? if >=1.20.5 {
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
//?} else
/*import net.minecraft.client.gui.screens.controls.KeyBindsScreen;*/

/** Puts vanilla buttons on vanilla screens. */
public final class McButtons {
	private McButtons() {
	}

	/** Implemented by a mixin on {@link Screen}. */
	public interface WidgetAdder {
		void keybindmodslib$addButton(Button button);
	}

	public static boolean isKeyBindsScreen(final Screen screen) {
		return screen instanceof KeyBindsScreen;
	}

	/** Adds a button; {@code x} counts from the right edge when negative. */
	public static Button add(final Screen screen, final int x, final int y, final int width, final String label, final String tooltip, final Runnable onPress) {
		int left = x < 0 ? screen.width + x - width : x;
		Button button = Button.builder(Component.literal(label), b -> onPress.run())
			.bounds(left, y, width, 20)
			.tooltip(Tooltip.create(Component.literal(tooltip)))
			.build();
		((WidgetAdder)screen).keybindmodslib$addButton(button);
		return button;
	}

	public static void setLabel(final Button button, final String label) {
		button.setMessage(Component.literal(label));
	}
}
