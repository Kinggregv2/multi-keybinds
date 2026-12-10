package dev.keybindmods.multikeybinds;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.InputConstants;
import dev.keybindmods.multikeybinds.mixin.KeyMappingAccessor;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ToggleKeyMapping;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Holds every multi keybind, persists them, and forwards key input to the actions they activate.
 *
 * <p>Steps without a wait behave like the trigger key were bound to the action: clicked on press and held
 * until release. Steps with a wait fire later, on a client tick; if the trigger key has been let go by
 * then, the step is a short tap instead.
 */
public final class MultiBindManager {
	public static final int MAX_DELAY_MS = 60_000;
	private static final int MS_PER_TICK = 50;
	private static final Logger LOGGER = LoggerFactory.getLogger("multikeybinds");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("multikeybinds.json");

	private static final List<MultiBind> BINDS = new ArrayList<>();
	private static final Map<InputConstants.Key, List<Target>> LOOKUP = new HashMap<>();
	private static final Set<InputConstants.Key> HELD = new HashSet<>();
	private static final List<Pending> PENDING = new ArrayList<>();
	private static final List<TapRelease> RELEASES = new ArrayList<>();
	private static final List<Runnable> LISTENERS = new ArrayList<>();
	private static long tick;

	/** A resolved step: the mapping and how many ticks after the key press it fires. */
	private record Target(KeyMapping mapping, int delayTicks) {
	}

	private record Pending(InputConstants.Key trigger, KeyMapping mapping, long dueTick) {
	}

	private record TapRelease(KeyMapping mapping, long dueTick) {
	}

	private MultiBindManager() {
	}

	public static List<MultiBind> binds() {
		return BINDS;
	}

	// ---------------------------------------------------------------- input

	public static void onClick(final InputConstants.Key key) {
		List<Target> targets = targets(key);
		if (targets.isEmpty()) {
			return;
		}

		// Vanilla already clicked every action bound directly to this key once; that counts as its first step.
		List<KeyMapping> clickedByVanilla = null;
		for (Target target : targets) {
			if (target.delayTicks != 0) {
				continue;
			}

			if (boundKey(target.mapping).equals(key) && (clickedByVanilla == null || !clickedByVanilla.contains(target.mapping))) {
				if (clickedByVanilla == null) {
					clickedByVanilla = new ArrayList<>();
				}

				clickedByVanilla.add(target.mapping);
				continue;
			}

			click(target.mapping);
		}
	}

	public static void onSet(final InputConstants.Key key, final boolean down) {
		boolean freshPress = false;
		if (down) {
			freshPress = HELD.add(key);
		} else {
			HELD.remove(key);
		}

		for (Target target : targets(key)) {
			boolean ownKey = boundKey(target.mapping).equals(key);
			if (down) {
				if (target.delayTicks == 0) {
					if (!ownKey) {
						target.mapping.setDown(true);
					}
				} else if (freshPress) {
					// Key-repeat events do not restart the sequence.
					PENDING.add(new Pending(key, target.mapping, tick + target.delayTicks));
				}
			} else if (!ownKey && !heldByAnotherKey(target.mapping)) {
				target.mapping.setDown(false);
			}
		}

		if (!down && !HELD.isEmpty()) {
			// Vanilla just released every action bound directly to this key;
			// keep the ones that a still-held trigger key is holding down.
			for (InputConstants.Key heldKey : HELD) {
				for (Target target : targets(heldKey)) {
					if (target.delayTicks == 0 && boundKey(target.mapping).equals(key) && !(target.mapping instanceof ToggleKeyMapping)) {
						target.mapping.setDown(true);
					}
				}
			}
		}
	}

	public static void onSetAll() {
		HELD.clear();

		for (Map.Entry<InputConstants.Key, List<Target>> entry : LOOKUP.entrySet()) {
			InputConstants.Key key = entry.getKey();
			if (key.getType() != InputConstants.Type.KEYBOARD || !InputConstants.isKeyDown(key.getValue())) {
				continue;
			}

			HELD.add(key);
			for (Target target : entry.getValue()) {
				if (target.delayTicks == 0 && !(target.mapping instanceof ToggleKeyMapping)) {
					target.mapping.setDown(true);
				}
			}
		}
	}

	/** Vanilla released every key (a screen opened or the window lost focus): drop everything still queued. */
	public static void onReleaseAll() {
		HELD.clear();
		PENDING.clear();
		RELEASES.clear();
	}

	/** Runs the steps that are due. Called at the start of every client tick. */
	public static void tick(final Minecraft minecraft) {
		tick++;
		if (PENDING.isEmpty() && RELEASES.isEmpty()) {
			return;
		}

		if (minecraft.gui.screen() != null) {
			cancelQueued();
			return;
		}

		for (Iterator<TapRelease> iterator = RELEASES.iterator(); iterator.hasNext();) {
			TapRelease release = iterator.next();
			if (release.dueTick <= tick) {
				iterator.remove();
				if (!heldByAnotherKey(release.mapping)) {
					release.mapping.setDown(false);
				}
			}
		}

		for (Iterator<Pending> iterator = PENDING.iterator(); iterator.hasNext();) {
			Pending pending = iterator.next();
			if (pending.dueTick <= tick) {
				iterator.remove();
				click(pending.mapping);
				pending.mapping.setDown(true);
				if (!HELD.contains(pending.trigger)) {
					// The trigger key is no longer held, so this step is a tap: let go again next tick.
					RELEASES.add(new TapRelease(pending.mapping, tick + 1));
				}
			}
		}
	}

