package dev.keybindmods.multikeybinds.core;

import dev.keybindmods.lib.Json;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Holds every multi keybind, persists them, and forwards key input to the actions they activate.
 * Knows nothing about any particular Minecraft version: that goes through {@link Platform}.
 *
 * <p>Steps without a wait behave like the trigger key were bound to the action: clicked on press and held
 * until release. Steps with a wait fire later, on a client tick; if the trigger key has been let go by
 * then, the step is a short tap instead.
 */
public final class MultiBindManager {
	public static final int MAX_DELAY_MS = 60000;
	public static final String UNBOUND = "key.keyboard.unknown";
	private static final int MS_PER_TICK = 50;
	private static final String FILE_NAME = "multikeybinds.json";

	private static final List<MultiBind> BINDS = new ArrayList<MultiBind>();
	private static final Map<String, List<Target>> LOOKUP = new HashMap<String, List<Target>>();
	private static final Set<String> HELD = new HashSet<String>();
	private static final List<Pending> PENDING = new ArrayList<Pending>();
	private static final List<TapRelease> RELEASES = new ArrayList<TapRelease>();
	private static final List<Runnable> LISTENERS = new ArrayList<Runnable>();
	private static Platform platform;
	private static long tick;

	/** A resolved step: the mapping and how many ticks after the key press it fires. */
	private static final class Target {
		final Object mapping;
		final int delayTicks;

		Target(final Object mapping, final int delayTicks) {
			this.mapping = mapping;
			this.delayTicks = delayTicks;
		}
	}

	private static final class Pending {
		final String trigger;
		final Object mapping;
		final long dueTick;

		Pending(final String trigger, final Object mapping, final long dueTick) {
			this.trigger = trigger;
			this.mapping = mapping;
			this.dueTick = dueTick;
		}
	}

	private static final class TapRelease {
		final Object mapping;
		final long dueTick;

		TapRelease(final Object mapping, final long dueTick) {
			this.mapping = mapping;
			this.dueTick = dueTick;
		}
	}

	private MultiBindManager() {
	}

	public static void init(final Platform platform) {
		MultiBindManager.platform = platform;
		load();
	}

	public static List<MultiBind> binds() {
		return BINDS;
	}

	// ---------------------------------------------------------------- input

	/** A key was pressed (once per press and per key repeat); vanilla has already clicked its own mappings. */
	public static void onClick(final String key) {
		List<Target> targets = targets(key);
		if (targets.isEmpty()) {
			return;
		}

		// Vanilla already clicked every action bound directly to this key once; that counts as its first step.
		List<Object> clickedByVanilla = null;
		for (Target target : targets) {
			if (target.delayTicks != 0) {
				continue;
			}

			if (key.equals(platform.boundKey(target.mapping)) && (clickedByVanilla == null || !clickedByVanilla.contains(target.mapping))) {
				if (clickedByVanilla == null) {
					clickedByVanilla = new ArrayList<Object>();
				}

				clickedByVanilla.add(target.mapping);
				continue;
			}

			platform.click(target.mapping);
		}
	}

	/** A key went down or up; vanilla has already updated its own mappings. */
	public static void onSet(final String key, final boolean down) {
		boolean freshPress = false;
		if (down) {
			freshPress = HELD.add(key);
		} else {
			HELD.remove(key);
		}

		for (Target target : targets(key)) {
			boolean ownKey = key.equals(platform.boundKey(target.mapping));
			if (down) {
				if (target.delayTicks == 0) {
					if (!ownKey) {
						platform.setDown(target.mapping, true);
					}
				} else if (freshPress) {
					// Key-repeat events do not restart the sequence.
					PENDING.add(new Pending(key, target.mapping, tick + target.delayTicks));
				}
			} else if (!ownKey && !heldByAnotherKey(target.mapping)) {
				platform.setDown(target.mapping, false);
			}
		}

		if (!down && !HELD.isEmpty()) {
			// Vanilla just released every action bound directly to this key;
			// keep the ones that a still-held trigger key is holding down.
			for (String heldKey : HELD) {
				for (Target target : targets(heldKey)) {
					if (target.delayTicks == 0 && key.equals(platform.boundKey(target.mapping)) && !platform.isToggle(target.mapping)) {
						platform.setDown(target.mapping, true);
					}
				}
			}
		}
	}

