package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import com.mojang.logging.LogUtils;
import dev.couchcraft.input.PadButton;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.phys.HitResult;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/** What belongs to one view: where each player aims, their effects, camera and HUD. */
final class GameplayViews extends Steps {
	private static final Logger LOGGER = LogUtils.getLogger();
	private final VirtualPad pad;

	GameplayViews(final VirtualPad pad) {
		this.pad = pad;
	}

	@Override
	void write() {
		this.crosshairs();
		this.effects();
		this.fluids();
		this.spectating();
		this.hud();
	}

	/** Mods that pick the crosshair from what the player targets (Dynamic Crosshair) must decide for each view on its own. */
	private void crosshairs() {
		this.at(300L, "P1 looks at the floor, P2-P4 at the sky", () -> {
			Arena.lookFromViewpoint(0, 0.5, -0.5, -13.5);
			Arena.lookFromViewpoint(1, 16.5, 60.0, 1.5);
			Arena.lookFromViewpoint(2, -15.5, 60.0, 1.5);
			Arena.lookFromViewpoint(3, 0.5, 60.0, 17.5);
		});
		Players.forEach(slot -> this.at(100L, Players.tag(slot) + " sees where they aim", () -> Arena.holdForTeleport(slot)));
		this.capture(1_000L, "g01e-4p-crosshairs");
		this.at(100L, "check what they aim at", () -> Players.forEach(slot -> Players.as(slot, minecraft -> {
			HitResult.Type hit = minecraft.hitResult == null ? HitResult.Type.MISS : minecraft.hitResult.getType();
			check("crosshair-aim-" + Players.tag(slot), (hit == HitResult.Type.BLOCK) == (slot == 0), "hit " + hit);
			Boolean shown = dynamicCrosshairShown();
			if (shown != null) {
				check("dynamic-crosshair-" + Players.tag(slot), shown == (slot == 0), "crosshair shown " + shown);
			}
		})));
	}

	/** Whether Dynamic Crosshair would draw the live player's crosshair, or null when the mod is not installed. */
	private static @Nullable Boolean dynamicCrosshairShown() {
		if (!FabricLoader.getInstance().isModLoaded("dynamiccrosshair")) {
			return null;
		}

		try {
			return (Boolean)Class.forName("mod.crend.dynamiccrosshair.component.CrosshairHandler").getMethod("shouldShowCrosshair").invoke(null);
		} catch (ReflectiveOperationException e) {
			LOGGER.warn("[Couchcraft/dev] Dynamic Crosshair state unreadable", e);
			return null;
		}
	}

	private void effects() {
		this.at(300L, "P2 night vision, P3 blindness, P4 darkness and a pumpkin", () -> {
			Arena.toViewpoints();
			Harness.command("effect give " + Players.name(1) + " minecraft:night_vision infinite 0 true");
			Harness.command("effect give " + Players.name(2) + " minecraft:blindness infinite 0 true");
			Harness.command("effect give " + Players.name(3) + " minecraft:darkness infinite 0 true");
			Harness.command("item replace entity " + Players.name(3) + " armor.head with minecraft:carved_pumpkin");
		});
		this.capture(3_000L, "g02-4p-effects");
		this.at(100L, "check the effects", () -> Players.forEach(slot -> {
			LocalPlayer player = Players.get(slot).player();
			boolean nightVision = player.hasEffect(MobEffects.NIGHT_VISION);
			boolean blindness = player.hasEffect(MobEffects.BLINDNESS);
			boolean darkness = player.hasEffect(MobEffects.DARKNESS);
			check(
				"effects-" + Players.tag(slot), nightVision == (slot == 1) && blindness == (slot == 2) && darkness == (slot == 3),
				"nightVision=" + nightVision + " blind=" + blindness + " darkness=" + darkness
			);
		}));
		this.at(300L, "clear the effects", () -> {
			Harness.command("effect clear @a");
			Harness.command("item replace entity " + Players.name(3) + " armor.head with minecraft:air");
		});
	}

	private void fluids() {
		this.at(200L, "P2 into lava, P3 into the water tank, P4 into powder snow", () -> {
			// The lava has a glass shell, so it can't spread over the arena.
			Arena.fill(11, -1, -15, 13, 2, -13, "glass");
			Arena.fill(12, 0, -14, 12, 1, -14, "lava");
			Arena.teleport(1, 12.5, 0.0, -13.5, 6.5, 1.0, -13.5);
			Arena.teleport(2, 0.5, 0.0, 0.5, 0.5, 0.5, 3.0);
			// Creative players never freeze.
			Harness.command("gamemode survival " + Players.name(3));
			Arena.fill(0, 0, 16, 0, 1, 16, "powder_snow");
		});
		this.capture(3_500L, "g03-4p-fluid-overlays");
		this.at(100L, "check who is in what", () -> {
			LocalPlayer host = Players.get(0).player();
			check("dry-P1", !host.isInWater() && !host.isInLava() && host.getTicksFrozen() == 0, "P1 untouched");
			check("in-lava-P2", Players.get(1).player().isEyeInFluid(FluidTags.LAVA), "P2 eye in lava");
			check("in-water-P3", Players.get(2).player().isEyeInFluid(FluidTags.WATER), "P3 eye in water");
			check("freezing-P4", Players.get(3).player().getTicksFrozen() > 0, "P4 frozen ticks " + Players.get(3).player().getTicksFrozen());
		});
		this.at(300L, "everyone out", () -> {
			Harness.command("gamemode creative " + Players.name(3));
			Arena.fill(0, 0, 16, 0, 1, 16, "air");
			Arena.toViewpoints();
		});
	}

