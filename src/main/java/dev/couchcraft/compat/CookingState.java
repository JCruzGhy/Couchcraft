package dev.couchcraft.compat;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * What Diegesis, the library of Hands-On Delight, keeps of whoever is cooking: the pot they are leaning over, their camera and what they
 * hold. It forgets every pot when the world of the player changes, which with two players was twice in every tick.
 */
final class CookingState {
	private static final String CLIENT = "com.pockyl.diegesis.impl.client.";
	private static final int NOWHERE = Integer.MIN_VALUE;

	private CookingState() {
	}

	static PlayerStatics addTo(final PlayerStatics statics) throws ReflectiveOperationException {
		for (String single : List.of(
			"ClientStations", "body.BodyAnimator", "entity.EntityPoses", "focus.FocusController", "focus.FocusInput", "menu.MenuSession", "motion.Beds", "motion.Motions"
		)) {
			statics.made(CLIENT + single, "INSTANCE");
		}

		statics.fresh(CLIENT + "HiddenBlocks", "HIDDEN", ConcurrentHashMap::newKeySet);
		statics.fresh(CLIENT + "HiddenBlocks", "hiddenPacked", LongOpenHashSet::new);
		statics.fresh(CLIENT + "HiddenBlocks", "SHOWING", ConcurrentHashMap::new);
		addWhatIsInTheWay(statics);
		addScreen(statics);
		addHud(statics);
		return statics;
	}

	private static void addWhatIsInTheWay(final PlayerStatics statics) throws ReflectiveOperationException {
		String blocks = CLIENT + "render.ClearBlocks";
		for (String set : List.of("hidden", "ofStation", "ofLeaving", "RETURNING")) {
			statics.fresh(blocks, set, LongOpenHashSet::new);
		}

		statics.empty(blocks, "stationFade", "leavingFade", "returningUntil", "sinceCheck", "checkedStation", "checkedLeaving");
	}

	/** Where they are pointing, and on what. */
	private static void addScreen(final PlayerStatics statics) throws ReflectiveOperationException {
		statics.fresh(CLIENT + "focus.Projector", "VIEW_PROJECTION", Matrix4f::new);
		statics.fresh(CLIENT + "focus.Projector", "INVERSE", Matrix4f::new);
		statics.fresh(CLIENT + "focus.Projector", "camera", () -> Vec3.ZERO);
		statics.empty(CLIENT + "focus.Projector", "valid");
		String screen = CLIENT + "focus.FocusScreen";
		statics.fresh(screen, "panelLeft", () -> NOWHERE);
		statics.fresh(screen, "panelTop", () -> NOWHERE);
		statics.fresh(screen, "panelWidth", () -> 176);
		statics.fresh(screen, "panelHeight", () -> 100);
		statics.fresh(screen, "compactSlots", ArrayList::new);
		statics.empty(screen, "panelSkip", "compactFor", "overlay", "lastMouseX", "lastMouseY");
		String hotbar = CLIENT + "focus.HotbarLayout";
		statics.fresh(hotbar, "UPPER", ArrayList::new);
		statics.fresh(hotbar, "EXTRAS", ArrayList::new);
		statics.fresh(hotbar, "hoveredExtra", () -> -1);
		statics.empty(hotbar, "upperFor", "extraRows", "extraScroll");
		String scene = CLIENT + "render.SceneRenderer";
		statics.fresh(scene, "drawnHeld", () -> ItemStack.EMPTY);
		statics.fresh(scene, "drawnSurfaces", ArrayList::new);
		statics.empty(scene, "drawnPos", "drawnOpen", "drawnLights", "lastFrame");
	}

	/** Their hearts and their hotbar move away while they cook. */
	private static void addHud(final PlayerStatics statics) throws ReflectiveOperationException {
		String hud = CLIENT + "hud.HudSlide";
		statics.fresh(hud, "BOXES", HashMap::new);
		statics.fresh(hud, "EDGES", HashMap::new);
		statics.fresh(hud, "seconds", () -> 0.25F);
		statics.empty(hud, "amount", "target", "lastNanos", "hotbarKept");
	}
}