	/** Whether pressing {@code key} activates {@code mapping} right away through a multi keybind. */
	public static boolean triggers(final InputConstants.Key key, final KeyMapping mapping) {
		for (Target target : targets(key)) {
			if (target.delayTicks == 0 && target.mapping == mapping) {
				return true;
			}
		}

		return false;
	}

	private static void click(final KeyMapping mapping) {
		KeyMappingAccessor accessor = (KeyMappingAccessor)mapping;
		accessor.multikeybinds$setClickCount(accessor.multikeybinds$getClickCount() + 1);
	}

	private static List<Target> targets(final InputConstants.Key key) {
		if (LOOKUP.isEmpty()) {
			return Collections.emptyList();
		}

		List<Target> targets = LOOKUP.get(key);
		return targets == null ? Collections.emptyList() : targets;
	}

	private static boolean heldByAnotherKey(final KeyMapping mapping) {
		if (HELD.isEmpty()) {
			return false;
		}

		if (HELD.contains(boundKey(mapping))) {
			return true;
		}

		for (InputConstants.Key heldKey : HELD) {
			for (Target target : targets(heldKey)) {
				if (target.mapping == mapping) {
					return true;
				}
			}
		}

		return false;
	}

	private static void cancelQueued() {
		for (TapRelease release : RELEASES) {
			if (!heldByAnotherKey(release.mapping)) {
				release.mapping.setDown(false);
			}
		}

		RELEASES.clear();
		PENDING.clear();
	}

	private static InputConstants.Key boundKey(final KeyMapping mapping) {
		return ((KeyMappingAccessor)mapping).multikeybinds$getKey();
	}

	// ---------------------------------------------------------------- state

	/** Rebuilds the key -> actions lookup from the current list of multi keybinds. */
	public static void rebuild() {
		cancelQueued();
		LOOKUP.clear();
		HELD.clear();

		for (MultiBind bind : BINDS) {
			if (bind.key.equals(InputConstants.UNKNOWN)) {
				continue;
			}

			List<Target> targets = LOOKUP.computeIfAbsent(bind.key, k -> new ArrayList<>());
			int delayTicks = 0;
			for (MultiBind.Step step : bind.actions) {
				if (step.delayMs > 0) {
					delayTicks += Math.max(1, Math.round(step.delayMs / (float)MS_PER_TICK));
				}

				KeyMapping mapping = KeyMapping.get(step.action);
				if (mapping != null) {
					targets.add(new Target(mapping, delayTicks));
				}
			}
		}
	}

	/** Call after editing {@link #binds()}: rebuilds, saves and notifies listeners. */
	public static void changed() {
		rebuild();
		save();
		for (Runnable listener : LISTENERS) {
			listener.run();
		}
	}

	public static void addChangeListener(final Runnable listener) {
		LISTENERS.add(listener);
	}

	public static int clampDelay(final int delayMs) {
		return Math.max(0, Math.min(MAX_DELAY_MS, delayMs));
	}

	public static JsonObject toJson() {
		JsonArray array = new JsonArray();
		for (MultiBind bind : BINDS) {
			JsonObject object = new JsonObject();
			object.addProperty("key", bind.key.getName());
			JsonArray actions = new JsonArray();
			for (MultiBind.Step step : bind.actions) {
				if (step.delayMs == 0) {
					actions.add(step.action);
				} else {
					JsonObject stepObject = new JsonObject();
					stepObject.addProperty("action", step.action);
					stepObject.addProperty("delay", step.delayMs);
					actions.add(stepObject);
				}
			}

			object.add("actions", actions);
			array.add(object);
		}

		JsonObject root = new JsonObject();
		root.add("binds", array);
		return root;
	}

	/** Replaces every multi keybind with the ones in {@code json}; {@code null} clears them. */
	public static void fromJson(@Nullable final JsonElement json) {
		BINDS.clear();
		if (json == null || !json.isJsonObject() || !json.getAsJsonObject().has("binds")) {
			return;
		}

		for (JsonElement element : json.getAsJsonObject().getAsJsonArray("binds")) {
			JsonObject object = element.getAsJsonObject();
			MultiBind bind = new MultiBind(parseKey(object.get("key").getAsString()));
			for (JsonElement action : object.getAsJsonArray("actions")) {
				if (action.isJsonObject()) {
					JsonObject stepObject = action.getAsJsonObject();
					int delay = stepObject.has("delay") ? stepObject.get("delay").getAsInt() : 0;
					bind.actions.add(new MultiBind.Step(stepObject.get("action").getAsString(), clampDelay(delay)));
				} else {
					bind.actions.add(new MultiBind.Step(action.getAsString(), 0));
				}
			}

			BINDS.add(bind);
		}
	}

	private static InputConstants.Key parseKey(final String name) {
		try {
			return InputConstants.getKey(name);
		} catch (RuntimeException e) {
			LOGGER.warn("Unknown key '{}' in multi keybinds, leaving it unbound", name);
			return InputConstants.UNKNOWN;
		}
	}

	// ---------------------------------------------------------------- files

	public static void load() {
		if (!Files.exists(FILE)) {
			return;
		}

		try {
			fromJson(JsonParser.parseString(Files.readString(FILE, StandardCharsets.UTF_8)));
		} catch (IOException | RuntimeException e) {
			LOGGER.error("Could not read {}", FILE, e);
		}
	}

	public static void save() {
		try {
			Files.createDirectories(FILE.getParent());
			Path temp = FILE.resolveSibling(FILE.getFileName() + ".tmp");
			Files.writeString(temp, GSON.toJson(toJson()), StandardCharsets.UTF_8);
			Files.move(temp, FILE, StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			LOGGER.error("Could not write {}", FILE, e);
		}
	}
}
