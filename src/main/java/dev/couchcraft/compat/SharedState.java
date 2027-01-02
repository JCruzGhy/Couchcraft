package dev.couchcraft.compat;

import com.mojang.logging.LogUtils;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;

/** What each mod keeps once for the whole game, and here every player needs their own. */
final class SharedState {
	private static final Logger LOGGER = LogUtils.getLogger();

	static final List<Mod> MODS = List.of(
		// Fabric paginates modded creative tabs and stores the current page on the vanilla screen class.
		new Mod("fabric-creative-tab-api-v1", statics -> statics
			.empty("net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen", "currentPage")),
		// Whether to draw the crosshair, and which one. Without this, everybody's was that of whoever ticked last.
		new Mod("dynamiccrosshair", statics -> statics
			.copied("mod.crend.dynamiccrosshair.component.CrosshairHandler", "activeCrosshair")
			.fresh("mod.crend.dynamiccrosshair.component.CrosshairHandler", "shouldShowCrosshair", () -> true)
			.empty("mod.crend.dynamiccrosshair.component.CrosshairHandler", "forceShowCrosshair", "crosshairVisibleFor", "state")),
		// The camera somebody is looking through, and what it does to what they see.
		new Mod("exposure", statics -> statics
			.empty("io.github.mortuusars.exposure.client.camera.CameraClient", "activeViewfinder")
			.empty("io.github.mortuusars.exposure.client.render.FovModifier", "restoringAnimation")
			.fresh("io.github.mortuusars.exposure.client.render.FovModifier", "lastFov", () -> -1.0)
			.fresh("io.github.mortuusars.exposure.client.render.FovModifier", "overrideFov", () -> -1.0)
			.empty("io.github.mortuusars.exposure.client.render.GammaModifier", "offset")
			.empty("io.github.mortuusars.exposure.client.util.Shader", "suppressViewfinder")
			.empty("io.github.mortuusars.exposure.client.capture.CaptureShader", "shader")),
		// The ship under their feet, the cannon they aim, the periscope they look through and how far their camera is.
		new Mod("magicdrive", statics -> statics
			.fresh("net.sailsandblimps.mod.client.ClientZoomState", "multiplier", () -> 1.0F)
			.empty("net.sailsandblimps.mod.client.EngageReadoutHud", "lines", "shownAtMs")
			.fresh("net.sailsandblimps.mod.client.DeckAttachment", "seedShipId", () -> -1)
			.empty("net.sailsandblimps.mod.client.DeckAttachment", "seedLocal", "seedHold", "seedTicks", "seedFlips", "ship", "pose", "ticksSinceContact",
				"lastSentLocal", "ticksSinceSend")
			.empty("net.sailsandblimps.mod.client.CannonAim", "active", "waitForRelease", "shipId", "pos", "held", "sinceSend", "sentYaw", "straighten",
				"straightenIn")
			.fresh("net.sailsandblimps.mod.client.PeriscopeView", "shipId", () -> -1)
			.fresh("net.sailsandblimps.mod.client.PeriscopeView", "headDy", () -> 1)
			.fresh("net.sailsandblimps.mod.client.PeriscopeView", "sentYaw", () -> Float.NaN)
			.empty("net.sailsandblimps.mod.client.PeriscopeView", "active", "lower", "ticksSinceSend")),
		// The waterfalls around them, which it forgets when the dimension changes. In two dimensions at once, that was every tick.
		new Mod("particular", statics -> statics
			.empty("com.leclowndu93150.particular.CommonClass", "currentDimension")
			.fresh("com.leclowndu93150.particular.CommonClass", "cascades", ConcurrentHashMap::new)
			.empty("com.leclowndu93150.particular.FabricClientEvents", "cascadeCleanupTicks")),
		// Who is down, which it forgets when the world of the player changes, and whom they are helping.
		new Mod("reviveteammates", statics -> statics
			.fresh("net.herobrinecraft.revive.client.ClientState", "STATES", HashMap::new)
			.empty("net.herobrinecraft.revive.client.ClientState", "level")
			.fresh("net.herobrinecraft.revive.client.ReviveClient", "revivingId", () -> -1)
			.empty("net.herobrinecraft.revive.client.ReviveClient", "giveUpTicks", "heartbeat", "carryCooldown")),
		// What is being pointed at, seen from where they are. Who pressed the key points in the next frame, and that was always P1.
		new Mod("pingwheel", statics -> statics
			.fresh("nx.pingwheel.common.core.PingManager", "PING_REPO", ArrayList::new)
			.empty("nx.pingwheel.common.core.PingManager", "target")
			.empty("nx.pingwheel.common.core.PingController", "pingQueued", "pingSequence", "lastPing")
			.empty("nx.pingwheel.common.core.GameContext", "dimension", "lastWorld")),
		// The page of tabs, when they don't fit in one.
		new Mod("betteradvancements", statics -> statics
			.empty("betteradvancements.common.gui.BetterAdvancementsScreen", "tabPage", "maxPages")
			.fresh("betteradvancements.common.gui.BetterAdvancementsScreen", "zoom", () -> 1.0F)),
		// The places with a name they are in, and the message of coming in or leaving. Whoever stayed out kept taking the other out.
		new Mod("areas", statics -> statics
			.fresh("com.serilum.areas_common_fabric.data.AreaVariables", "enteredAreas", CopyOnWriteArrayList::new)
			.fresh("com.serilum.areas_common_fabric.data.GUIVariables", "hudMessage", () -> "")
			.fresh("com.serilum.areas_common_fabric.data.GUIVariables", "rgb", () -> "")
			.fresh("com.serilum.areas_common_fabric.data.GUIVariables", "currentMessage", () -> "")
			.fresh("com.serilum.areas_common_fabric.data.GUIVariables", "ticksLeftBeforeFade", () -> -1)
			.empty("com.serilum.areas_common_fabric.data.GUIVariables", "guiOpacity")),
		new Mod("wanderingtraveler", SharedState::addTitles),
		// Where the mouse was, to put it back there in the next menu.
		new Mod("horseman", statics -> statics.empty("io.github.mortuusars.horseman.client.SwitchInventory", "mouseX", "mouseY")),
		// The snow on the leaves around them. The threads that make the terrain look for it in everybody's: SnowyLeavesMixin.
		new Mod("snowrealmagic", statics -> statics
			.fresh("snownee.snow.client.SnowyLeaves", "CHUNK_DATA", ConcurrentHashMap::new)
			.empty("snownee.snow.client.SnowyLeaves", "cachedDimension")),
		// What the open map is drawn on, and how close it is seen. With two open at once, both showed the one drawn last.
		new Mod("xaeroworldmap", statics -> statics
			.empty("xaero.map.gui.GuiMap", "immediateRenderFBO", "primaryScaleFBO", "hiddenUI")
			.copied("xaero.map.gui.GuiMap", "destScale")
			.copied("xaero.map.gui.GuiMap", "attachedCamera")
			.copied("xaero.map.gui.GuiMap", "lastAmountOfRegionsViewed")),
		new Mod("create", CreateState::addTo),
		new Mod("diegesis", CookingState::addTo)
	);

