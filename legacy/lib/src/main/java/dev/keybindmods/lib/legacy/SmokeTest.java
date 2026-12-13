package dev.keybindmods.lib.legacy;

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
	private static final List<Check> CHECKS = new ArrayList<Check>();

	/** A behaviour check run after the screens. */
	public interface Check {
		/** @return {@code null} when it worked, otherwise what went wrong */
		String run();
	}
	private static int ticks;
	private static int lastTick = -1;

	private SmokeTest() {
	}

	public static void register(final UiScreen screen) {
		if (ENABLED) {
			SCREENS.add(screen);
		}
	}

	public static void check(final Check check) {
		if (ENABLED) {
			CHECKS.add(check);
		}
	}

	/** Called every client tick by each mod; only the first call per tick counts. */
	public static void tick(final int tickCounter) {
		if (!ENABLED || tickCounter == lastTick) {
			return;
		}

		lastTick = tickCounter;
		ticks++;
		// Give the game time to finish loading resources first.
		int sinceStart = ticks - 300;
		if (sinceStart <= 0 || sinceStart % 40 != 0) {
			return;
		}

		int step = sinceStart / 40;

		if (step - 1 < SCREENS.size()) {
			UiScreen screen = SCREENS.get(step - 1);
			System.out.println("[keybindmods smoke test] showing " + screen.getClass().getSimpleName());
			Mc.open(screen, null);
		} else {
			Mc.setScreen(null);
			for (Check check : CHECKS) {
				String problem;
				try {
					problem = check.run();
				} catch (RuntimeException e) {
					e.printStackTrace();
					problem = e.toString();
				}

				if (problem != null) {
					System.out.println("[keybindmods smoke test] FAILED: " + problem);
					Runtime.getRuntime().halt(1);
				}
			}

			System.out.println("[keybindmods smoke test] OK: " + SCREENS.size() + " screens shown, " + CHECKS.size() + " checks passed");
			Runtime.getRuntime().halt(0);
		}
	}
}
