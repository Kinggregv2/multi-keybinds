package dev.keybindmods.multikeybinds;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;

/** One trigger key and the ordered list of actions it activates. */
public final class MultiBind {
	public InputConstants.Key key;
	/** In order; the same action may appear more than once. */
	public final List<Step> actions = new ArrayList<>();

	public MultiBind(final InputConstants.Key key) {
		this.key = key;
	}

	/** One activation of a key mapping, after an optional wait. */
	public static final class Step {
		/** The key mapping's name, e.g. {@code key.jump}. */
		public final String action;
		/** How long to wait after the previous step (or after the key press, for the first step). */
		public int delayMs;

		public Step(final String action, final int delayMs) {
			this.action = action;
			this.delayMs = delayMs;
		}
	}
}
