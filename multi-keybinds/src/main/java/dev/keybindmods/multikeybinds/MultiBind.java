package dev.keybindmods.multikeybinds;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;

/** One trigger key and the names of every key mapping it activates. */
public final class MultiBind {
	public InputConstants.Key key;
	public final List<String> actions = new ArrayList<>();

	public MultiBind(final InputConstants.Key key) {
		this.key = key;
	}
}
