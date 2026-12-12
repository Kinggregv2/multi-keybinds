package dev.keybindmods.keybindprofiles.core;

import java.io.File;
import java.util.List;

/** What the version-neutral logic needs from the running Minecraft version. Key mappings are plain objects. */
public interface Platform {
	File configDir();

	/** Every key mapping a profile covers (this mod's own hotkeys left out). */
	List<Object> mappings();

	String id(Object mapping);

	/** The version-neutral name of the key {@code mapping} is bound to, e.g. {@code key.keyboard.w}. */
	String boundKey(Object mapping);

	String defaultKey(Object mapping);

	/**
	 * Binds {@code mapping} to the key with this version-neutral name.
	 * @return {@code false} if this game has no such key (the mapping is then left as it was)
	 */
	boolean setBoundKey(Object mapping, String key);

	/** Whether this version has a key with that version-neutral name. */
	boolean hasKey(String key);

	/** Before keys are changed: let go of every held key. */
	void beforeApply();

	/** After keys were changed: rebuild the key lookup, save options and pick held keys back up. */
	void afterApply();

	void warn(String message, Throwable error);
}
