package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import dev.couchcraft.input.PadButton;
import java.util.function.Function;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityTypes;
import org.jspecify.annotations.Nullable;
import org.lwjgl.sdl.SDLGamepad;

/** Revive Your Teammates: each of them falls and the other picks them up, and then nobody comes. */
final class ModsReviving extends Steps {
	private static final int LEFT_TRIGGER = SDLGamepad.SDL_GAMEPAD_AXIS_LEFT_TRIGGER;
	private static final long FALL_TIMEOUT_MILLIS = 5_000L;
	/** It takes eight seconds of holding the button. */
	private static final long REVIVE_TIMEOUT_MILLIS = 14_000L;
	/** They last thirty seconds. */
	private static final long BLEED_TIMEOUT_MILLIS = 45_000L;
	private static final String ZOMBIE = "couch_zombie";
	private static final String CLIENT_STATE = "net.herobrinecraft.revive.client.ClientState";

	private final VirtualPad[] pads;

	ModsReviving(final VirtualPad host, final VirtualPad pad) {
		this.pads = new VirtualPad[]{host, pad};
	}

	@Override
	void write() {
		this.rescue(0, 1);
		this.rescue(1, 0);
		this.carry();
		this.giveUp();
		this.nobodyComes();
	}

	private void rescue(final int fallen, final int helper) {
		String who = Players.tag(fallen);
		String name = "reviving-" + who + "-";
		this.fall(fallen, helper);
		this.capture(1_500L, name + "down");
		this.at(100L, "check both know that only " + who + " is down", () -> check(
			name + "both-know", knows(0, fallen) && knows(1, fallen) && !knows(0, helper) && !knows(1, helper),
			"P1 knows " + knows(0, fallen) + ", P2 knows " + knows(1, fallen)
		));
		this.at(100L, Players.tag(helper) + " holds LT", () -> this.pads[helper].trigger(LEFT_TRIGGER, true));
		this.capture(3_000L, name + "helping");
		this.at(100L, "wait for " + who, () -> Harness.holdUntil(who + " on their feet", REVIVE_TIMEOUT_MILLIS, () -> !knows(fallen, fallen)));
		this.at(100L, Players.tag(helper) + " lets go of LT", () -> this.pads[helper].trigger(LEFT_TRIGGER, false));
		this.at(500L, "check " + who + " is alive", () -> check(
			name + "alive", Players.get(fallen).player().isAlive() && !knows(helper, fallen) && Players.get(fallen).gui.screen() == null,
			who + " has " + Players.get(fallen).player().getHealth() + " of health"
		));
	}

	/** P2 presses on their wound, and P1 takes them somewhere else on their back. */
	private void carry() {
		this.fall(1, 0);
		this.at(100L, "check they are told the buttons of their controllers", () -> {
			checkName("reviving-says-lt", 0, minecraft -> minecraft.options.keyUse, "LT");
			checkName("reviving-says-r3", 0, minecraft -> minecraft.options.keyShift, "R3");
			checkName("reviving-says-x", 1, minecraft -> KeyMapping.get("key.reviveteammates.pressure"), "X");
			checkName("reviving-says-down", 1, minecraft -> KeyMapping.get("key.reviveteammates.give_up"), "↓");
		});
		this.capture(0L, "reviving-buttons");
		this.tap(100L, this.pads[1], PadButton.X, "P2 presses X");
		this.at(500L, "check P2 lasts longer", () -> check(
			"reviving-pressure", (boolean)InsideMods.call(state(0, 1), "pressure"), "P2 has " + InsideMods.field(state(0, 1), "seconds") + " seconds left"
		));
		this.tap(100L, this.pads[0], PadButton.R3, "P1 crouches");
		this.at(300L, "P1 picks P2 up", () -> this.pads[0].trigger(LEFT_TRIGGER, true));
		this.at(200L, "P1 lets go of LT", () -> this.pads[0].trigger(LEFT_TRIGGER, false));
		this.at(100L, "wait for it", () -> Harness.holdUntil("P2 on the back of P1", FALL_TIMEOUT_MILLIS, () -> Players.get(1).player().isPassenger()));
		this.tap(300L, this.pads[0], PadButton.R3, "P1 stands up");
		this.push(300L, this.pads[0], SDLGamepad.SDL_GAMEPAD_AXIS_LEFTY, -1.0F, 1_000L, "P1 walks");
		this.capture(100L, "reviving-carried");
		this.tap(200L, this.pads[0], PadButton.R3, "P1 puts P2 down");
		this.at(1_000L, "check P2 is on the ground", () -> check("reviving-put-down", !Players.get(1).player().isPassenger(), "P2 is carried: " + Players.get(1).player().isPassenger()));
		this.tap(100L, this.pads[0], PadButton.R3, "P1 stands up again");
		this.at(100L, "P2 is well again", () -> Harness.command("reviveteammates revive " + Players.name(1)));
		this.at(100L, "wait for P2", () -> Harness.holdUntil("P2 on their feet", FALL_TIMEOUT_MILLIS, () -> !knows(1, 1)));
	}

