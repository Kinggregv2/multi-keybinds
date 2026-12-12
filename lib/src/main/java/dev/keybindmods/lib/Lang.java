package dev.keybindmods.lib;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * The mods' own texts, read straight from their jars. Without Fabric API the game does not load mod
 * language files, so the language mixin falls back to these.
 */
public final class Lang {
	private static final Map<String, String> TEXTS = new HashMap<String, String>();

	private Lang() {
	}

	/** Reads {@code assets/<modId>/lang/en_us.json} from the classpath. */
	public static synchronized void register(final String modId) {
		String path = "assets/" + modId + "/lang/en_us.json";
		InputStream in = Lang.class.getClassLoader().getResourceAsStream(path);
		if (in == null) {
			return;
		}

		try {
			ByteArrayOutputStream out = new ByteArrayOutputStream();
			byte[] buffer = new byte[4096];
			for (int n; (n = in.read(buffer)) > 0;) {
				out.write(buffer, 0, n);
			}

			for (Map.Entry<String, Object> entry : Json.object(Json.parse(new String(out.toByteArray(), StandardCharsets.UTF_8))).entrySet()) {
				if (entry.getValue() instanceof String) {
					TEXTS.put(entry.getKey(), (String)entry.getValue());
				}
			}
		} catch (IOException e) {
			Log.warn(modId, "Could not read " + path, e);
		} catch (RuntimeException e) {
			Log.warn(modId, "Could not read " + path, e);
		} finally {
			try {
				in.close();
			} catch (IOException ignored) {
				// nothing to do
			}
		}
	}

	/** The English text for {@code key}, or {@code null} if no mod registered it. */
	public static synchronized String get(final String key) {
		return TEXTS.get(key);
	}

	/** {@link #get} with {@code %s} / {@code %1$s} filled in. */
	public static String format(final String key, final Object... args) {
		String text = get(key);
		if (text == null) {
			return key;
		}

		try {
			return String.format(text, args);
		} catch (RuntimeException e) {
			return text;
		}
	}
}
