package dev.keybindmods.keybindprofiles;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.InputConstants;
import dev.keybindmods.keybindprofiles.compat.MultiKeybindsCompat;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Owns the list of profiles. The active profile always mirrors the live key binds:
 * every change the player makes is written into it, and switching loads another one.
 */
public final class ProfileManager {
	public static final int MAX_NAME_LENGTH = 32;
	private static final String DEFAULT_NAME = "Default";
	private static final Logger LOGGER = LoggerFactory.getLogger("keybindprofiles");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("keybindprofiles.json");
	private static final boolean MULTI_KEYBINDS = FabricLoader.getInstance().isModLoaded(MultiKeybindsCompat.MOD_ID);

	private static final List<Profile> PROFILES = new ArrayList<>();
	private static Profile active;
	private static boolean ready;
	private static boolean applying;
	private static String lastSaved = "";

	private ProfileManager() {
	}

	// ---------------------------------------------------------------- lifecycle

	/** Called once the client has started and every mod has registered its key mappings. */
	public static void init() {
		load();
		if (PROFILES.isEmpty()) {
			PROFILES.add(new Profile(DEFAULT_NAME));
		}

		if (active == null) {
			active = PROFILES.getFirst();
		}

		if (MULTI_KEYBINDS) {
			MultiKeybindsCompat.onChange(ProfileManager::syncActive);
		}

		ready = true;
		syncActive();
	}

	/** Copies the live key binds into the active profile and saves if anything changed. */
	public static void syncActive() {
		if (!ready || applying) {
			return;
		}

		capture(active);
		save();
	}

	// ---------------------------------------------------------------- queries

	public static List<Profile> profiles() {
		return PROFILES;
	}

	public static Profile active() {
		return active;
	}

	public static boolean isReady() {
		return ready;
	}

	@Nullable
	public static Profile find(final String name) {
		for (Profile profile : PROFILES) {
			if (profile.name.equalsIgnoreCase(name)) {
				return profile;
			}
		}

		return null;
	}

	/** Whether {@code name} can be given to a profile ({@code except} is the profile being renamed, if any). */
	public static boolean isNameAvailable(final String name, @Nullable final Profile except) {
		String trimmed = name.trim();
		if (trimmed.isEmpty() || trimmed.length() > MAX_NAME_LENGTH) {
			return false;
		}

		Profile existing = find(trimmed);
		return existing == null || existing == except;
	}

	// ---------------------------------------------------------------- actions

	public static void switchTo(final Profile profile) {
		if (!ready || profile == active || !PROFILES.contains(profile)) {
			return;
		}

		capture(active);
		active = profile;
		apply(profile);
		save();
	}

	/** Switches to the next (or previous) profile and returns it, or {@code null} if there is only one. */
	@Nullable
	public static Profile cycle(final int direction) {
		if (!ready || PROFILES.size() < 2) {
			return null;
		}

		int index = Math.floorMod(PROFILES.indexOf(active) + direction, PROFILES.size());
		switchTo(PROFILES.get(index));
		return active;
	}

	/** Saves the current key binds as a new profile and makes it the active one. */
	@Nullable
	public static Profile create(final String name) {
		if (!ready || !isNameAvailable(name, null)) {
			return null;
		}

		capture(active);
		Profile profile = active.copy(name.trim());
		PROFILES.add(profile);
		active = profile;
		save();
		return profile;
	}

	public static boolean rename(final Profile profile, final String name) {
		if (!ready || !isNameAvailable(name, profile)) {
			return false;
		}

		profile.name = name.trim();
		save();
		return true;
	}

	public static boolean delete(final Profile profile) {
		if (!ready || PROFILES.size() < 2 || !PROFILES.contains(profile)) {
			return false;
		}

		int index = PROFILES.indexOf(profile);
		PROFILES.remove(profile);
		if (profile == active) {
			active = PROFILES.get(Math.min(index, PROFILES.size() - 1));
			apply(active);
		}

		save();
		return true;
	}

	// ---------------------------------------------------------------- capture / apply

