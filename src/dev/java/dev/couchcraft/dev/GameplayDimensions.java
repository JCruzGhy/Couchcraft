package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.WinScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.sounds.SoundEventListener;
import net.minecraft.sounds.Musics;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/** Three dimensions at once, the dragon, and the credits for everyone in the End. */
final class GameplayDimensions extends Steps {
	private int songs;
	/** How many P2 hears. */
	private long minecarts;
	private final SoundEventListener songCounter = (sound, event, range, loaded) -> {
		if (sound.getSource() == SoundSource.MUSIC) {
			this.songs++;
		}
	};

	@Override
	void write() {
		this.at(500L, "P4 to a room in the Nether, P3 to the End", () -> {
			Harness.command("execute in minecraft:the_nether run fill -6 60 -6 6 66 6 minecraft:air");
			Harness.command("execute in minecraft:the_nether run fill -6 59 -6 6 59 6 minecraft:glowstone");
			Harness.command("execute in minecraft:the_nether run tp " + Players.name(3) + " 0.5 60 0.5 facing 10 63 0.5");
			// Inside the ring of obsidian pillars (radius 42, one on the +X axis): (40, 80, 0) is inside a pillar.
			Harness.command("execute in minecraft:the_end run tp " + Players.name(2) + " 15.5 80 25.5 facing 0 70 0");
		});
		this.at(5_000L, "wait for the new dimensions", () -> Harness.holdUntilStable("three dimensions", 90_000L));
		this.capture(4_000L, "g11-4p-three-dimensions");
		this.at(100L, "check where everyone is", () -> {
			Players.checkDimension(0, Level.OVERWORLD);
			Players.checkDimension(1, Level.OVERWORLD);
			Players.checkDimension(2, Level.END);
			Players.checkDimension(3, Level.NETHER);
		});
		this.measure(200L, "4p-three-dimensions", 5_000L);
		this.soundsForP1AndP2();
		this.at(300L, "P1 to the End", () -> Harness.command("execute in minecraft:the_end run tp " + Players.name(0) + " 30.5 80 30.5 facing 0 70 0"));
		this.at(3_000L, "wait for it", () -> Harness.holdUntilStable("P1 in the End", 90_000L));
		this.capture(3_000L, "g12-host-in-end");
		this.at(100L, "check P1 is there, and P2 goes on hearing the same", () -> {
			Players.checkDimension(0, Level.END);
			check("p2-still-under-water", PlayingSounds.underWater() == 1, PlayingSounds.underWater() + " sounds of the water P2 is in (expected 1)");
			long minecarts = PlayingSounds.minecarts();
			check("p2-still-hears-minecarts", minecarts == this.minecarts, minecarts + " sounds of minecarts (expected " + this.minecarts + ")");
			Arena.toViewpoint(1);
		});
		this.dragon();
		this.credits();
		this.at(3_000L, "everyone back to the arena", Arena::toViewpoints);
		this.at(1_000L, "wait for the overworld", () -> Harness.holdUntilStable("back in the overworld", 90_000L));
		this.capture(2_000L, "g15-4p-back");
		this.at(100L, "check everyone is back", () -> Players.forEach(slot -> Players.checkDimension(slot, Level.OVERWORLD)));
	}

	/** P2 is under water, and a new minecart appears for both at once: only one of the two sounds for it plays. */
	private void soundsForP1AndP2() {
		this.at(300L, "P2 into the water tank", () -> {
			PlayingSounds.turnOn();
			Arena.teleport(1, 0.5, 1.0, 0.5, 0.5, 2.0, -8.5);
		});
		this.at(100L, "wait for the sound of the water", () -> Harness.holdUntil("P2 hears it", 10_000L, () -> PlayingSounds.underWater() > 0));
		this.at(500L, "a new minecart", () -> {
			// The one of the arena: P2 came after it, so each of them has a sound for it.
			this.minecarts = PlayingSounds.minecarts() / 2;
			Arena.summon("chest_minecart", -11, 0, 5, "");
		});
		this.at(1_000L, "check it has one sound", () -> {
			long minecarts = PlayingSounds.minecarts();
			check("one-sound-for-both", minecarts == 2 * this.minecarts + 1, minecarts + " sounds of minecarts (expected " + (2 * this.minecarts + 1) + ")");
			this.minecarts++;
		});
	}

