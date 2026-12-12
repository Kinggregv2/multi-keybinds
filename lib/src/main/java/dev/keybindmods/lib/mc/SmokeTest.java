package dev.keybindmods.lib.mc;

import dev.keybindmods.lib.UiScreen;
import java.util.ArrayList;
import java.util.List;

/**
 * Automated check used by the build's smoke test (-Dkeybindmods.smoketest=true): once the game has
 * started, shows each registered screen for a moment, then quits and reports success.
 * Does nothing in normal play.
 */
public final class SmokeTest {
	public static final boolean ENABLED = Boolean.getBoolean("keybindmods.smoketest");
	private static final List<UiScreen> SCREENS = new ArrayList<UiScreen>();
	private static int ticks;
	private static int lastTick = -1;

	private SmokeTest() {
	}

	public static void register(final UiScreen screen) {
		if (ENABLED) {
			SCREENS.add(screen);
		}
	}

	/** Called every client tick by each mod; only the first call per tick counts. */
	public static void tick(final int tickCounter) {
		if (!ENABLED || tickCounter == lastTick) {
			return;
		}

		lastTick = tickCounter;
		ticks++;
		int step = ticks / 40;
		if (ticks % 40 != 0) {
			return;
		}

		if (step - 1 < SCREENS.size()) {
			UiScreen screen = SCREENS.get(step - 1);
			System.out.println("[keybindmods smoke test] showing " + screen.getClass().getSimpleName());
			Mc.open(screen, null);
		} else {
			System.out.println("[keybindmods smoke test] OK: " + SCREENS.size() + " screens shown");
			Runtime.getRuntime().halt(0);
		}
	}
}
