package dev.keybindmods.lib.mc;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
//? if >=1.21 {
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
//?} else if >=1.18 {
/*import net.minecraft.client.gui.screens.controls.KeyBindsScreen;
*///?} else
/*import net.minecraft.client.gui.screens.controls.ControlsScreen;*/

/** Puts vanilla buttons on vanilla screens. */
public final class McButtons {
	private McButtons() {
	}

	/** Implemented by a mixin on {@link Screen}. */
	public interface WidgetAdder {
		void keybindmodslib$addButton(Button button);
	}

	/** The screen that lists every key bind. */
	public static boolean isKeyBindsScreen(final Screen screen) {
		//? if >=1.18 {
		return screen instanceof KeyBindsScreen;
		//?} else
		/*return screen instanceof ControlsScreen;*/
	}

	/** Adds a button; {@code x} counts from the right edge when negative. */
	public static Button add(final Screen screen, final int x, final int y, final int width, final String label, final String tooltip, final Runnable onPress) {
		int left = x < 0 ? screen.width + x - width : x;
		//? if >=1.19.3 {
		Button button = Button.builder(Mc.text(label), b -> onPress.run())
			.bounds(left, y, width, 20)
			.tooltip(net.minecraft.client.gui.components.Tooltip.create(Mc.text(tooltip)))
			.build();
		//?} else if >=1.16 {
		/*Button button = new Button(left, y, width, 20, Mc.text(label), b -> onPress.run());
		*///?} else
		/*Button button = new Button(left, y, width, 20, label, b -> onPress.run());*/
		((WidgetAdder)screen).keybindmodslib$addButton(button);
		return button;
	}
}
