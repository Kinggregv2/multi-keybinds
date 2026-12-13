package dev.keybindmods.lib;

/** Writes to the game log (standard error) without depending on a logging library some versions lack. */
public final class Log {
	private Log() {
	}

	public static void warn(final String mod, final String message, final Throwable error) {
		System.err.println("[" + mod + "] " + message);
		if (error != null) {
			error.printStackTrace();
		}
	}
}