	private void dragon() {
		// It flies to the exit portal before dying, so that is where P1 looks.
		this.at(300L, "P1 onto a block in front of the exit portal", () -> {
			Harness.command("execute in minecraft:the_end run setblock 20 79 20 minecraft:glass");
			Harness.command("execute in minecraft:the_end run tp " + Players.name(0) + " 20.5 80 20.5 facing 0 72 0");
		});
		this.at(500L, "the dragon takes a fatal explosion", () ->
			Harness.command("execute in minecraft:the_end run damage @e[type=minecraft:ender_dragon,limit=1] 1000 minecraft:explosion"));
		this.at(500L, "wait for it to reach the portal", () ->
			Harness.holdUntil("the dragon dies", 30_000L, () -> Players.is(0, minecraft -> dragon(minecraft) != null && dragon(minecraft).isDeadOrDying())));
		this.capture(4_000L, "g13-dragon-dying");
		this.at(500L, "wait for the portal to open", () ->
			Harness.holdUntil("the dragon is gone", 30_000L, () -> Players.is(0, minecraft -> dragon(minecraft) == null)));
	}

	private static @Nullable EnderDragon dragon(final Minecraft minecraft) {
		for (Entity entity : minecraft.level.entitiesForRendering()) {
			if (entity instanceof EnderDragon dragon) {
				return dragon;
			}
		}

		return null;
	}

	private void credits() {
		this.at(1_000L, "P3 drops into the exit portal", () -> Harness.command("execute in minecraft:the_end run tp " + Players.name(2) + " 1.5 90 0.5"));
		this.at(1_000L, "wait for the credits", () -> Harness.holdUntil("P3's credits", 20_000L, () -> isReadingCredits(2)));
		// They start on an empty background: speed them up, like holding Space, until there is something to read.
		this.at(500L, "P1 and P3 speed up the credits", () -> {
			this.songs = 0;
			Minecraft.getInstance().getSoundManager().addListener(this.songCounter);
			pressSpace(0);
			pressSpace(2);
		});
		this.capture(5_500L, "g14-credits-for-everyone-in-the-end");
		this.at(100L, "check who reads them", () -> {
			check("credits-P3", isReadingCredits(2), "P3 left through the portal");
			check("credits-P1", isReadingCredits(0), "P1 is in the End too");
			check("no-credits-P2-P4", !isReadingCredits(1) && !isReadingCredits(3), "P2 and P4 are elsewhere");
		});
		this.at(500L, "P1 closes the credits", () -> Players.as(0, minecraft -> minecraft.gui.screen().onClose()));
		this.at(2_000L, "check P1 is still in the End and P3 keeps reading", () -> {
			check("credits-P1-closed", !isReadingCredits(0), "P1 closed them");
			check("credits-P3-goes-on", isReadingCredits(2), "P3 didn't");
			Players.checkDimension(0, Level.END);
			Minecraft.getInstance().getSoundManager().removeListener(this.songCounter);
			boolean playing = Minecraft.getInstance().getMusicManager().isPlayingMusic(Musics.CREDITS);
			check("credits-one-song", playing && this.songs == 0, "credits music playing " + playing + ", restarted " + this.songs + " times (expected 0)");
		});
		this.at(500L, "P3 closes the credits", () -> Players.as(2, minecraft -> minecraft.gui.screen().onClose()));
	}

	private static boolean isReadingCredits(final int slot) {
		return Players.get(slot).gui.screen() instanceof WinScreen;
	}

	private static void pressSpace(final int slot) {
		Players.as(slot, minecraft -> minecraft.gui.screen().keyPressed(new KeyEvent(InputConstants.KEY_SPACE, ' ', 0, false)));
	}
}
