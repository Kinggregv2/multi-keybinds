package dev.keybindmods.lib.legacy.mixin;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import org.spongepowered.asm.mixin.Mixin;
//? if >=1.13 {
/*import org.spongepowered.asm.mixin.gen.Invoker;
*///?} else
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Screen.class)
public interface ScreenAccess {
	//? if >=1.13 {
	/*@Invoker("addButton")
	<T extends ButtonWidget> T keybindmodslib$addButton(T button);
	*///?} else {
	@Accessor("buttons")
	java.util.List<ButtonWidget> keybindmodslib$buttons();
	//?}
}