	private static void capture(final Profile profile) {
		profile.keys.clear();
		for (KeyMapping mapping : Minecraft.getInstance().options.keyMappings) {
			if (!KeybindProfiles.isOwnKey(mapping)) {
				profile.keys.put(mapping.getName(), mapping.saveString());
			}
		}

		if (MULTI_KEYBINDS) {
			profile.extensions.put(MultiKeybindsCompat.MOD_ID, MultiKeybindsCompat.capture());
		}
	}

	private static void apply(final Profile profile) {
		Minecraft minecraft = Minecraft.getInstance();
		applying = true;
		try {
			KeyMapping.releaseAll();
			for (KeyMapping mapping : minecraft.options.keyMappings) {
				if (KeybindProfiles.isOwnKey(mapping)) {
					continue;
				}

				String saved = profile.keys.get(mapping.getName());
				mapping.setKey(saved == null ? mapping.getDefaultKey() : parseKey(saved, mapping));
			}

			KeyMapping.resetMapping();
			if (MULTI_KEYBINDS) {
				MultiKeybindsCompat.apply(profile.extensions.get(MultiKeybindsCompat.MOD_ID));
			}

			minecraft.options.save();
			if (minecraft.gui.screen() == null) {
				// Pick held keys back up under the new binds so movement is not interrupted.
				KeyMapping.setAll();
			}
		} finally {
			applying = false;
		}
	}

	private static InputConstants.Key parseKey(final String name, final KeyMapping mapping) {
		try {
			return InputConstants.getKey(name);
		} catch (RuntimeException e) {
			LOGGER.warn("Unknown key '{}' for {}, using its default", name, mapping.getName());
			return mapping.getDefaultKey();
		}
	}

	// ---------------------------------------------------------------- files

	private static void load() {
		PROFILES.clear();
		active = null;
		if (!Files.exists(FILE)) {
			return;
		}

		try {
			lastSaved = Files.readString(FILE, StandardCharsets.UTF_8);
			JsonObject root = JsonParser.parseString(lastSaved).getAsJsonObject();
			for (JsonElement element : root.getAsJsonArray("profiles")) {
				JsonObject object = element.getAsJsonObject();
				String name = object.get("name").getAsString().trim();
				if (name.isEmpty() || find(name) != null) {
					continue;
				}

				Profile profile = new Profile(name);
				if (object.has("keys")) {
					for (Map.Entry<String, JsonElement> key : object.getAsJsonObject("keys").entrySet()) {
						profile.keys.put(key.getKey(), key.getValue().getAsString());
					}
				}

				if (object.has("extensions")) {
					for (Map.Entry<String, JsonElement> extension : object.getAsJsonObject("extensions").entrySet()) {
						profile.extensions.put(extension.getKey(), extension.getValue());
					}
				}

				PROFILES.add(profile);
			}

			if (root.has("active")) {
				active = find(root.get("active").getAsString());
			}
		} catch (IOException | RuntimeException e) {
			LOGGER.error("Could not read {}; keeping a backup and starting fresh", FILE, e);
			PROFILES.clear();
			active = null;
			lastSaved = "";
			try {
				Files.copy(FILE, FILE.resolveSibling(FILE.getFileName() + ".broken"), StandardCopyOption.REPLACE_EXISTING);
			} catch (IOException ignored) {
				// nothing more we can do
			}
		}
	}

	private static void save() {
		JsonArray profiles = new JsonArray();
		for (Profile profile : PROFILES) {
			JsonObject object = new JsonObject();
			object.addProperty("name", profile.name);
			JsonObject keys = new JsonObject();
			profile.keys.forEach(keys::addProperty);
			object.add("keys", keys);
			JsonObject extensions = new JsonObject();
			profile.extensions.forEach(extensions::add);
			object.add("extensions", extensions);
			profiles.add(object);
		}

		JsonObject root = new JsonObject();
		root.addProperty("active", active.name);
		root.add("profiles", profiles);
		String json = GSON.toJson(root);
		if (json.equals(lastSaved)) {
			return;
		}

		try {
			Files.createDirectories(FILE.getParent());
			Path temp = FILE.resolveSibling(FILE.getFileName() + ".tmp");
			Files.writeString(temp, json, StandardCharsets.UTF_8);
			Files.move(temp, FILE, StandardCopyOption.REPLACE_EXISTING);
			lastSaved = json;
		} catch (IOException e) {
			LOGGER.error("Could not write {}", FILE, e);
		}
	}
}