	private SharedState() {
	}

	/** Where they have been, and the title of the biome they have just come to. It began again with every change of player, so it never ended. */
	private static PlayerStatics addTitles(final PlayerStatics statics) throws ReflectiveOperationException {
		String tracker = "com.chillpavz.wanderingtraveler.title.TitleTracker";
		statics.fresh(tracker, "recent", ArrayDeque::new);
		statics.fresh(tracker, "everShown", HashSet::new);
		statics.empty(tracker, "lastBiome", "lastDimension", "announcedDimension", "joinedThisSession", "hiddenUnderground", "wasGliding", "session");
		String title = "com.chillpavz.wanderingtraveler.title.TitleState";
		statics.first(title, "phase");
		statics.fresh(title, "startedAt", HashMap::new);
		// Long ago, as the mod says it.
		statics.fresh(title, "sinceLastStart", () -> Integer.MAX_VALUE / 2);
		statics.fresh(title, "pendingScale", () -> 1.0F);
		statics.fresh(title, "cutScale", () -> 1.0F);
		return statics.empty(title, "text", "artwork", "alpha", "alphaPrev", "step", "holdLeft", "heldTicks", "afterPause", "clock", "lastKey",
			"currentIsDimension", "pendingKey", "pendingText", "pendingArtwork", "pendingIsDimension", "cutWanted");
	}

	@FunctionalInterface
	interface Fields {
		PlayerStatics addTo(PlayerStatics statics) throws ReflectiveOperationException;
	}

	record Mod(String id, Fields fields) {
		boolean isInstalled() {
			return FabricLoader.getInstance().isModLoaded(this.id);
		}

		/** Fails if the mod no longer has the fields this needs. */
		PlayerStatics statics() throws ReflectiveOperationException {
			return this.fields.addTo(new PlayerStatics()).build();
		}

		@Override
		public String toString() {
			return this.id;
		}
	}

	static void register() {
		MODS.stream().filter(Mod::isInstalled).forEach(mod -> {
			try {
				Compat.register(mod.statics());
				LOGGER.info("[Couchcraft] {} found: every player gets their own state in it", mod);
			} catch (ReflectiveOperationException | RuntimeException e) {
				LOGGER.error("[Couchcraft] {} found, but its state could not be reached: the players will share it", mod, e);
			}
		});
	}
}
