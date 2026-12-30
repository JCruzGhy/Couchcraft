package dev.couchcraft.dev;

import dev.couchcraft.config.ControlSettings;
import dev.couchcraft.context.Couch;
import dev.couchcraft.gui.ProfileSelectScreen;
import dev.couchcraft.input.PadButton;
import dev.couchcraft.profile.Profiles;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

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
			case "profiles" -> new ProfilesSuite();
			case "crafting" -> new CraftingSuite();
			case "together" -> new TogetherSuite();
			case "keyboard" -> new KeyboardSuite();
			case "lan" -> new LanSuite();
			case "endurance" -> new EnduranceSuite();
			case "gameplay" -> new GameplaySuite();
			case "performance" -> new PerformanceSuite();
			case "shaders" -> new ShadersSuite();
			case "mods" -> new ModsSuite();
			case "radiante" -> new RadianteSuite();
			default -> throw new IllegalArgumentException("No suite called " + name);
		};
	}

	/** Whether it builds the {@link Arena}, which needs a world made for that. */
	boolean usesArena() {
		return false;
	}

	/** All of them, or those that {@code -PcouchParts} names. */
	final void includeChosen(final Map<String, Steps> parts) {
		String chosen = System.getProperty("couchcraft.devParts");
		for (String name : chosen == null ? parts.keySet() : List.of(chosen.split(","))) {
			Steps part = parts.get(name);
			if (part == null) {
				throw new IllegalArgumentException("No part called " + name + ", only " + parts.keySet());
			}

			this.include(part);
		}
	}

	final void openProfiles(final VirtualPad pad) {
		this.at(100L, "connect a pad", pad::connect);
		this.tap(300L, pad, PadButton.START, "it presses START");
		this.at(100L, "wait for the profiles", () -> Harness.holdUntil("P2's profile picker", 30_000L,
			() -> Couch.isSplit() && Players.get(1).gui.screen() instanceof ProfileSelectScreen));
	}

	/** P2 comes in with that controller and that profile. */
	final void joinAs(final VirtualPad pad, final String profile) {
		this.openProfiles(pad);
		this.press(pad, 1, Component.literal(profile));
		this.waitForPlayers(2);
	}

	/** P2 comes in with that controller and the profile it is offered. */
	final void join(final VirtualPad pad) {
		this.at(0L, "everyone knows the controller", Players::skipGuides);
		this.openProfiles(pad);
		this.tap(700L, pad, PadButton.A, "it presses A");
		this.waitForPlayers(2);
		this.at(100L, "P2 with the controls of the game", () -> Profiles.get().changeControls(Players.get(1).profile(), new ControlSettings()));
	}

	/** P1 presses "Save and Quit". */
	final void saveAndQuit(final VirtualPad host) {
		this.tap(500L, host, PadButton.START, "P1 pauses");
		this.press(host, 0, CommonComponents.disconnectButtonLabel(true));
	}

	/**
	 * The last step: a button that closes the world. A script can't see what comes next, so its controller lets go at the title.
	 *
	 * @param way opens the world again
	 * @param next what goes on then
	 * @param check what to look at once it is closed
	 */
	final void closeWith(final VirtualPad host, final Component button, final AtTheTitle way, final Suite next, final Consumer<Minecraft> check) {
		this.goTo(host, 0, button);
		this.at(100L, "P1 presses A on it", () -> {
			host.button(PadButton.A, true);
			Harness.comeBack(way, next, check);
		});
	}

	final List<Script.Step> steps() {
		this.write();
		this.at(0L, "wait for the captures", () -> Harness.holdUntil("captures written", CAPTURES_TIMEOUT_MILLIS, Capture::isIdle));
		return this.written();
	}
}
