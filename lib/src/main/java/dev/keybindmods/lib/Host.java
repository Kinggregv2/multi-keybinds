package dev.keybindmods.lib;

/** What the shared screens need from the running Minecraft version besides drawing. */
public interface Host {
	/** The text for a translation key, with {@code %s} filled in. */
	String translate(String key, Object... args);

	/** Whether the language files know {@code key}. */
	boolean hasTranslation(String key);

	/** A key's on-screen name, from its version-neutral name (e.g. {@code key.keyboard.g} -> "G"). */
	String keyDisplayName(String key);

	/** Shows {@code screen} on top of whatever is open now; closing it comes back here. */
	void open(UiScreen screen);

	/** Closes {@code screen} and returns to the screen it was opened from. */
	void close(UiScreen screen);
}
