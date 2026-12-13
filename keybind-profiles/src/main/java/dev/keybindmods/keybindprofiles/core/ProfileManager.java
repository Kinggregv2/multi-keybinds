package dev.keybindmods.keybindprofiles.core;

import dev.keybindmods.lib.Json;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Owns the list of profiles. The active profile always mirrors the live key binds:
 * every change the player makes is written into it, and switching loads another one.
 *
 * <p>The file is shared by every Minecraft version, so entries this version does not understand
 * (key mappings it lacks, keys it cannot bind) are kept as they are.
 */
public final class ProfileManager {
	public static final int MAX_NAME_LENGTH = 32;
	private static final String DEFAULT_NAME = "Default";
	private static final String FILE_NAME = "keybindprofiles.json";

	private static final List<Profile> PROFILES = new ArrayList<Profile>();
	/**
	 * Mappings whose saved key this version could not bind, with the key they were left on.
	 * While a mapping still sits on that key, the saved key is kept instead of being overwritten.
	 */
	private static final Map<String, String> UNAPPLIED = new HashMap<String, String>();
	private static Platform platform;
	private static boolean multiKeybinds;
	private static Profile active;
	private static boolean ready;
	private static boolean applying;
	private static String lastSaved = "";

	private ProfileManager() {
	}

	// ---------------------------------------------------------------- lifecycle

	/** Called once the client has started and every mod has registered its key mappings. */
	public static void init(final Platform platform) {
		ProfileManager.platform = platform;
		load();
		if (PROFILES.isEmpty()) {
			PROFILES.add(new Profile(DEFAULT_NAME));
		}

		if (active == null) {
			active = PROFILES.get(0);
		}

		multiKeybinds = MultiKeybindsLink.connect();
		if (multiKeybinds) {
			MultiKeybindsLink.onChange(new Runnable() {
				@Override
				public void run() {
					syncActive();
				}
			});
		}

		ready = true;
		if (active.keys.isEmpty()) {
			// A new profile: start it from the key binds this game already has.
			syncActive();
		} else {
			// The profile file is shared between instances and versions: bring this game in line with it.
			apply(active);
			capture(active);
			save();
		}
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

	public static Profile find(final String name) {
		for (Profile profile : PROFILES) {
			if (profile.name.equalsIgnoreCase(name)) {
				return profile;
			}
		}

		return null;
	}

	/** Whether {@code name} can be given to a profile ({@code except} is the profile being renamed, if any). */
	public static boolean isNameAvailable(final String name, final Profile except) {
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
	public static Profile cycle(final int direction) {
		if (!ready || PROFILES.size() < 2) {
			return null;
		}

		int index = Math.floorMod(PROFILES.indexOf(active) + direction, PROFILES.size());
		switchTo(PROFILES.get(index));
		return active;
	}

	/** Saves the current key binds as a new profile and makes it the active one. */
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
		for (Object mapping : platform.mappings()) {
			String id = platform.id(mapping);
			String key = platform.boundKey(mapping);
			String leftOn = UNAPPLIED.get(id);
			if (leftOn != null) {
				if (leftOn.equals(key)) {
					// Still on the stand-in key: keep the key this version could not bind.
					continue;
				}

				UNAPPLIED.remove(id);
			}

			profile.keys.put(id, key);
		}

		if (multiKeybinds) {
			profile.extensions.put(MultiKeybindsLink.MOD_ID, MultiKeybindsLink.capture());
		}
	}

	private static void apply(final Profile profile) {
		applying = true;
		try {
			UNAPPLIED.clear();
			platform.beforeApply();
			for (Object mapping : platform.mappings()) {
				String id = platform.id(mapping);
				String saved = profile.keys.get(id);
				if (saved == null) {
					platform.setBoundKey(mapping, platform.defaultKey(mapping));
				} else if (!platform.setBoundKey(mapping, saved)) {
					platform.warn("Key '" + saved + "' for " + id + " does not exist in this version; using its default", null);
					platform.setBoundKey(mapping, platform.defaultKey(mapping));
					UNAPPLIED.put(id, platform.boundKey(mapping));
				}
			}

			if (multiKeybinds) {
				MultiKeybindsLink.apply(profile.extensions.get(MultiKeybindsLink.MOD_ID));
			}

			platform.afterApply();
		} finally {
			applying = false;
		}
	}

	/** Called when the shared file was loaded with keys this version cannot bind for the active profile. */
	private static void noteUnappliedOnLoad() {
		if (active == null) {
			return;
		}

		for (Object mapping : platform.mappings()) {
			String id = platform.id(mapping);
			String saved = active.keys.get(id);
			String bound = platform.boundKey(mapping);
			if (saved != null && !saved.equals(bound) && !platform.hasKey(saved)) {
				UNAPPLIED.put(id, bound);
			}
		}
	}

	// ---------------------------------------------------------------- files

	private static File file() {
		return new File(platform.configDir(), FILE_NAME);
	}

	private static void load() {
		PROFILES.clear();
		active = null;
		File file = file();
		if (!file.isFile()) {
			return;
		}

		try {
			lastSaved = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
			Map<String, Object> root = Json.object(Json.parse(lastSaved));
			for (Object element : Json.array(root.get("profiles"))) {
				Map<String, Object> object = Json.object(element);
				String name = Json.string(object.get("name")).trim();
				if (name.isEmpty() || find(name) != null) {
					continue;
				}

				Profile profile = new Profile(name);
				if (object.get("keys") instanceof Map) {
					for (Map.Entry<String, Object> key : Json.object(object.get("keys")).entrySet()) {
						if (key.getValue() instanceof String) {
							profile.keys.put(key.getKey(), (String)key.getValue());
						}
					}
				}

				if (object.get("extensions") instanceof Map) {
					profile.extensions.putAll(Json.object(object.get("extensions")));
				}

				PROFILES.add(profile);
			}

			if (root.get("active") instanceof String) {
				active = find((String)root.get("active"));
			}

			noteUnappliedOnLoad();
		} catch (IOException e) {
			broken(file, e);
		} catch (RuntimeException e) {
			broken(file, e);
		}
	}

	private static void broken(final File file, final Exception e) {
		platform.warn("Could not read " + file + "; keeping a backup and starting fresh", e);
		PROFILES.clear();
		active = null;
		lastSaved = "";
		try {
			Files.copy(file.toPath(), new File(file.getParentFile(), FILE_NAME + ".broken").toPath(), StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException ignored) {
			// nothing more we can do
		}
	}

	private static void save() {
		List<Object> profiles = new ArrayList<Object>();
		for (Profile profile : PROFILES) {
			Map<String, Object> object = new LinkedHashMap<String, Object>();
			object.put("name", profile.name);
			object.put("keys", new LinkedHashMap<String, Object>(profile.keys));
			object.put("extensions", new LinkedHashMap<String, Object>(profile.extensions));
			profiles.add(object);
		}

		Map<String, Object> root = new LinkedHashMap<String, Object>();
		root.put("active", active.name);
		root.put("profiles", profiles);
		String json = Json.write(root);
		if (json.equals(lastSaved)) {
			return;
		}

		File file = file();
		try {
			Files.createDirectories(file.getParentFile().toPath());
			File temp = new File(file.getParentFile(), FILE_NAME + ".tmp");
			Files.write(temp.toPath(), json.getBytes(StandardCharsets.UTF_8));
			Files.move(temp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
			lastSaved = json;
		} catch (IOException e) {
			platform.warn("Could not write " + file, e);
		}
	}
}