	private void spectating() {
		this.tap(200L, this.pad, PadButton.DPAD_UP, "P2 switches to third person");
		this.at(100L, "P3 and P4 spectate", () -> {
			Harness.command("gamemode spectator " + Players.name(2));
			Harness.command("gamemode spectator " + Players.name(3));
		});
		this.at(300L, "P3 a creeper, P4 an enderman", () -> {
			Harness.command("spectate @e[tag=couch_creeper,limit=1] " + Players.name(2));
			Harness.command("spectate @e[tag=couch_enderman,limit=1] " + Players.name(3));
		});
		this.capture(2_500L, "g04-p2-third-person-p3-as-creeper-p4-as-enderman");
		this.at(100L, "check the cameras", () -> {
			checkCamera("first-person-P1", 0, CameraType.FIRST_PERSON);
			checkCamera("third-person-P2", 1, CameraType.THIRD_PERSON_BACK);
			check("camera-P1", Players.is(0, minecraft -> minecraft.getCameraEntity() == minecraft.player), "P1 sees through their own eyes");
			check("spectate-P3", Players.is(2, minecraft -> isCamera(minecraft, EntityTypes.CREEPER)), "P3 sees through the creeper");
			check("spectate-P4", Players.is(3, minecraft -> isCamera(minecraft, EntityTypes.ENDERMAN)), "P4 sees through the enderman");
		});
		this.at(500L, "stop spectating", () -> {
			Harness.command("execute as " + Players.name(2) + " run spectate");
			Harness.command("execute as " + Players.name(3) + " run spectate");
			Harness.command("gamemode creative " + Players.name(2));
			Harness.command("gamemode creative " + Players.name(3));
		});
		this.tap(100L, this.pad, PadButton.DPAD_UP, "P2 switches to the front view");
		this.tap(300L, this.pad, PadButton.DPAD_UP, "P2 switches back to first person");
		this.at(300L, "check the cameras are back", () -> {
			Arena.toViewpoints();
			checkCamera("third-person-restored-P1", 0, CameraType.FIRST_PERSON);
			checkCamera("third-person-restored-P2", 1, CameraType.FIRST_PERSON);
		});
	}

	private static boolean isCamera(final Minecraft minecraft, final EntityType<?> type) {
		return minecraft.getCameraEntity() != null && minecraft.getCameraEntity().getType() == type;
	}

	private static void checkCamera(final String name, final int slot, final CameraType expected) {
		Players.as(slot, minecraft -> {
			CameraType type = minecraft.options.getCameraType();
			check(name, type == expected, Players.tag(slot) + " camera " + type + " (expected " + expected + ")");
		});
	}

	/** What is sent to one player must not show on the others' screens. */
	private void hud() {
		this.at(300L, "a title for P3, an action bar and a toast for P4, a boss bar for P2; chat from P2 and a sidebar for everyone", () -> {
			Harness.command("title " + Players.name(2) + " times 10 100 10");
			Harness.command("title " + Players.name(2) + " title \"Title for P3\"");
			Harness.command("title " + Players.name(3) + " actionbar \"Action bar for P4\"");
			Harness.command("bossbar add couch:p2 \"Boss bar for P2\"");
			Harness.command("bossbar set couch:p2 players " + Players.name(1));
			Harness.command("advancement grant " + Players.name(3) + " only minecraft:story/mine_stone");
			Harness.command("scoreboard objectives add couch dummy \"Couch\"");
			Players.forEach(slot -> Harness.command("scoreboard players set " + Players.name(slot) + " couch " + (slot + 1)));
			Harness.command("scoreboard objectives setdisplay sidebar couch");
			Players.as(1, minecraft -> minecraft.player.connection.sendChat("hello from P2"));
		});
		this.capture(1_500L, "g05-title-for-p3-bossbar-for-p2-toast-for-p4");
		this.at(500L, "clear them", () -> {
			Harness.command("bossbar remove couch:p2");
			Harness.command("scoreboard objectives remove couch");
			Harness.command("title @a clear");
		});
	}
}
