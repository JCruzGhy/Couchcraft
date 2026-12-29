package dev.couchcraft.dev;

import dev.couchcraft.config.ControlSettings;
import dev.couchcraft.context.Couch;
import dev.couchcraft.input.Gamepads;
import dev.couchcraft.input.PadButton;
import dev.couchcraft.profile.Profiles;
import java.util.List;

/** A whole script, from opening the world to closing the game. */
abstract class Suite extends Steps {
	private static final long CAPTURES_TIMEOUT_MILLIS = 30_000L;

	static Suite fromProperties() {
		String name = System.getProperty("couchcraft.devSuite", "session");
		return switch (name) {
			case "session" -> new SessionSuite();
			case "controllers" -> new ControllersSuite();
			case "menus" -> new MenusSuite();
			case "return" -> new ReturnSuite();
			case "crafting" -> new CraftingSuite();
			case "together" -> new TogetherSuite();
			case "keyboard" -> new KeyboardSuite();
			case "lan" -> new LanSuite();
			case "endurance" -> new EnduranceSuite();
			case "gameplay" -> new GameplaySuite();
			case "shaders" -> new ShadersSuite();
			default -> throw new IllegalArgumentException("No suite called " + name);
		};
	}

	/** Whether it builds the {@link Arena}, which needs a world made for that. */
	abstract boolean usesArena();

	/** P2 comes in with that controller and the profile it is offered. */
	final void join(final VirtualPad pad) {
		this.at(0L, "everyone knows the controller", Players::skipGuides);
		this.at(500L, "a pad connects", () -> {
			pad.attach();
			Harness.holdUntil("pad connected", 30_000L, () -> !Gamepads.connected().isEmpty());
		});
		this.tap(300L, pad, PadButton.START, "it presses START");
		this.at(100L, "wait for the profiles", () ->
			Harness.holdUntil("P2's profile picker", 30_000L, () -> Couch.isSplit() && Players.get(1).gui.screen() != null));
		this.tap(700L, pad, PadButton.A, "it presses A");
		this.at(100L, "wait for P2", () -> Harness.holdUntil("P2 in the world", 60_000L, () -> Players.areIn(2)));
		this.at(100L, "P2 with the controls of the game", () -> Profiles.get().changeControls(Players.get(1).profile(), new ControlSettings()));
	}

	final List<Script.Step> steps() {
		this.write();
		this.at(0L, "wait for the captures", () -> Harness.holdUntil("captures written", CAPTURES_TIMEOUT_MILLIS, Capture::isIdle));
		return this.written();
	}
}
