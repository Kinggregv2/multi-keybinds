package dev.keybindmods.multikeybinds.core;

import java.io.File;
import java.util.List;

/**
 * What the version-neutral logic needs from the running Minecraft version.
 * Key mappings are passed around as plain objects; keys use the names from {@link MultiBind#key}.
 */
public interface Platform {
	File configDir();

	/** The key mapping registered under {@code id}, or {@code null} if this game has none. */
	Object mapping(String id);

	/** The name of the key {@code mapping} is bound to, in the same form as {@link MultiBind#key}. */
	String boundKey(Object mapping);

	/** Counts one press of {@code mapping}, as if its own key had been pressed. */
	void click(Object mapping);

	void setDown(Object mapping, boolean down);

	/** Toggle mappings (sneak/sprint toggles) must not be forced down when keys are re-read. */
	boolean isToggle(Object mapping);

	/** Whether the keyboard key with this name is physically held right now. */
	boolean isKeyboardKeyDown(String key);

	boolean isScreenOpen();

	void warn(String message, Throwable error);

	/** Every key mapping in the game, in the order the controls screen shows them. */
	List<Action> actions();

	/** A key mapping as the action picker shows it. */
	final class Action {
		public final String id;
		/** Already translated. */
		public final String name;
		/** Already translated. */
		public final String category;

		public Action(final String id, final String name, final String category) {
			this.id = id;
			this.name = name;
			this.category = category;
		}
	}
}
