package dev.keybindmods.lib.mc;

import com.mojang.blaze3d.platform.InputConstants;
import dev.keybindmods.lib.mixin.KeyMappingAccess;
import net.minecraft.client.KeyMapping;

/** Key and key mapping helpers for this version. */
public final class McKeys {
	private McKeys() {
	}

	public static boolean isKeyboardKeyDown(final InputConstants.Key key) {
		//? if >=26.3 {
		if (key.getType() != InputConstants.Type.KEYBOARD) {
		//?} else
		/*if (key.getType() != InputConstants.Type.KEYSYM) {*/
			return false;
		}

		//? if >=26.3 {
		return InputConstants.isKeyDown(key.getValue());
		//?} else if >=1.21.9 {
		/*return InputConstants.isKeyDown(Mc.client().getWindow(), key.getValue());
		*///?} else
		/*return InputConstants.isKeyDown(Mc.windowHandle(), key.getValue());*/
	}

	/** The key mapping registered under {@code name}, or {@code null}. */
	public static KeyMapping get(final String name) {
		//? if >=1.21.4 {
		return KeyMapping.get(name);
		//?} else
		/*return KeyMappingAccess.keybindmodslib$all().get(name);*/
	}

	public static InputConstants.Key boundKey(final KeyMapping mapping) {
		return ((KeyMappingAccess)mapping).keybindmodslib$getKey();
	}

	public static void click(final KeyMapping mapping) {
		KeyMappingAccess access = (KeyMappingAccess)mapping;
		access.keybindmodslib$setClickCount(access.keybindmodslib$getClickCount() + 1);
	}

	public static void setDown(final KeyMapping mapping, final boolean down) {
		//? if >=1.15 {
		mapping.setDown(down);
		//?} else
		/*((KeyMappingAccess)mapping).keybindmodslib$setDown(down);*/
	}

	public static boolean isToggle(final KeyMapping mapping) {
		//? if >=1.15 {
		return mapping instanceof net.minecraft.client.ToggleKeyMapping;
		//?} else
		/*return false;*/
	}

	/** A new, unbound key mapping. */
	public static KeyMapping newMapping(final String name, final String category, final String modId) {
		//? if >=1.21.9 {
		return new KeyMapping(name, InputConstants.UNKNOWN.getValue(), category(modId));
		//?} else {
		/*// Vanilla sorts the key list by category and fails on categories it does not know.
		java.util.Map<String, Integer> order = KeyMappingAccess.keybindmodslib$categorySortOrder();
		if (!order.containsKey(category)) {
			int last = 0;
			for (Integer index : order.values()) {
				last = Math.max(last, index);
			}

			order.put(category, last + 1);
		}

		return new KeyMapping(name, InputConstants.UNKNOWN.getValue(), category);
		*///?}
	}

	//? if >=1.21.9 {
	private static final java.util.Map<String, KeyMapping.Category> CATEGORIES = new java.util.HashMap<String, KeyMapping.Category>();

	private static KeyMapping.Category category(final String modId) {
		KeyMapping.Category category = CATEGORIES.get(modId);
		if (category == null) {
			//? if >=1.21.11 {
			category = KeyMapping.Category.register(net.minecraft.resources.Identifier.fromNamespaceAndPath(modId, "main"));
			//?} else
			/*category = KeyMapping.Category.register(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(modId, "main"));*/
			CATEGORIES.put(modId, category);
		}

		return category;
	}
	//?}

	/** Presses every mapping whose key is physically held (after a screen closed or binds changed). */
	public static void setAll() {
		KeyMapping.setAll();
	}

	/** The translated name of the category the mapping is listed under. */
	public static String categoryName(final KeyMapping mapping) {
		//? if >=1.21.9 {
		return mapping.getCategory().label().getString();
		//?} else
		/*return Mc.INSTANCE.translate(mapping.getCategory());*/
	}
}