	/** By holding a button, which a menu could not do. */
	private void giveUp() {
		this.fall(1, 0);
		this.at(100L, "P2 holds the D-pad down", () -> this.pads[1].button(PadButton.DPAD_DOWN, true));
		this.at(100L, "wait for P2 to give up", () -> Harness.holdUntil("P2 gave up", FALL_TIMEOUT_MILLIS, () -> Players.get(1).gui.screen() instanceof DeathScreen));
		this.at(0L, "P2 lets go", () -> this.pads[1].button(PadButton.DPAD_DOWN, false));
		this.press(this.pads[1], 1, Component.translatable("deathScreen.respawn"));
		this.at(100L, "wait for P2", () -> Harness.holdUntil("P2 back", FALL_TIMEOUT_MILLIS, () -> Players.areIn(2) && Players.get(1).player().isAlive()));
	}

	private static void checkName(final String name, final int slot, final Function<Minecraft, KeyMapping> key, final String button) {
		Players.as(slot, minecraft -> {
			String said = key.apply(minecraft).getTranslatedKeyMessage().getString();
			check(name, said.equals(button), Players.tag(slot) + " is told " + said);
		});
	}

	private void nobodyComes() {
		this.fall(1, 0);
		this.at(100L, "wait for P2 to die", () -> Harness.holdUntil("P2 dead", BLEED_TIMEOUT_MILLIS, () -> Players.get(1).gui.screen() instanceof DeathScreen));
		this.capture(1_500L, "reviving-nobody-came");
		this.at(100L, "check only P2 died, and it says who did it", () -> {
			check("reviving-only-p2-died", Players.get(0).gui.screen() == null, "P1 " + Players.get(0).gui.screen());
			String cause = ((Component)InsideMods.field(Players.get(1).gui.screen(), "causeOfDeath")).getString();
			check("reviving-who-did-it", cause.contains(Players.name(1)) && cause.contains(EntityTypes.ZOMBIE.getDescription().getString()), "'" + cause + "'");
		});
		this.press(this.pads[1], 1, Component.translatable("deathScreen.respawn"));
		this.at(100L, "wait for P2", () -> Harness.holdUntil("P2 back", FALL_TIMEOUT_MILLIS, () -> Players.areIn(2) && Players.get(1).player().isAlive()));
		this.at(100L, "check P2 isn't down any more", () -> check("reviving-after", !knows(0, 1) && !knows(1, 1), "P2 is down: " + knows(1, 1)));
		this.at(500L, "both as before", () -> {
			Harness.command("gamemode creative @a");
			ModsSuite.toTheirPlaces(1.0);
		});
	}

	/** Of a blow, as anybody else. */
	private void fall(final int fallen, final int helper) {
		this.at(1_000L, "an empty arena", Arena::clear);
		// The zombie of the last time takes a second to die.
		this.at(1_500L, "both in survival, close to each other", () -> {
			Harness.command("clear @a");
			Harness.command("effect clear @a");
			Harness.command("gamemode survival @a");
			Arena.teleport(fallen, 0.5, 0.0, 2.5, 0.5, 1.0, 8.5);
			Arena.teleport(helper, 0.5, 0.0, 0.5, 0.5, 0.3, 2.5);
			Arena.summon("zombie", 3, 0, 3, "NoAI:1b,Silent:1b,Invulnerable:1b,PersistenceRequired:1b,Tags:[\"" + ZOMBIE + "\"],equipment:{head:{id:\"minecraft:golden_helmet\",count:1}}");
		});
		this.at(1_000L, "a zombie hits " + Players.tag(fallen) + " hard", () -> Harness.command(
			"damage " + Players.name(fallen) + " 100 minecraft:mob_attack by @e[type=zombie,tag=" + ZOMBIE + ",limit=1]"
		));
		this.at(100L, "wait for the fall", () -> Harness.holdUntil(
			Players.tag(fallen) + " down", FALL_TIMEOUT_MILLIS, () -> knows(fallen, fallen) && Players.get(fallen).player().isAlive()
		));
		// The blow has pushed them a little, any way.
		this.at(1_000L, Players.tag(helper) + " goes to them", () -> {
			Harness.command(String.format("execute as %s at %s run tp @s ~ ~ ~-1.5", Players.name(helper), Players.name(fallen)));
			Harness.command(String.format("execute as %s at @s anchored eyes run tp @s ~ ~ ~ facing entity %s feet", Players.name(helper), Players.name(fallen)));
		});
	}

	/** Whether that player's game says that {@code fallen} is down. */
	private static boolean knows(final int slot, final int fallen) {
		return state(slot, fallen) != null;
	}

	/** What that player's game knows of the fall of {@code fallen}, or null. */
	private static @Nullable Object state(final int slot, final int fallen) {
		int id = Players.get(fallen).player().getId();
		Object[] state = new Object[1];
		Players.as(slot, minecraft -> {
			if (minecraft.level.getEntity(id) != null) {
				state[0] = InsideMods.call(InsideMods.type(CLIENT_STATE), "get", minecraft.level.getEntity(id));
			}
		});
		return state[0];
	}
}