	/** Vanilla re-read every held key (a screen closed): pick up held trigger keys too. */
	public static void onSetAll() {
		HELD.clear();

		for (Map.Entry<String, List<Target>> entry : LOOKUP.entrySet()) {
			String key = entry.getKey();
			if (!key.startsWith("key.keyboard.") || !platform.isKeyboardKeyDown(key)) {
				continue;
			}

			HELD.add(key);
			for (Target target : entry.getValue()) {
				if (target.delayTicks == 0 && !platform.isToggle(target.mapping)) {
					platform.setDown(target.mapping, true);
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
	public static void tick() {
		tick++;
		if (PENDING.isEmpty() && RELEASES.isEmpty()) {
			return;
		}

		if (platform.isScreenOpen()) {
			cancelQueued();
			return;
		}

		for (Iterator<TapRelease> iterator = RELEASES.iterator(); iterator.hasNext();) {
			TapRelease release = iterator.next();
			if (release.dueTick <= tick) {
				iterator.remove();
				if (!heldByAnotherKey(release.mapping)) {
					platform.setDown(release.mapping, false);
				}
			}
		}

		List<Pending> due = new ArrayList<Pending>();
		for (Iterator<Pending> iterator = PENDING.iterator(); iterator.hasNext();) {
			Pending pending = iterator.next();
			if (pending.dueTick <= tick) {
				iterator.remove();
				due.add(pending);
			}
		}

		for (Pending pending : due) {
			platform.click(pending.mapping);
			platform.setDown(pending.mapping, true);
			if (!HELD.contains(pending.trigger)) {
				// The trigger key is no longer held, so this step is a tap: let go again next tick.
				RELEASES.add(new TapRelease(pending.mapping, tick + 1));
			}
		}
	}

	/** Whether pressing {@code key} activates {@code mapping} right away through a multi keybind. */
	public static boolean triggers(final String key, final Object mapping) {
		for (Target target : targets(key)) {
			if (target.delayTicks == 0 && target.mapping == mapping) {
				return true;
			}
		}

		return false;
	}

	/** Whether {@code key} is the trigger of any multi keybind. */
	public static boolean isTrigger(final String key) {
		return !targets(key).isEmpty();
	}

	private static List<Target> targets(final String key) {
		if (LOOKUP.isEmpty() || key == null) {
			return Collections.emptyList();
		}

		List<Target> targets = LOOKUP.get(key);
		return targets == null ? Collections.<Target>emptyList() : targets;
	}

	private static boolean heldByAnotherKey(final Object mapping) {
		if (HELD.isEmpty()) {
			return false;
		}

		if (HELD.contains(platform.boundKey(mapping))) {
			return true;
		}

		for (String heldKey : HELD) {
			for (Target target : targets(heldKey)) {
				if (target.mapping == mapping) {
					return true;
				}
			}
		}

		return false;
	}

	private static void cancelQueued() {
		if (platform == null) {
			return;
		}

		for (TapRelease release : RELEASES) {
			if (!heldByAnotherKey(release.mapping)) {
				platform.setDown(release.mapping, false);
			}
		}

		RELEASES.clear();
		PENDING.clear();
	}

	// ---------------------------------------------------------------- state

	/** Rebuilds the key -> actions lookup from the current list of multi keybinds. */
	public static void rebuild() {
		cancelQueued();
		LOOKUP.clear();
		HELD.clear();
		if (platform == null) {
			return;
		}

		for (MultiBind bind : BINDS) {
			if (bind.key == null || UNBOUND.equals(bind.key)) {
				continue;
			}

			List<Target> targets = LOOKUP.get(bind.key);
			if (targets == null) {
				targets = new ArrayList<Target>();
				LOOKUP.put(bind.key, targets);
			}

			int delayTicks = 0;
			for (MultiBind.Step step : bind.actions) {
				if (step.delayMs > 0) {
					delayTicks += Math.max(1, Math.round(step.delayMs / (float)MS_PER_TICK));
				}

				Object mapping = platform.mapping(step.action);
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

	/** Every multi keybind as a JSON tree (see {@link Json}). */
	public static Map<String, Object> toJson() {
		List<Object> array = new ArrayList<Object>();
		for (MultiBind bind : BINDS) {
			Map<String, Object> object = new LinkedHashMap<String, Object>();
			object.put("key", bind.key);
			List<Object> actions = new ArrayList<Object>();
			for (MultiBind.Step step : bind.actions) {
				if (step.delayMs == 0) {
					actions.add(step.action);
				} else {
					Map<String, Object> stepObject = new LinkedHashMap<String, Object>();
					stepObject.put("action", step.action);
					stepObject.put("delay", Double.valueOf(step.delayMs));
					actions.add(stepObject);
				}
			}

			object.put("actions", actions);
			array.add(object);
		}

		Map<String, Object> root = new LinkedHashMap<String, Object>();
		root.put("binds", array);
		return root;
	}

	/** Replaces every multi keybind with the ones in {@code json} (a tree from {@link Json}); {@code null} clears them. */
	public static void fromJson(final Object json) {
		BINDS.clear();
		if (!(json instanceof Map) || !Json.object(json).containsKey("binds")) {
			return;
		}

		for (Object element : Json.array(Json.object(json).get("binds"))) {
			Map<String, Object> object = Json.object(element);
			Object key = object.get("key");
			MultiBind bind = new MultiBind(key instanceof String ? (String)key : UNBOUND);
			Object actions = object.get("actions");
			if (actions instanceof List) {
				for (Object action : Json.array(actions)) {
					if (action instanceof Map) {
						Map<String, Object> stepObject = Json.object(action);
						int delay = Json.integer(stepObject.get("delay"), 0);
						bind.actions.add(new MultiBind.Step(Json.string(stepObject.get("action")), clampDelay(delay)));
					} else if (action instanceof String) {
						bind.actions.add(new MultiBind.Step((String)action, 0));
					}
				}
			}

			BINDS.add(bind);
		}
	}

	// ---------------------------------------------------------------- files

	private static File file() {
		return new File(platform.configDir(), FILE_NAME);
	}

	public static void load() {
		File file = file();
		if (!file.isFile()) {
			return;
		}

		try {
			fromJson(Json.parse(new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8)));
		} catch (IOException e) {
			platform.warn("Could not read " + file, e);
		} catch (RuntimeException e) {
			platform.warn("Could not read " + file, e);
		}
	}

	public static void save() {
		File file = file();
		try {
			Files.createDirectories(file.getParentFile().toPath());
			File temp = new File(file.getParentFile(), FILE_NAME + ".tmp");
			Files.write(temp.toPath(), Json.write(toJson()).getBytes(StandardCharsets.UTF_8));
			Files.move(temp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			platform.warn("Could not write " + file, e);
		}
	}
}
