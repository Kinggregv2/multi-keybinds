package dev.keybindmods.multikeybinds.core;

import java.util.ArrayList;
import java.util.List;

/** One trigger key and the ordered list of actions it activates. */
public final class MultiBind {
	/**
	 * The trigger key by its version-neutral name, e.g. {@code key.keyboard.g} or {@code key.mouse.4}.
	 * Kept as written even when this Minecraft version has no such key, so the bind survives a trip
	 * through an older or newer version.
	 */
	public String key;
	/** In order; the same action may appear more than once. */
	public final List<Step> actions = new ArrayList<Step>();

	public MultiBind(final String key) {
		this.key = key;
	}

	/** One activation of a key mapping, after an optional wait. */
	public static final class Step {
		/** The key mapping's name, e.g. {@code key.jump}. Kept even if no mod here registers it. */
		public final String action;
		/** How long to wait after the previous step (or after the key press, for the first step). */
		public int delayMs;

		public Step(final String action, final int delayMs) {
			this.action = action;
			this.delayMs = delayMs;
		}
	}
}
