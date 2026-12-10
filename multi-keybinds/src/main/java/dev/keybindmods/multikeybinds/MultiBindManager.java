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
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.ToggleKeyMapping;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Holds every multi keybind, persists them, and forwards key input to the actions they activate. */
public final class MultiBindManager {
	private static final Logger LOGGER = LoggerFactory.getLogger("multikeybinds");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("multikeybinds.json");

	private static final List<MultiBind> BINDS = new ArrayList<>();
	private static final Map<InputConstants.Key, List<KeyMapping>> LOOKUP = new HashMap<>();
	private static final Set<InputConstants.Key> HELD = new HashSet<>();
	private static final List<Runnable> LISTENERS = new ArrayList<>();

	private MultiBindManager() {
	}

	public static List<MultiBind> binds() {
		return BINDS;
	}

	// ---------------------------------------------------------------- input

	public static void onClick(final InputConstants.Key key) {
		for (KeyMapping target : targets(key)) {
			if (!boundKey(target).equals(key)) {
				KeyMappingAccessor accessor = (KeyMappingAccessor)target;
				accessor.multikeybinds$setClickCount(accessor.multikeybinds$getClickCount() + 1);
			}
		}
	}

	public static void onSet(final InputConstants.Key key, final boolean down) {
		if (down) {
			HELD.add(key);
		} else {
			HELD.remove(key);
		}

		for (KeyMapping target : targets(key)) {
			if (boundKey(target).equals(key)) {
				continue; // vanilla already handled it
			}

			if (down) {
				target.setDown(true);
			} else if (!heldByAnotherKey(target)) {
				target.setDown(false);
			}
		}

		if (!down && !HELD.isEmpty()) {
			// Vanilla just released every action bound directly to this key;
			// keep the ones that a still-held trigger key is holding down.
			for (InputConstants.Key heldKey : HELD) {
				for (KeyMapping target : targets(heldKey)) {
					if (boundKey(target).equals(key) && !(target instanceof ToggleKeyMapping)) {
						target.setDown(true);
					}
				}
			}
		}
	}

	public static void onSetAll() {
		HELD.clear();

		for (Map.Entry<InputConstants.Key, List<KeyMapping>> entry : LOOKUP.entrySet()) {
			InputConstants.Key key = entry.getKey();
			if (key.getType() != InputConstants.Type.KEYBOARD || !InputConstants.isKeyDown(key.getValue())) {
				continue;
			}

			HELD.add(key);
			for (KeyMapping target : entry.getValue()) {
				if (!(target instanceof ToggleKeyMapping)) {
					target.setDown(true);
				}
			}
		}
	}

	public static void onReleaseAll() {
		HELD.clear();
	}

	/** Whether pressing {@code key} activates {@code mapping} through a multi keybind. */
	public static boolean triggers(final InputConstants.Key key, final KeyMapping mapping) {
		return targets(key).contains(mapping);
	}

	private static List<KeyMapping> targets(final InputConstants.Key key) {
		if (LOOKUP.isEmpty()) {
			return Collections.emptyList();
		}

		List<KeyMapping> targets = LOOKUP.get(key);
		return targets == null ? Collections.emptyList() : targets;
	}

	private static boolean heldByAnotherKey(final KeyMapping target) {
		if (HELD.isEmpty()) {
			return false;
		}

		if (HELD.contains(boundKey(target))) {
			return true;
		}

		for (InputConstants.Key heldKey : HELD) {
			if (targets(heldKey).contains(target)) {
				return true;
			}
		}

		return false;
	}

	private static InputConstants.Key boundKey(final KeyMapping mapping) {
		return ((KeyMappingAccessor)mapping).multikeybinds$getKey();
	}

	// ---------------------------------------------------------------- state

	/** Rebuilds the key -> actions lookup from the current list of multi keybinds. */
	public static void rebuild() {
		LOOKUP.clear();
		HELD.clear();

		for (MultiBind bind : BINDS) {
			if (bind.key.equals(InputConstants.UNKNOWN)) {
				continue;
			}

			List<KeyMapping> targets = LOOKUP.computeIfAbsent(bind.key, k -> new ArrayList<>());
			for (String action : bind.actions) {
				KeyMapping mapping = KeyMapping.get(action);
				if (mapping != null && !targets.contains(mapping)) {
					targets.add(mapping);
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

	public static JsonObject toJson() {
		JsonArray array = new JsonArray();
		for (MultiBind bind : BINDS) {
			JsonObject object = new JsonObject();
			object.addProperty("key", bind.key.getName());
			JsonArray actions = new JsonArray();
			bind.actions.forEach(actions::add);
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
				String name = action.getAsString();
				if (!bind.actions.contains(name)) {
					bind.actions.add(name);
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
