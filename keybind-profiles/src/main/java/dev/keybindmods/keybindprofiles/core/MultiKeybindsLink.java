package dev.keybindmods.keybindprofiles.core;

import java.lang.reflect.Method;

/** Talks to Multi Keybinds through its public API by reflection, so neither mod needs the other. */
final class MultiKeybindsLink {
	private static final String API = "dev.keybindmods.multikeybinds.api.MultiKeybindsApi";
	static final String MOD_ID = "multikeybinds";

	private static Method exportState;
	private static Method importState;
	private static Method addChangeListener;

	private MultiKeybindsLink() {
	}

	/** @return whether Multi Keybinds is installed */
	static boolean connect() {
		try {
			Class<?> api = Class.forName(API, true, MultiKeybindsLink.class.getClassLoader());
			exportState = api.getMethod("exportState");
			importState = api.getMethod("importState", Object.class);
			addChangeListener = api.getMethod("addChangeListener", Runnable.class);
			return true;
		} catch (ReflectiveOperationException e) {
			return false;
		} catch (LinkageError e) {
			return false;
		}
	}

	static Object capture() {
		try {
			return exportState.invoke(null);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}

	static void apply(final Object state) {
		try {
			importState.invoke(null, state);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}

	static void onChange(final Runnable listener) {
		try {
			addChangeListener.invoke(null, listener);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}
}
